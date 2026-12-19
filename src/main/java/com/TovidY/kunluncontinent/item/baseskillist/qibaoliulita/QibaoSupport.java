package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseBuffSkill;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BuffToggleState;
import com.TovidY.kunluncontinent.network.SynsAPI;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 七宝琉璃塔的<b>辅助增幅核心</b>：人数上限、常增幅（白名单）、临时增幅（长按 V 选人）。
 *
 * <h3>人数上限（自己不计）</h3>
 * <pre>capacity = 3 + 2 × ⌊(等级 − 10) / 10⌋</pre>
 * <p>10~19 级 3 人、20~29 级 5 人……90~99 级 19 人。名额被占满后<b>仍然可以给自己上增幅</b>。</p>
 *
 * <h3>常增幅（白名单，跟人走，可收<b>非敌对生物</b>）</h3>
 * <p>名单里的目标只要在同一维度、处于范围
 * {@code range = 30 + 20 × min(1, 等级/79)} 格内（79 级到 50 格）、且名额没满，
 * 就随开启的增益自动吃到增幅（每 20 tick 刷新）。
 * <b>离开范围增益消失，回到范围自动恢复</b>。</p>
 *
 * <h3>临时增幅（长按 V 选人，客户端 {@code QibaoTargetingClient}）</h3>
 * <p>准心指着非敌对实体满 3 秒 → 立即上增幅，<b>和常增幅同一套维持逻辑</b>：
 * 占一个名额、也计入每秒维持费。它<b>不写进白名单</b>：
 * 目标一旦离开范围（或施法者关掉该增益），条目就被清除，
 * <b>再回到范围不会自动恢复，必须重新选一次</b>。</p>
 *
 * <h3>精神力口径（用户定，2026-12-16 重调）</h3>
 * <p>每秒维持费 = {@code 该技能的单次消耗 × (1 + 该技能的受益人数)}；
 * 受益人数 = 在范围内的白名单目标 + 该技能的临时目标。精神力不够 → 该增益自动关闭。</p>
 *
 * <p>⚠️ 1~6 魂技的 {@code getBaseCost()} 现在是<b>每秒消耗基数</b>（1~4，最终 ×2 =
 * 2~8/秒/份：力4/速2/魂6/防4/攻6/增8），不再是传统的一次性消耗 —— 它们的 {@code hasUpfrontCost()} 为 false。
 * 最早 100~220 的旧基数会把 240~440/秒 按在头上（79 级 7600 上限撑不过几十秒），已弃用。</p>
 */
public final class QibaoSupport {

    /** 首次施加 / 每次刷新给的效果时长（tick）：比 20 tick 结算周期长，离开范围后最多再挂 2 秒。 */
    public static final int REFRESH_TICKS = 45;
    /** 临时增幅的瞄准距离（格）。 */
    public static final double TEMP_RANGE = 20.0D;

    /** 六个增益的 effect（下标 0~5 对应第一~六魂技）。 */
    private static final MobEffect[] EFFECTS = new MobEffect[6];
    /** 各魂技的增幅区间（与技能类里的 MIN/MAX 保持一致；2026-12-16 整体削弱）。 */
    private static final float[] MIN = {0.15f, 0.15f, 0.25f, 0.20f, 0.20f, 0.15f};
    private static final float[] MAX = {0.60f, 0.60f, 0.80f, 0.80f, 0.70f, 0.60f};
    /** 与技能 getToggleId 对应。 */
    private static final String[] TOGGLE_IDS = {
            "qibao_li", "qibao_su", "qibao_hun", "qibao_fang", "qibao_gong", "qibao_zeng"
    };
    /** 临时增幅目标列表（Id + Slot）存在施法者 persistentData 里。 */
    private static final String NBT_TEMP = "KL_QibaoTempTargets";

    private QibaoSupport() {
    }

    // ==================================================================================
    //  人数 / 范围
    // ==================================================================================

    /** 可同时增幅的人数（自己不计）。 */
    public static int capacity(int level) {
        return 3 + 2 * Math.max(0, (level - 10) / 10);
    }

    /** 常增幅范围（格）：30 格起，79 级到 50 格。 */
    public static double range(int level) {
        return 30.0D + 20.0D * Math.min(1.0D, Math.max(0, level) / 79.0D);
    }

    /** 敌对生物不能吃增幅。 */
    public static boolean isHostile(LivingEntity entity) {
        return entity instanceof Enemy;
    }

    /**
     * 该实体身上「七宝系效果」的数量 = 脚下光环的道数（六个增益 + 真身，最多 7）。
     *
     * <p>服务端 {@code QibaoAuraSync} 用它下发，客户端按道数渲染。</p>
     */
    public static int ringsOn(LivingEntity entity) {
        int n = 0;
        for (int i = 0; i < EFFECTS.length; i++) {
            if (entity.hasEffect(effect(i))) {
                n++;
            }
        }
        if (entity.hasEffect(ModEffects.QIBAOLIULITA_ZHENSHEN.get())) {
            n++;
        }
        return n;
    }

    private static MobEffect effect(int slotIndex) {
        if (EFFECTS[0] == null) {
            EFFECTS[0] = ModEffects.QIBAO_LI.get();
            EFFECTS[1] = ModEffects.QIBAO_SU.get();
            EFFECTS[2] = ModEffects.QIBAO_HUN.get();
            EFFECTS[3] = ModEffects.QIBAO_FANG.get();
            EFFECTS[4] = ModEffects.QIBAO_GONG.get();
            EFFECTS[5] = ModEffects.QIBAO_ZENG.get();
        }
        return EFFECTS[slotIndex];
    }

    /** 给目标挂上某个增益（增幅比例按<b>施法者等级</b>算）。 */
    public static void applyEffect(Player caster, LivingEntity target, int slotIndex, int ticks) {
        float ratio = QibaoSkills.ratio(MIN[slotIndex], MAX[slotIndex], caster);
        target.addEffect(new MobEffectInstance(effect(slotIndex), ticks,
                QibaoSkills.amplifier(ratio), false, false, true));
    }

    /** 取玩家武魂里第 {@code slotIndex}（0~5）个增益技能；不是七宝增益则 null。 */
    public static BaseBuffSkill buffSkillAt(PlayerAttributeCapability cap, int slotIndex) {
        if (cap == null) return null;
        var skills = cap.getWuhunSkillsMap().get(Wuhunname.qibaoliulita);
        if (skills == null || slotIndex < 0 || slotIndex >= skills.length) return null;
        return skills[slotIndex] instanceof BaseBuffSkill buff ? buff : null;
    }

    // ==================================================================================
    //  目标集合
    // ==================================================================================

    /**
     * 白名单里当前真正能吃到增幅的目标（玩家或<b>非敌对生物</b>）：
     * 同维度 / 在范围内 / 排除自己，最多 {@link #capacity} 个（按名单顺序，结果稳定）。
     */
    public static List<LivingEntity> whitelistTargets(ServerPlayer caster, PlayerAttributeCapability cap) {
        List<LivingEntity> out = new ArrayList<>();
        if (caster == null || cap == null) return out;
        double range = range(cap.getDengji());
        int capacity = capacity(cap.getDengji());
        ServerLevel level = caster.serverLevel();
        for (UUID id : new ArrayList<>(cap.getQibaoWhitelist())) {
            if (out.size() >= capacity) break;
            if (id.equals(caster.getUUID())) continue;
            LivingEntity target = resolve(level, id);
            if (target == null || !target.isAlive() || target.isSpectator()) continue;
            if (isHostile(target)) continue;
            if (caster.distanceToSqr(target) > range * range) continue;
            out.add(target);
        }
        return out;
    }

    /** 按 UUID 找活体（玩家优先，其余扫世界实体）。 */
    private static LivingEntity resolve(ServerLevel level, UUID id) {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
        if (player != null && player.level() == level) {
            return player;
        }
        for (Entity e : level.getAllEntities()) {
            if (e instanceof LivingEntity living && living.getUUID().equals(id) && e.level() == level) {
                return living;
            }
        }
        return null;
    }

    private static UUID parseUuid(String s) {
        try {
            return UUID.fromString(s);
        } catch (IllegalArgumentException ex) {
            return new UUID(0L, 0L);
        }
    }

    /** 某个技能的临时目标（在范围、非敌对、对应增益还开着）。 */
    public static List<LivingEntity> tempTargets(ServerPlayer caster, PlayerAttributeCapability cap, int slotIndex) {
        List<LivingEntity> out = new ArrayList<>();
        ServerLevel level = caster.serverLevel();
        double range = range(cap.getDengji());
        for (CompoundTag e : tempEntries(caster)) {
            if (e.getInt("Slot") != slotIndex) continue;
            LivingEntity target = resolve(level, parseUuid(e.getString("Id")));
            if (target == null || !target.isAlive() || isHostile(target)) continue;
            if (caster.distanceToSqr(target) > range * range) continue;
            out.add(target);
        }
        return out;
    }

    /** 某个技能的受益目标 = 白名单 + 该技能的临时目标（去重）。 */
    private static List<LivingEntity> targetsForSlot(ServerPlayer caster, PlayerAttributeCapability cap,
                                                     int slotIndex, List<LivingEntity> whitelist) {
        List<LivingEntity> out = new ArrayList<>(whitelist);
        Set<UUID> seen = new LinkedHashSet<>();
        for (LivingEntity e : whitelist) {
            seen.add(e.getUUID());
        }
        for (LivingEntity e : tempTargets(caster, cap, slotIndex)) {
            if (seen.add(e.getUUID())) {
                out.add(e);
            }
        }
        return out;
    }

    // ==================================================================================
    //  每 20 tick 结算
    // ==================================================================================

    public static void tickEverySecond(ServerPlayer caster) {
        caster.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            pruneTemp(caster, cap);
            List<LivingEntity> whitelist = whitelistTargets(caster, cap);

            for (int i = 0; i < TOGGLE_IDS.length; i++) {
                if (!BuffToggleState.isActive(caster, TOGGLE_IDS[i])) continue;
                BaseBuffSkill skill = buffSkillAt(cap, i);
                if (skill == null) continue;

                List<LivingEntity> targets = targetsForSlot(caster, cap, i, whitelist);
                for (LivingEntity target : targets) {
                    applyEffect(caster, target, i, REFRESH_TICKS);
                }

                float perSecond = skill.getFinalCost(caster, 1.0f);
                float charge = perSecond * (1 + targets.size());
                if (cap.getJingshenli() < charge) {
                    BuffToggleState.deactivate(caster, TOGGLE_IDS[i]);
                    caster.displayClientMessage(Component.literal(
                            "§c精神力不足，七宝增幅自动解除"), true);
                    continue;
                }
                cap.setJingshenli(cap.getJingshenli() - charge);
            }
            SynsAPI.synsPlayerAttribute(caster);
        });
    }

    // ==================================================================================
    //  临时增幅条目
    // ==================================================================================

    private static List<CompoundTag> tempEntries(ServerPlayer caster) {
        List<CompoundTag> out = new ArrayList<>();
        for (Tag t : caster.getPersistentData().getList(NBT_TEMP, Tag.TAG_COMPOUND)) {
            out.add((CompoundTag) t);
        }
        return out;
    }

    /**
     * 清理失效的临时条目：目标没了 / 已敌对 / <b>离开了范围</b> / 该技能的增益已经关了。
     *
     * <p>条目一删就<b>不再刷新效果</b> —— 目标离开范围后必须由增幅者重新选一次。</p>
     */
    private static void pruneTemp(ServerPlayer caster, PlayerAttributeCapability cap) {
        ServerLevel level = caster.serverLevel();
        double range = range(cap.getDengji());
        ListTag kept = new ListTag();
        for (CompoundTag e : tempEntries(caster)) {
            int slot = e.getInt("Slot");
            if (slot < 0 || slot >= TOGGLE_IDS.length || !BuffToggleState.isActive(caster, TOGGLE_IDS[slot])) {
                continue;
            }
            LivingEntity target = resolve(level, parseUuid(e.getString("Id")));
            if (target == null || !target.isAlive() || isHostile(target)) {
                continue;
            }
            if (caster.distanceToSqr(target) > range * range) {
                continue;
            }
            kept.add(e);
        }
        caster.getPersistentData().put(NBT_TEMP, kept);
    }

    /** 当前生效中的临时增幅条数（用于名额判定）。 */
    public static int activeTempCount(ServerPlayer caster) {
        return tempEntries(caster).size();
    }

    /**
     * 临时增幅一次（客户端准心指满 3 秒 → 发包 → 这里结算）。
     *
     * <p>与常增幅同一套维持逻辑：<b>不扣一次性精神力</b>，而是占一个名额、
     * 由每秒维持费按 (1 + 受益人数) 收费。</p>
     *
     * @return 是否成功施加
     */
    public static boolean applyTemporary(ServerPlayer caster, int targetEntityId) {
        PlayerAttributeCapability cap = caster.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .orElse(null);
        if (cap == null || !Wuhunname.qibaoliulita.equals(cap.getWuhunName())) {
            return false;
        }
        int slot = cap.getSelectedSkillSlot();
        if (slot < 0 || slot >= 6) {
            caster.displayClientMessage(Component.literal("§c请先选中一~六魂技（七宝增益）"), true);
            return false;
        }
        BaseBuffSkill skill = buffSkillAt(cap, slot);
        if (skill == null) {
            caster.displayClientMessage(Component.literal("§c当前选中的技能不是七宝增益"), true);
            return false;
        }
        // 该增益得是开着的 —— 否则没有维持来源，效果马上会被清掉
        if (!BuffToggleState.isActive(caster, TOGGLE_IDS[slot])) {
            caster.displayClientMessage(Component.literal("§c请先开启该七宝增益，再选人增幅"), true);
            return false;
        }

        Entity entity = caster.serverLevel().getEntity(targetEntityId);
        if (!(entity instanceof LivingEntity target) || !target.isAlive()) {
            return false;
        }
        if (target != caster) {
            if (isHostile(target)) {
                caster.displayClientMessage(Component.literal("§c敌对生物无法接受七宝增幅"), true);
                return false;
            }
            if (caster.distanceToSqr(target) > TEMP_RANGE * TEMP_RANGE) {
                caster.displayClientMessage(Component.literal("§c目标距离过远（" + (int) TEMP_RANGE + " 格内）"), true);
                return false;
            }
            boolean already = cap.getQibaoWhitelist().contains(target.getUUID())
                    || isTemp(caster, target.getUUID(), slot);
            if (!already) {
                int occupied = whitelistTargets(caster, cap).size() + activeTempCount(caster);
                if (occupied >= capacity(cap.getDengji())) {
                    caster.displayClientMessage(Component.literal(
                            "§c增幅名额已满（" + capacity(cap.getDengji()) + " 人），只能给自己上增幅"), true);
                    return false;
                }
            }
        }

        applyEffect(caster, target, slot, REFRESH_TICKS);
        if (target != caster && !isTemp(caster, target.getUUID(), slot)) {
            addTemp(caster, target.getUUID(), slot);
        }

        int remaining = Math.max(0, capacity(cap.getDengji())
                - whitelistTargets(caster, cap).size() - activeTempCount(caster));
        caster.displayClientMessage(Component.literal(
                "§b " + target.getName().getString() + " §7（剩余名额 " + remaining
                        + "，离开范围后需重新选择）"), true);
        SynsAPI.synsPlayerAttribute(caster);
        return true;
    }

    private static boolean isTemp(ServerPlayer caster, UUID id, int slot) {
        for (CompoundTag e : tempEntries(caster)) {
            if (e.getString("Id").equals(id.toString()) && e.getInt("Slot") == slot) {
                return true;
            }
        }
        return false;
    }

    private static void addTemp(ServerPlayer caster, UUID id, int slot) {
        CompoundTag data = caster.getPersistentData();
        ListTag list = data.getList(NBT_TEMP, Tag.TAG_COMPOUND);
        CompoundTag e = new CompoundTag();
        e.putString("Id", id.toString());
        e.putInt("Slot", slot);
        list.add(e);
        data.put(NBT_TEMP, list);
    }
}

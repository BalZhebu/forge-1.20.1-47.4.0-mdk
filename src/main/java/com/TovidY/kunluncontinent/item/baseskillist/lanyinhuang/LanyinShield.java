package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 蓝银邪魔镜之灭（第八魂技）的<b>绝对免伤护盾</b>。
 *
 * <h3>规则（用户钦定）</h3>
 * <ul>
 *   <li>护盾存在期间<b>免疫一切伤害</b>（无论多高），只免<b>一次</b> ——
 *       免疫发生即护盾破碎，对周围 {@value #BLAST_RANGE} 格、高度 ±{@value #BLAST_HEIGHT/2} 格内
 *       所有生物造成一次高额群体攻击；</li>
 *   <li>护盾最长存在 {@value #DURATION_TICKS / 20} 秒，到时自动销毁并同样触发群体攻击；</li>
 *   <li>护盾存在期间再释放本技能 = <b>替换</b>（刷新存在时间，不触发破碎攻击）。</li>
 * </ul>
 *
 * <h3>为什么免伤用 {@code LivingAttackEvent} 取消而不是减伤</h3>
 * <p>「绝对免疫」意味着伤害结算根本不该开始 —— 走 {@code LivingHurtEvent} 改 amount
 * 会被 {@code CombatEventHandler}（HIGHEST）的攻击力叠加先动手，也挡不住
 * {@code setHealth(0)} 这类绕过 hurt 的死法。直接在攻击事件以最高优先级取消，
 * 伤害从源头就不存在。⚠️ Forge 取消事件不阻止后续监听器，本监听器自己判
 * {@code isCanceled()} 后直接 return。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID)
public final class LanyinShield {

    /** 护盾存在时长（tick）：15 秒。 */
    public static final int DURATION_TICKS = 300;
    /** 破碎时群体攻击的作用半径（格）。 */
    public static final float BLAST_RANGE = 40.0f;
    /** 破碎时群体攻击的判定高度（格，以护盾持有者为中心上下各一半）。 */
    public static final float BLAST_HEIGHT = 8.0f;

    private static final class Shield {
        int remainingTicks;
        /** 破碎时造成的伤害（释法时算好的 finalDamage）。 */
        final float blastDamage;
        final UUID ownerId;

        Shield(UUID ownerId, float blastDamage) {
            this.ownerId = ownerId;
            this.blastDamage = blastDamage;
            this.remainingTicks = DURATION_TICKS;
        }
    }

    private static final Map<UUID, Shield> ACTIVE = new HashMap<>();

    private LanyinShield() {
    }

    /**
     * 给玩家挂上护盾。已有护盾 = 替换（刷新时长、更新伤害值，不触发破碎）。
     *
     * <p>同时挂一个同长度的 {@code MIRROR_SHIELD} 标记效果 —— 客户端
     * {@code LanyinBindRenderer} 靠它画出持续 15 秒的镜面穹顶（护盾本身是纯服务端状态）。</p>
     *
     * @return true = 新护盾已就位
     */
    public static boolean apply(ServerPlayer player, float blastDamage) {
        ACTIVE.put(player.getUUID(), new Shield(player.getUUID(), blastDamage));
        player.removeEffect(com.TovidY.kunluncontinent.potion.ModEffects.MIRROR_SHIELD.get());
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.TovidY.kunluncontinent.potion.ModEffects.MIRROR_SHIELD.get(),
                DURATION_TICKS, 0, false, false, false));
        return true;
    }

    public static boolean hasShield(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Shield>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Shield> entry = it.next();
            Shield shield = entry.getValue();
            shield.remainingTicks--;
            if (shield.remainingTicks > 0) {
                continue;
            }
            it.remove();
            // 到时自动销毁 → 破碎群体攻击
            ServerPlayer owner = findPlayer(shield.ownerId);
            if (owner != null && owner.isAlive()) {
                owner.removeEffect(com.TovidY.kunluncontinent.potion.ModEffects.MIRROR_SHIELD.get());
                blast(owner, shield.blastDamage);
            }
        }
    }

    /**
     * 免疫一次伤害：护盾持有者被攻击 → 取消伤害、消耗护盾、触发破碎群体攻击。
     *
     * <p>⚠️ 只对 {@code amount > 0} 的攻击生效：{@code LivingAttackEvent} 也会被
     * 0 伤害的「攻击判定」（部分模组 / 药水 / 空手试探）触发，不判的话护盾会
     * 在玩家没真正挨打时莫名炸掉（实测反馈「护盾没到 10 秒就爆了」）。</p>
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.isCanceled() || event.getEntity().level().isClientSide) {
            return;
        }
        if (event.getAmount() <= 0.0F) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Shield shield = ACTIVE.get(player.getUUID());
        if (shield == null) {
            return;
        }
        ACTIVE.remove(player.getUUID());
        event.setCanceled(true);
        player.removeEffect(com.TovidY.kunluncontinent.potion.ModEffects.MIRROR_SHIELD.get());

        player.displayClientMessage(Component.literal("§a§l[邪魔镜破碎]"), true);
        if (player.isAlive()) {
            blast(player, shield.blastDamage);
        }
    }

    /**
     * 破碎：对周围 40 格 / 高度 8 格内所有生物造成一次高额群体攻击 + 特效。
     */
    private static void blast(ServerPlayer owner, float damage) {
        if (!(owner.level() instanceof ServerLevel level) || !(damage > 0.0f)) {
            return;
        }
        double bx = owner.getX();
        double by = owner.getY();
        double bz = owner.getZ();
        AABB box = new AABB(bx - BLAST_RANGE, by - BLAST_HEIGHT / 2.0, bz - BLAST_RANGE,
                bx + BLAST_RANGE, by + BLAST_HEIGHT / 2.0, bz + BLAST_RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != owner && e.isAlive());
        DamageSource source = owner.damageSources().playerAttack(owner);
        for (LivingEntity target : targets) {
            com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem.dealSkillDamage(target, damage, source);
        }

        // ---- 特效：镜面崩碎（着色器：冲击环 + 大爆点）／ 粒子二选一 ----
        if (SkillFxToggle.useShader(owner)) {
            SkillFieldSender.send(owner, SkillEffectStyles.SHOCK_LANYIN, bx, by, bz, BLAST_RANGE, 26);
            SkillFieldSender.send(owner, SkillEffectStyles.BURST_LANYIN_MIRROR_BREAK,
                    bx, by + 1.0, bz, 3.0F, 18);
        }
        level.playSound(null, bx, by, bz,
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 2.0f, 0.7f);
        level.playSound(null, bx, by, bz,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.6f, 0.8f);
    }

    private static ServerPlayer findPlayer(UUID id) {
        var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        return server.getPlayerList().getPlayer(id);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }
}

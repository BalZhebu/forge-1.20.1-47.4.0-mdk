package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.network.SynsAPI;
import com.TovidY.kunluncontinent.potion.ModEffects;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 寄生种子（第六魂技）的<b>持续吸血调度器</b>。
 *
 * <h3>规则（用户钦定）</h3>
 * <ul>
 *   <li>目标每 {@code 0.5 秒}（10 tick）扣除一次<b>自身最大生命值的 0.1%</b>；</li>
 *   <li>扣掉的血量 <b>× 10</b> 返还给施法玩家；</li>
 *   <li>寄生总时长 30 秒；</li>
 *   <li>寄生结束后目标若还活着 → <b>60% 概率</b>获得「免疫寄生」（5 分钟），
 *       期间不能再对他释放寄生种子；</li>
 *   <li>免疫期间再次命中 → 直接拒绝（见 {@code SkillLanyin6} 的提示）。</li>
 * </ul>
 *
 * <h3>为什么单独写一个调度器而不是复用 {@code QishaDots}</h3>
 * <p>寄生每跳要<b>反向治疗施法者</b>并在<b>结束时掷免疫骰</b> ——
 * QishaDots 的 Dot 只会单向打伤害，塞不进这两个回调。</p>
 *
 * <h3>扣血为什么要绕过受击无敌帧</h3>
 * <p>原版 {@code invulnerableTime} 是 20 tick，寄生每 10 tick 一跳，
 * 不清零的话一半的跳会被无敌帧吞掉（表现为「寄生时快时慢」）。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID)
public final class LanyinParasite {

    /** 跳伤间隔（tick）：0.5 秒。 */
    public static final int PULSE_INTERVAL = 10;
    /** 每跳扣除目标最大生命值的比例。 */
    public static final float DRAIN_RATIO = 0.001f;
    /** 寄生总时长（tick）：30 秒。 */
    public static final int DURATION_TICKS = 600;
    /** 结束后获得免疫的概率。 */
    public static final float IMMUNE_CHANCE = 0.6f;
    /** 免疫持续时间（tick）：5 分钟。 */
    public static final int IMMUNE_TICKS = 6000;
    /** 扣除血量返还施法者的倍率。 */
    public static final float HEAL_MULTIPLIER = 10.0f;

    private static final class Seed {
        final UUID casterId;
        final UUID targetId;
        int remainingTicks;
        int timer;

        Seed(UUID casterId, UUID targetId) {
            this.casterId = casterId;
            this.targetId = targetId;
            this.remainingTicks = DURATION_TICKS;
            this.timer = 0;
        }
    }

    private static final List<Seed> ACTIVE = new ArrayList<>();

    private LanyinParasite() {
    }

    /** 对目标种下寄生（若目标免疫寄生则返回 false，由技能侧提示）。 */
    public static boolean apply(ServerPlayer caster, LivingEntity target) {
        if (caster == null || target == null || !target.isAlive()) {
            return false;
        }
        if (target.hasEffect(ModEffects.JISHENG_IMMUNE.get())) {
            return false;
        }
        // 同一目标不叠加第二份寄生（替换成新的一轮）
        ACTIVE.removeIf(s -> s.targetId.equals(target.getUUID()));
        ACTIVE.add(new Seed(caster.getUUID(), target.getUUID()));
        target.addEffect(new MobEffectInstance(ModEffects.JISHENG.get(), DURATION_TICKS, 0, false, true, true));
        return true;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Seed> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Seed seed = it.next();
            seed.remainingTicks--;
            seed.timer++;

            ServerPlayer caster = findPlayer(seed.casterId);
            if (caster == null || !(caster.level() instanceof ServerLevel level)) {
                it.remove();
                continue;
            }
            var entity = level.getEntity(seed.targetId);
            if (!(entity instanceof LivingEntity target) || !target.isAlive()) {
                it.remove();
                continue;
            }

            if (seed.timer >= PULSE_INTERVAL) {
                seed.timer = 0;
                drainPulse(caster, level, target);
            }

            if (seed.remainingTicks <= 0) {
                it.remove();
                target.removeEffect(ModEffects.JISHENG.get());
                // 结束时还活着 → 掷免疫骰
                if (target.isAlive() && target.getRandom().nextFloat() < IMMUNE_CHANCE) {
                    target.addEffect(new MobEffectInstance(
                            ModEffects.JISHENG_IMMUNE.get(), IMMUNE_TICKS, 0, false, true, true));
                }
            }
        }
    }

    /** 一跳：扣目标 0.1% 最大生命（真伤），×10 治疗施法者。 */
    private static void drainPulse(ServerPlayer caster, ServerLevel level, LivingEntity target) {
        float drain = target.getMaxHealth() * DRAIN_RATIO;
        if (drain <= 0.0f) {
            return;
        }
        // 寄生扣血固定为最大生命比例，不吃防御/攻击公式；
        // 清无敌帧，否则 10 tick 一跳会被 20 tick 的受击保护吞一半。
        target.invulnerableTime = 0;
        target.hurt(level.damageSources().magic(), drain);
        // 目标血量也回写 capability（怪物血条走的是 cap.shengming，不回写会出现"扣了血但血条不动"）
        if (target.isAlive()) {
            target.getCapability(com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider.CAPABILITY)
                    .ifPresent(cap -> cap.setShengming(target.getHealth()));
        }

        float heal = drain * HEAL_MULTIPLIER;
        if (caster.isAlive() && heal > 0.0f) {
            // ⚠️ 不能只调 heal()：本项目玩家血量的显示/同步以 capability 的 shengming 为准，
            //    只 heal 不回写 = 玩家血条不动（实测反馈"回血没作用到自己身上"）。
            float max = com.TovidY.kunluncontinent.capability.ModAttributeAPI.getMaxshengming(caster);
            float newHealth = Math.min(max > 0.0f ? max : caster.getMaxHealth(), caster.getHealth() + heal);
            caster.setHealth(newHealth);
            caster.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap ->
                    cap.setShengming(newHealth));
            SynsAPI.synsPlayerAttribute(caster);
        }

        // 每跳在目标身上冒一次种子萌发的爆点（着色器，短时长）
        if (SkillFxToggle.useShader(caster)) {
            SkillFieldSender.send(caster, SkillEffectStyles.BURST_LANYIN_PARASITE,
                    target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 1.1F, 8);
        }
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

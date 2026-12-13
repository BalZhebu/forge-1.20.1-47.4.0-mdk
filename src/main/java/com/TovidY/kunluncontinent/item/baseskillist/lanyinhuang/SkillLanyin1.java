package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.potion.ModEffects;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * 第一魂技 · <b>缠绕</b>（单体控制）。
 *
 * <p>对面前 {@value #RANGE} 格扇形内的生物实施缠绕禁锢（{@code JINGU}：移速归零、无法攻击、
 * 客户端自动渲染锁链环），并造成一次较弱的单体伤害。</p>
 *
 * <h3>禁锢时长（用户钦定）</h3>
 * <p>基础 5 秒；目标比玩家弱则延长（上限 {@value #MAX_SECONDS} 秒，
 * 「最多不进行限制但也不会太长」），比玩家强则最短缩到 {@value #MIN_SECONDS} 秒。
 * 强弱比走 {@link LanyinPower}：玩家/NPC 比等级，带年限生物比年限。</p>
 */
public class SkillLanyin1 extends BaseSkillItem {

    private static final double RANGE = 6.0;
    /** 准心方向夹角的点积阈值（约 ±69°，接近半圆的扇形）。 */
    private static final double CONE_DOT = 0.35;

    /** 禁锢时长：基础 5 秒 / 最短 0.5 秒 / 最长 20 秒。 */
    private static final float BASE_SECONDS = 5.0f;
    private static final float MIN_SECONDS = 0.5f;
    private static final float MAX_SECONDS = 20.0f;

    @Override public float getBaseCost() { return 100f; }
    @Override public float getDamageMultiplier() { return 1.0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.one.description"; }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
        this.runSkill(level, player, finalDamage);
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage,
                              LivingEntity designatedTarget) {
        this.runSkill(level, player, finalDamage);
    }

    private void runSkill(Level level, Player player, float finalDamage) {
        if (level.isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Vec3 look = player.getLookAngle();
        Vec3 base = player.position();

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(SkillTuning.range(RANGE)),
                e -> e != player && e.isAlive()
                        && player.distanceTo(e) <= SkillTuning.range(RANGE)
                        && e.position().subtract(base).normalize().dot(look) > CONE_DOT);

        // ---- 特效：目标身上缠绿色枝条（{@link LanyinBindRenderer} 按标记效果渲染）----
        // 地面只留一圈快速扩散的冲击环（让玩家看清扇形打到了哪），主体在目标身上。
        if (SkillFxToggle.useShader(player) && player instanceof ServerPlayer sp) {
            SkillFieldSender.send(sp, SkillEffectStyles.SHOCK_LANYIN,
                    base.x, base.y, base.z, (float) RANGE, 18);
        }
        if (!SkillFxToggle.useShader(player)) {
            var fx = com.TovidY.kunluncontinent.effect.ParticleFx.of(level, player);
            if (fx != null) {
                double rot = serverLevel.getGameTime() * 0.3;
                fx.budget(500);
                fx.shockRing(ParticleTypes.COMPOSTER, base.add(0, 0.1, 0), RANGE, 0.9, 26);
                for (int i = 0; i < 8; i++) {
                    double a = rot + i * com.TovidY.kunluncontinent.effect.ParticleFx.TAU / 8;
                    fx.line(ParticleTypes.HAPPY_VILLAGER, base.add(0, 0.5, 0),
                            base.add(Math.cos(a) * RANGE * 0.5, 0.9, Math.sin(a) * RANGE * 0.5),
                            0.5, 0.06, 0.0, Vec3.ZERO);
                }
            }
        }
        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.WEEPING_VINES_BREAK, SoundSource.PLAYERS, 1.4f, 0.7f);

        int bound = 0;
        for (LivingEntity target : targets) {
            dealSkillDamage(target, finalDamage, level.damageSources().mobAttack(player));
            if (!target.isAlive()) {
                continue;
            }
            int ticks = LanyinPower.bindTicks(player, target, BASE_SECONDS, MIN_SECONDS, MAX_SECONDS);
            target.addEffect(new MobEffectInstance(ModEffects.JINGU.get(), ticks, 0, false, true, true));
            // 渲染标记：绿色枝条缠绕（与禁锢同长度；JINGU 的金色锁链会被渲染器跳过）
            target.addEffect(new MobEffectInstance(ModEffects.LANYIN_VINE_BIND.get(), ticks, 0, false, false, false));
            bound++;
        }

        String extra = bound > 0 ? " §7缠绕 §e" + bound + " §7个目标" : "";
        player.displayClientMessage(Component.literal("§a§l第一魂技：缠绕！" + extra), true);
    }
}

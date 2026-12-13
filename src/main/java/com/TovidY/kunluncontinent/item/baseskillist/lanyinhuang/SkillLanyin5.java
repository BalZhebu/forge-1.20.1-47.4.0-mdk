package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import static com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem.dealSkillDamage;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * 第五魂技 · <b>蓝银霸皇枪</b>（单体爆发，锁定距离 {@value #RANGE} 格！）。
 *
 * <p>单体锁定释放：V 键锁定一个实体后，凝聚一把蓝色长枪刺过去，
 * 100 格内被锁定的目标直接吃高额单体伤害 —— 锁定距离覆盖为
 * {@link #getTargetingRange()} = {@value #RANGE}（客户端准心拾取与服务端复验共用）。</p>
 *
 * <p>目标为 {@code null}（NPC 释放 / 没锁到人）→ 兜底扫描 12 格内最近的敌人。</p>
 */
public class SkillLanyin5 extends BaseSkillItem {

    /** 锁定/攻击距离（格）：100。 */
    private static final float RANGE = 100.0f;
    /** 兜底扫描距离（NPC / 没锁定时）。 */
    private static final double FALLBACK_RANGE = 12.0;

    @Override public float getBaseCost() { return 320f; }
    @Override public float getDamageMultiplier() { return 3.4f; }
    @Override public int getCastTime() { return 20; }

    @Override public boolean isSingleTarget() { return true; }

    @Override public float getTargetingRange() { return RANGE; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.five.description"; }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
        this.runSkill(level, player, finalDamage, null);
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage,
                              LivingEntity designatedTarget) {
        this.runSkill(level, player, finalDamage, designatedTarget);
    }

    private void runSkill(Level level, Player player, float finalDamage, LivingEntity designated) {
        if (level.isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;

        LivingEntity target = designated;
        if (target != null && (!target.isAlive()
                || player.distanceTo(target) > getTargetingRange() + 0.5f)) {
            target = null;
        }
        if (target == null) {
            target = level.getEntitiesOfClass(LivingEntity.class,
                            player.getBoundingBox().inflate(SkillTuning.range(FALLBACK_RANGE)),
                            e -> e != player && e.isAlive() && player.distanceTo(e) <= SkillTuning.range(FALLBACK_RANGE))
                    .stream().min(Comparator.comparingDouble(player::distanceTo)).orElse(null);
        }
        if (target == null) {
            return;
        }

        player.displayClientMessage(Component.literal("§a§l第五魂技：蓝银霸皇枪！"), true);

        double distance = player.distanceTo(target);
        Vec3 hitPos = target.position().add(0, target.getBbHeight() * 0.5, 0);

        // ---- 特效：几何长枪从施法者飞向目标（三维枪身，不是光束）----
        boolean shader = SkillFxToggle.useShader(player) && player instanceof ServerPlayer;
        if (shader) {
            ServerPlayer sp = (ServerPlayer) player;
            // owner = 施法者（起点），origin = 目标胸口（终点）
            SkillFieldSender.sendAnchored(sp, SkillEffectStyles.SPEAR_LANYIN,
                    hitPos.x, hitPos.y, hitPos.z, (float) Math.max(0.4, target.getBbWidth()), 18);
        } else {
            var fx = com.TovidY.kunluncontinent.effect.ParticleFx.of(level, player);
            if (fx != null) {
                Vec3 from = player.getEyePosition();
                fx.budget(1000);
                fx.line(ParticleTypes.GLOW, from, hitPos, 0.4, 0.12, 0.0, Vec3.ZERO);
                fx.line(ParticleTypes.HAPPY_VILLAGER, from, hitPos, 0.25, 0.08, 0.0, Vec3.ZERO);
                fx.burst(ParticleTypes.SONIC_BOOM, hitPos, 1, 0.0, false);
            }
        }

        dealSkillDamage(target, finalDamage, player.damageSources().playerAttack(player));

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.6f, 0.7f);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.9f, 1.5f);
    }
}

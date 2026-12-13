package com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.treen;

import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.server.level.ServerPlayer;
import com.TovidY.kunluncontinent.effect.ParticleFx;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import static com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem.dealSkillDamage;
import static com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem.TARGETING_RANGE;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * 第三魂技 · 破甲（单体）。
 *
 * <p>单体锁定释放：V 键长按/点按选中准心所指的生物后，突刺直接命中那个目标，
 * <b>不再受自身周围扫描范围的限制</b>（锁定距离见 {@link #TARGETING_RANGE}）。</p>
 *
 * <p>目标为 {@code null}（NPC 用 FakePlayer 释放、或锁定失败）时，
 * 保留旧版兜底逻辑：向前冲刺 + 在自身周围扫描「最近的、在准心方向上的」一个敌人。</p>
 */
public class SkillPohun3 extends BaseSkillItem {

    @Override public float getBaseCost() { return 150f; }

    @Override public float getDamageMultiplier() { return 1.8f; }

    @Override public int getCastTime() { return 20; }

    @Override public boolean isSingleTarget() { return true; }

    @Override
    public String getDescriptionKey() {
        return "skill.pohunqiang.three.description";
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
        this.runSkillLogic(level, player, powerMultiplier, finalDamage, null);
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage,
                              LivingEntity designatedTarget) {
        this.runSkillLogic(level, player, powerMultiplier, finalDamage, designatedTarget);
    }

    private void runSkillLogic(Level level, Player player, float powerMultiplier, float finalDamage,
                               LivingEntity designated) {
        LivingEntity target = designated;
        boolean locked = target != null && target.isAlive();

        // 冲刺方向：锁了目标就朝目标冲；没锁到人（兜底路径）才按准心冲
        if (locked) {
            Vec3 toTarget = target.position().subtract(player.position());
            if (toTarget.horizontalDistanceSqr() > 1.0e-4) {
                Vec3 flat = new Vec3(toTarget.x, 0, toTarget.z).normalize();
                player.setDeltaMovement(flat.x * 2.5, 0.1, flat.z * 2.5);
                player.hurtMarked = true;
            }
        } else {
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(look.x * 2.5, 0.1, look.z * 2.5);
            player.hurtMarked = true;
        }

        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;

            if (locked) {
                // 锁定释放：目标只要还在锁定距离内就直接命中（原版扫描只有 4 格，够不着远目标）
                if (player.distanceTo(target) > TARGETING_RANGE + 0.5F) {
                    target = null;
                }
            } else {
                // ---- 旧版兜底：NPC / 没锁到人 ----
                AABB area = player.getBoundingBox().inflate(SkillTuning.range(3.5));
                List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                        e -> e != player && e.isAlive() && player.distanceTo(e) <= SkillTuning.range(4.0));

                target = targets.stream()
                        .filter(e -> {
                            Vec3 toTarget = e.position().subtract(player.position()).normalize();
                            return player.getLookAngle().dot(toTarget) > 0.4;
                        })
                        .min(Comparator.comparingDouble(player::distanceTo))
                        .orElse(null);
            }

            if (target != null) {
                dealSkillDamage(target, finalDamage, level.damageSources().indirectMagic(player, player));

                // ---- 特效：锁定目标 → 贯穿突刺线 → 破甲碎片环 ----
                boolean shaderFx = SkillFxToggle.useShader(player) && player instanceof ServerPlayer;
                if (shaderFx) {
                    ServerPlayer sp = (ServerPlayer) player;
                    SkillFieldSender.send(sp, SkillEffectStyles.BURST_POHUN, sp.getX(), sp.getY(), sp.getZ(), 1.4F, 12);
                }
                ParticleFx fx = shaderFx ? null : ParticleFx.of(level, player);
                if (fx != null) {
                    Vec3 origin = player.getEyePosition();
                    Vec3 hitPos = target.position().add(0, target.getBbHeight() * 0.55, 0);
                    Vec3 dir = hitPos.subtract(origin).normalize();
                    double rot = serverLevel.getGameTime() * 0.4;

                    fx.budget(1100);
                    // 突刺轨迹：锥形枪芒 + 贴线残影
                    fx.cone(ParticleTypes.CRIT, origin, dir, origin.distanceTo(hitPos), 0.35, 24, rot, 5);
                    fx.line(ParticleTypes.END_ROD, origin, hitPos, 0.4, 0.03, 0.0, Vec3.ZERO);
                    // 命中点：破甲碎片向外崩解
                    fx.dashedRing(ParticleTypes.SOUL_FIRE_FLAME, hitPos, ParticleFx.Axis.Y, 0.9, 8, 0.45, rot, 0.04);
                    fx.dashedRing(ParticleTypes.SOUL_FIRE_FLAME, hitPos, ParticleFx.Axis.X, 0.9, 8, 0.45, -rot, 0.04);
                    fx.burst(ParticleTypes.ENCHANTED_HIT, hitPos, 20, 0.45, true);
                    fx.sphere(ParticleTypes.SOUL, hitPos, 0.8, 22, 1.0, 0.02);
                    fx.dot(ParticleTypes.FLASH, hitPos);
                }

                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.2f, 1.5f);
                player.displayClientMessage(Component.literal("§c§l第三魂技：破甲突刺！"), true);
            }
        }
    }
}
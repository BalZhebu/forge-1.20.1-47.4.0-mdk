package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 第四魂技 · <b>蓝银突刺阵</b>（大范围高伤害）。
 *
 * <p>对周围 {@value #RANGE} 格的敌人造成一次伤害 ——
 * 特效为<b>每个敌人脚下</b>炸出绿色突刺（着色器法阵 + 竖直蓝银光柱），
 * 再吃一发从脚底贯穿的突刺伤害。</p>
 */
public class SkillLanyin4 extends BaseSkillItem {

    private static final double RANGE = 25.0;

    @Override public float getBaseCost() { return 500f; }
    @Override public float getDamageMultiplier() { return 3.2f; }
    @Override public int getCastTime() { return 20; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.four.description"; }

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
        Vec3 base = player.position();

        AABB box = new AABB(base.x - RANGE, base.y - RANGE, base.z - RANGE,
                base.x + RANGE, base.y + RANGE, base.z + RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && e.distanceToSqr(base) <= SkillTuning.rangeSqr(RANGE * RANGE));

        // ---- 特效：每个目标脚下钻出藤蔓向上突刺（三维几何，见 VineSpikeEffect）----
        boolean shader = player instanceof ServerPlayer sp && SkillFxToggle.useShader(player);
        if (shader) {
            ServerPlayer sp = (ServerPlayer) player;
            for (LivingEntity target : targets) {
                Vec3 c = target.position();
                SkillFieldSender.send(sp, SkillEffectStyles.VINE_SPIKE,
                        c.x, c.y, c.z, Math.max(0.9F, target.getBbWidth() * 1.2F), 20);
            }
        }

        for (LivingEntity target : targets) {
            dealSkillDamage(target, finalDamage, level.damageSources().mobAttack(player));
            Vec3 c = target.position();
            if (!shader) {
                var fx = com.TovidY.kunluncontinent.effect.ParticleFx.of(level, player);
                if (fx != null) {
                    fx.column(ParticleTypes.HAPPY_VILLAGER, ParticleTypes.GLOW, c, 0.5, 4.0, 3,
                            serverLevel.getGameTime() * 0.4, com.TovidY.kunluncontinent.effect.ParticleFx.TAU, 0.4);
                    fx.burst(ParticleTypes.GLOW, c.add(0, target.getBbHeight() * 0.5, 0), 16, 0.6, true);
                }
            }
        }

        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.SWEET_BERRY_BUSH_BREAK, SoundSource.PLAYERS, 2.0f, 0.5f);
        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2f, 1.4f);
        player.displayClientMessage(Component.literal("§a§l第四魂技：蓝银突刺阵！"), true);
    }
}

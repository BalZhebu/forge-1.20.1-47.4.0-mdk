package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.effect.ParticleFx;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldFx;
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

/**
 * 第八魂技 · <b>蓝银邪魔镜之灭</b>（绝对免伤护盾）。
 *
 * <p>给自己挂一面邪魔镜：存在期间<b>免疫一切伤害（只免一次）</b>，
 * 免疫发生 / 15 秒到时镜面破碎，对周围 40 格（高度 8）内所有生物造成一次高额群体攻击。
 * 期间再次释放 = 替换护盾（刷新时长，不触发破碎）。全部逻辑在 {@link LanyinShield}。</p>
 *
 * <p>破碎伤害 = 本技能的 {@code finalDamage}（倍率 2.2 × 技能基底 × 年限倍率）。</p>
 */
public class SkillLanyin8 extends BaseSkillItem {

    @Override public float getBaseCost() { return 780f; }
    @Override public float getDamageMultiplier() { return 2.2f; }
    @Override public int getCastTime() { return 30; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.eight.description"; }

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
        if (level.isClientSide || !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean replaced = LanyinShield.hasShield(sp);
        LanyinShield.apply(sp, finalDamage);

        if (replaced) {
            player.displayClientMessage(Component.literal("§a§l邪魔镜已替换（时长重置）"), true);
        } else {
            player.displayClientMessage(Component.literal("§a§l第八魂技：蓝银邪魔镜之灭！§7破碎时可反炸周围 40 格"), true);
        }

        // ---- 特效：贴身镜面阵（着色器）／ 粒子 ----
        if (SkillFxToggle.useShader(player)) {
            SkillFieldFx.atEntity(sp, SkillEffectStyles.SIGIL_LANYIN_MIRROR, 2.2F, 46);
        } else {
            ParticleFx fx = ParticleFx.of(level, player);
            if (fx != null) {
                Vec3 base = player.position();
                double rot = serverLevel.getGameTime() * 0.4;
                fx.budget(600);
                fx.circle(ParticleTypes.GLOW, base.add(0, 1.0, 0), ParticleFx.Axis.Y, 1.6, 18, rot, 0.02);
                fx.circle(ParticleTypes.END_ROD, base.add(0, 1.0, 0), ParticleFx.Axis.X, 1.6, 14, -rot, 0.02);
                fx.circle(ParticleTypes.END_ROD, base.add(0, 1.0, 0), ParticleFx.Axis.Z, 1.6, 14, rot, 0.02);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 1.6f, 0.8f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.8f);
    }
}

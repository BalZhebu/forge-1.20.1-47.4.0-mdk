package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.effect.ParticleFx;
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
 * 第九魂技 · <b>蓝银天青龙之魂</b>（巨额范围伤害）。
 *
 * <p>龙头砸向地面：对面前 {@code 50 × 50 × 30} 范围（以玩家为中心的 50×50 底面、
 * 竖直 30 格）造成一次巨额伤害 —— 倍率对齐天使终焉救赎（8.0）与七杀·灭魂（7.5）。</p>
 */
public class SkillLanyin9 extends BaseSkillItem {

    /** 底面半径（50 × 50）。 */
    private static final double HALF_W = 25.0;
    /** 竖直范围：脚下 6 格到头顶 24 格（共 30）。 */
    private static final double DOWN = 6.0;
    private static final double UP = 24.0;

    @Override public float getBaseCost() { return 950f; }
    @Override public float getDamageMultiplier() { return 8.5f; }
    @Override public int getCastTime() { return 40; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.nine.description"; }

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
        Vec3 look = player.getLookAngle();

        // 「面前」：以玩家朝向为长轴的 50×50 矩形（沿视线前推 12 格作中心）
        Vec3 center = base.add(look.scale(12.0).multiply(1, 0, 1).normalize().scale(12.0));
        AABB box = new AABB(
                center.x - HALF_W, base.y - DOWN, center.z - HALF_W,
                center.x + HALF_W, base.y + UP, center.z + HALF_W);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive());

        // ---- 特效：龙头砸地 —— 天空龙柱 + 大阵 + 双重冲击环 ----
        boolean shader = player instanceof ServerPlayer sp && SkillFxToggle.useShader(player);
        if (shader) {
            ServerPlayer sp = (ServerPlayer) player;
            SkillFieldSender.send(sp, SkillEffectStyles.BEAM_LANYIN_HEAVEN,
                    center.x, center.y, center.z, 30.0F, 40);
            SkillFieldSender.send(sp, SkillEffectStyles.SIGIL_LANYIN_DRAGON,
                    center.x, center.y, center.z, (float) HALF_W, 46);
            SkillFieldSender.send(sp, SkillEffectStyles.SHOCK_LANYIN,
                    center.x, center.y, center.z, (float) HALF_W, 30);
            SkillFieldSender.send(sp, SkillEffectStyles.BURST_LANYIN,
                    center.x, center.y + 1.0, center.z, 4.0F, 22);
        } else {
            ParticleFx fx = ParticleFx.of(level, player);
            if (fx != null) {
                double rot = serverLevel.getGameTime() * 0.3;
                fx.budget(2000);
                fx.column(ParticleTypes.GLOW, ParticleTypes.HAPPY_VILLAGER, center, 2.2, 26.0, 6, rot, ParticleFx.TAU, 0.5);
                fx.polygon(ParticleTypes.HAPPY_VILLAGER, base.add(0, 0.05, 0), ParticleFx.Axis.Y, HALF_W, 16, rot, 0);
                fx.shockRing(ParticleTypes.GLOW, center.add(0, 0.1, 0), HALF_W, 2.2, 46);
                fx.shockRing(ParticleTypes.COMPOSTER, center.add(0, 0.1, 0), HALF_W * 0.7, 1.8, 40);
                fx.burst(ParticleTypes.SONIC_BOOM, center.add(0, 1.2, 0), 2, 0.0, false);
            }
        }
        level.playSound(null, center.x, center.y, center.z(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.6f, 0.7f);
        level.playSound(null, center.x, center.y, center.z(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0f, 0.6f);

        for (LivingEntity target : targets) {
            dealSkillDamage(target, finalDamage, level.damageSources().mobAttack(player));
        }

        player.displayClientMessage(Component.literal(
                "§a§l第九魂技：蓝银天青龙之魂！§7命中 §e" + targets.size() + " §7个目标"), true);
    }
}

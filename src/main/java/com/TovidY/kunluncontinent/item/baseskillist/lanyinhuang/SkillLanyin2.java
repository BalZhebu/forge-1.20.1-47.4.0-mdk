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
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 第二魂技 · <b>穿刺</b>（群体伤害）。
 *
 * <p>绿色蓝银草化作藤蔓刺去：对面前 {@value #RANGE} 格内的所有敌人造成一次群体伤害。
 * 倍率对齐其它武魂的第二魂技（八荒横扫 1.6 / 七杀血刃 2.6 → 本技 1.8）。</p>
 */
public class SkillLanyin2 extends BaseSkillItem {

    private static final double RANGE = 7.0;
    private static final double CONE_DOT = 0.3;

    @Override public float getBaseCost() { return 120f; }
    @Override public float getDamageMultiplier() { return 1.8f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.two.description"; }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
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

        // ---- 特效：每个目标一条「从施法者身上甩出、扎进目标体内」的绿色藤蔓 ----
        boolean shader = SkillFxToggle.useShader(player) && player instanceof ServerPlayer;
        if (shader) {
            ServerPlayer sp = (ServerPlayer) player;
            for (LivingEntity target : targets) {
                Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0);
                // owner = 施法者（起点），origin = 目标胸口（终点）
                SkillFieldSender.sendAnchored(sp, SkillEffectStyles.VINE_TENDRIL,
                        c.x, c.y, c.z, Math.max(0.4F, target.getBbWidth()), 14);
            }
        } else {
            var fx = com.TovidY.kunluncontinent.effect.ParticleFx.of(level, player);
            if (fx != null) {
                fx.budget(700);
                for (LivingEntity target : targets) {
                    Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0);
                    fx.line(ParticleTypes.HAPPY_VILLAGER, base.add(0, 1.5, 0), to, 0.5, 0.1, 0.0, Vec3.ZERO);
                }
            }
        }
        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.SWEET_BERRY_BUSH_BREAK, SoundSource.PLAYERS, 1.6f, 0.6f);

        for (LivingEntity target : targets) {
            dealSkillDamage(target, finalDamage, level.damageSources().mobAttack(player));
        }

        player.displayClientMessage(Component.literal("§a§l第二魂技：穿刺！"), true);
    }
}

package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.effect.ParticleFx;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseZhenshenSkill;
import com.TovidY.kunluncontinent.potion.ModEffects;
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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.phys.Vec3;

/**
 * 第七魂技 · <b>蓝银真身</b> —— 开关型魂技，见 {@link BaseZhenshenSkill}。
 *
 * <p>增幅：基础属性全属性 +100%（{@code LanyinhuangEffect}），
 * 生命上限（面板）+30%。</p>
 */
public class SkillLanyin7 extends BaseZhenshenSkill {

    @Override public float getBaseCost() { return 550f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.lanyinhuang.7.description";
    }

    @Override protected MobEffect getZhenshenEffect() { return ModEffects.LANYINHUANG.get(); }

    @Override protected String getActiveMessage() { return "§a§l蓝银真身"; }

    @Override
    protected void playActivateFx(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(Component.literal("§a§l第七魂技：蓝银真身！"), true);

        // ---- 特效：蓝银真身 —— 蔓藤大阵 + 蓝绿光柱环绕 + 藤蔓螺旋 ----
        if (SkillFxToggle.useShader(player)) {
            SkillFieldFx.atEntity(player, SkillEffectStyles.SIGIL_LANYIN_ZHENSHEN, 2.8F, 60);
            SkillFieldSender.send(player, SkillEffectStyles.BEAM_LANYIN_PILLAR,
                    player.getX(), player.getY(), player.getZ(), 5.0F, 40);
        }
        ParticleFx fx = SkillFxToggle.useShader(player) ? null : ParticleFx.of(level, player);
        if (fx != null) {
            Vec3 base = player.position();
            double rot = level.getGameTime() * 0.32;
            fx.budget(1700);
            fx.magicCircle(ParticleTypes.HAPPY_VILLAGER, ParticleTypes.GLOW,
                    base.add(0, 0.1, 0), ParticleFx.Axis.Y, 3.0, rot);
            fx.star(ParticleTypes.GLOW, base.add(0, 0.15, 0), ParticleFx.Axis.Y, 4.0, 1.6, 6, rot, 0.03);
            fx.spiral(ParticleTypes.HAPPY_VILLAGER, base.add(0, 0.2, 0), ParticleFx.Axis.Y,
                    3.0, 0.6, 6.0, 2.4, -rot, 110, 0.06);
            fx.spiral(ParticleTypes.GLOW, base.add(0, 0.2, 0), ParticleFx.Axis.Y,
                    3.0, 0.6, 6.0, 2.4, -rot + Math.PI, 110, 0.06);
            fx.burst(ParticleTypes.COMPOSTER, base.add(0, 0.8, 0), 30, 1.0, true);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WEEPING_VINES_BREAK, SoundSource.PLAYERS, 1.8f, 0.6f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.5f);
    }

    @Override
    protected void playDeactivateFx(ServerLevel level, ServerPlayer player) {
        if (SkillFxToggle.useShader(player)) {
            SkillFieldSender.send(player, SkillEffectStyles.SHOCK_LANYIN,
                    player.getX(), player.getY(), player.getZ(), 4.0F, 16);
        } else {
            ParticleFx fx = ParticleFx.of(level, player);
            if (fx != null) {
                fx.shockRing(ParticleTypes.GLOW, player.position().add(0, 0.1, 0), 4.0, 1.6, 26);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WEEPING_VINES_BREAK, SoundSource.PLAYERS, 1.2f, 1.0f);
    }
}

package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.two;

import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSkills;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseBuffSkill;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;

/**
 * 七宝琉璃塔·第二魂技 <b>二曰速</b> —— 开关型（与第七魂技真身同机制）。
 * 增幅：最终面板闪避与吸血各 +50%~210%（随等级线性）；移速直接挂在效果上
 * （见 {@code QibaoSuEffect} 的属性修饰符，最高约 +32%）。
 */
public class SkillQibao2 extends BaseBuffSkill {

    private static final float MIN = 0.50f;
    private static final float MAX = 2.10f;
    public static final float UPKEEP = 1.0f;

    @Override public float getBaseCost() { return 100f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.two.description";
    }

    @Override protected String getToggleId() { return "qibao_su"; }

    @Override
    protected MobEffect resolveBuffEffect(ServerPlayer player) {
        return ModEffects.QIBAO_SU.get();
    }

    @Override
    protected int getBuffAmplifier() {
        return QibaoSkills.amplifier(MIN);
    }

    @Override
    protected int getBuffAmplifier(ServerPlayer player) {
        return QibaoSkills.amplifier(QibaoSkills.ratio(MIN, MAX, player));
    }

    @Override protected float getUpkeepMultiplier() { return UPKEEP; }

    @Override protected boolean persistsWithoutWuhun() { return true; }

    @Override protected String getActiveMessage() { return "§b§l第二魂技：二曰速！"; }

    @Override
    protected void playActivateFx(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(getActiveMessage()), true);
    }

    @Override
    protected void playDeactivateFx(ServerLevel level, ServerPlayer player) {
        // 开关特效已统一移除：增益开启期间的环绕表现由 QibaoAura 持续负责
    }
}

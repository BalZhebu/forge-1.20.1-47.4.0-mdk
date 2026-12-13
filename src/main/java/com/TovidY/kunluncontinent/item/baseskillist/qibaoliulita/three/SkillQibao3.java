package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.three;

import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSkills;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseBuffSkill;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;

/**
 * 七宝琉璃塔·第三魂技 <b>三曰魂</b> —— 开关型（与第七魂技真身同机制）。
 * 增幅：最大精神力上限与最大生命各 +60%~220%（随等级线性）。
 * <p>精神力上限增幅通过 {@code QibaoHunEffect}（实现 {@code JingshenliAttribute}）
 * 接入 {@code ModAttributeAPI#getMaxjingshenli}。</p>
 */
public class SkillQibao3 extends BaseBuffSkill {

    private static final float MIN = 0.60f;
    private static final float MAX = 2.20f;
    public static final float UPKEEP = 1.0f;

    @Override public float getBaseCost() { return 150f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.three.description";
    }

    @Override protected String getToggleId() { return "qibao_hun"; }

    @Override
    protected MobEffect resolveBuffEffect(ServerPlayer player) {
        return ModEffects.QIBAO_HUN.get();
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

    @Override protected String getActiveMessage() { return "§b§l第三魂技：三曰魂！"; }

    @Override
    protected void playActivateFx(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(getActiveMessage()), true);
    }

    @Override
    protected void playDeactivateFx(ServerLevel level, ServerPlayer player) {
        // 开关特效已统一移除：增益开启期间的环绕表现由 QibaoAura 持续负责
    }
}

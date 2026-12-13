package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.six;

import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSkills;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseBuffSkill;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;

/**
 * 七宝琉璃塔·第六魂技 <b>六曰增</b> —— 开关型（与第七魂技真身同机制）。
 * 增幅：全属性 +75%~240%（<b>不含最大精神力</b>，随等级线性）。
 */
public class SkillQibao6 extends BaseBuffSkill {

    private static final float MIN = 0.75f;
    private static final float MAX = 2.40f;
    public static final float UPKEEP = 1.0f;

    @Override public float getBaseCost() { return 220f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.six.description";
    }

    @Override protected String getToggleId() { return "qibao_zeng"; }

    @Override
    protected MobEffect resolveBuffEffect(ServerPlayer player) {
        return ModEffects.QIBAO_ZENG.get();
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

    @Override protected String getActiveMessage() { return "§b§l第六魂技：六曰增！"; }

    @Override
    protected void playActivateFx(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(getActiveMessage()), true);
    }

    @Override
    protected void playDeactivateFx(ServerLevel level, ServerPlayer player) {
        // 开关特效已统一移除：增益开启期间的环绕表现由 QibaoAura 持续负责
    }
}

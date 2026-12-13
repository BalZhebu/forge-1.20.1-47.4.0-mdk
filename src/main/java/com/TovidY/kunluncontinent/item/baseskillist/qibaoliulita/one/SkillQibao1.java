package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.one;

import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSkills;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseBuffSkill;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;

/**
 * 七宝琉璃塔·第一魂技 <b>一曰力</b> —— 开关型（与第七魂技真身同机制）：
 * 自由开关、无一次性能耗、开启期间<b>每秒扣一次维持费</b>；
 * <b>关闭武魂后增益保留</b>（Persist 常驻，维持费单独结算）。
 *
 * <p>增幅：最终物攻 +40%~200%（随玩家等级线性，99 级取满）。</p>
 */
public class SkillQibao1 extends BaseBuffSkill {

    private static final float MIN = 0.40f;
    private static final float MAX = 2.00f;
    /** 武魂维持倍率保持 1（七宝增益的维持费改为 {@code QibaoSupport} 按人头显式收费）。 */
    public static final float UPKEEP = 1.0f;

    @Override public float getBaseCost() { return 120f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.one.description";
    }

    @Override protected String getToggleId() { return "qibao_li"; }

    @Override
    protected MobEffect resolveBuffEffect(ServerPlayer player) {
        return ModEffects.QIBAO_LI.get();
    }

    @Override
    protected int getBuffAmplifier() {
        return QibaoSkills.amplifier(MIN);   // 无玩家上下文的兜底（NPC 路径）
    }

    @Override
    protected int getBuffAmplifier(ServerPlayer player) {
        return QibaoSkills.amplifier(QibaoSkills.ratio(MIN, MAX, player));
    }

    @Override protected float getUpkeepMultiplier() { return UPKEEP; }

    @Override protected boolean persistsWithoutWuhun() { return true; }

    @Override protected String getActiveMessage() { return "§b§l第一魂技：一曰力！"; }

    @Override
    protected void playActivateFx(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(getActiveMessage()), true);
    }

    @Override
    protected void playDeactivateFx(ServerLevel level, ServerPlayer player) {
        // 开关特效已统一移除：增益开启期间的环绕表现由 QibaoAura 持续负责
    }
}

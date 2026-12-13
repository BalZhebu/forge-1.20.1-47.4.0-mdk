package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.seven;

import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseZhenshenSkill;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;

/**
 * 七宝琉璃塔·第七魂技 <b>七宝真身</b> —— 开关型，状态机全在 {@code BaseZhenshenSkill} /
 * {@code ZhenshenState}，与其它五个真身完全一致。
 *
 * <p>开启期间：<b>所有魂技的精神力消耗 −30%</b>（含自身的其它技能），
 * 落点在 {@code BaseSkillItem#getFinalCost(Player, float)}（tooltip / 前置校验 /
 * 实扣三处共用）。本体不提供属性增幅（真身增益是纯标记效果）。</p>
 */
public class SkillQibao7 extends BaseZhenshenSkill {

    @Override public float getBaseCost() { return 550f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.seven.description";
    }

    @Override
    protected MobEffect getZhenshenEffect() {
        return ModEffects.QIBAOLIULITA_ZHENSHEN.get();
    }

    @Override
    protected String getActiveMessage() {
        return "§b§l七宝真身";
    }

    @Override
    protected void playActivateFx(ServerLevel level, ServerPlayer player) {
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("§b§l第七魂技：七宝真身！"), true);
        // 开关特效已统一移除：环绕表现由 QibaoAura 持续负责
    }

    @Override
    protected void playDeactivateFx(ServerLevel level, ServerPlayer player) {
        // 关闭无特效（同上）
    }
}

package com.TovidY.kunluncontinent.potion.specialeffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 缠绕（蓝银皇一魂技）的<b>客户端渲染标记</b>。
 *
 * <p>禁锢本身走 {@code JINGU}（移速归零 + 无法攻击）；本效果同长度存在，
 * 只给客户端 {@code LanyinBindRenderer} 一个信号：「这个实体要画绿色枝条缠绕」。
 * 之所以不直接复用 {@code JINGU}：那个是天使也在用的公共效果，渲染不能混。</p>
 */
public class LanyinVineBindEffect extends MobEffect {

    public LanyinVineBindEffect() {
        super(MobEffectCategory.HARMFUL, 0x3FD97A);
    }
}

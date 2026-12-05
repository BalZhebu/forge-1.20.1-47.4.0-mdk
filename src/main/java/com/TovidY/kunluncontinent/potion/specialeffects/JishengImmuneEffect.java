package com.TovidY.kunluncontinent.potion.specialeffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 免疫寄生（蓝银皇六魂技）的<b>可见标记</b>。
 *
 * <p>寄生结束 60% 概率获得，持续 5 分钟；期间该目标不能再被种下寄生
 * （判定点在 {@code LanyinParasite#apply}）。纯标记，无 tick 逻辑。</p>
 */
public class JishengImmuneEffect extends MobEffect {

    public JishengImmuneEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9FFFB0);
    }
}

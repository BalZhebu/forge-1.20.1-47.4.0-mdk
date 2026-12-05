package com.TovidY.kunluncontinent.potion.specialeffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 寄生（蓝银皇六魂技）的<b>可见标记</b>。
 *
 * <p>扣血本身不走效果 tick —— 见 {@code LanyinParasite}（要反向治疗施法者 +
 * 结束时掷免疫骰，{@code MobEffect} 塞不进这两个回调）。这里只负责让目标身上
 * 显示一个可见 debuff 图标 + 计时。</p>
 */
public class JishengEffect extends MobEffect {

    public JishengEffect() {
        super(MobEffectCategory.HARMFUL, 0x59E6A0);
    }
}

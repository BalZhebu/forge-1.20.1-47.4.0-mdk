package com.TovidY.kunluncontinent.potion.specialeffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 蛛网束缚（蓝银皇三魂技）的<b>客户端渲染标记</b>。
 *
 * <p>与 {@code LANYIN_VINE_BIND} 同理：禁锢走 {@code JINGU}，本效果只让客户端
 * {@code LanyinBindRenderer} 在实体身上画绿色蛛网包裹。</p>
 */
public class LanyinWebBindEffect extends MobEffect {

    public LanyinWebBindEffect() {
        super(MobEffectCategory.HARMFUL, 0x8CFFC4);
    }
}

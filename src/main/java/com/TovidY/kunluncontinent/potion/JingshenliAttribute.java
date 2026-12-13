package com.TovidY.kunluncontinent.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

/**
 * 「影响<b>最大精神力</b>」的 MobEffect 专用接口。
 *
 * <p>{@link PotionAttribute} 只覆盖 11 项战斗属性，没有精神力 ——
 * 而 {@code ModAttributeAPI#getMaxjingshenli} 原来只读玩家 capability，
 * 效果类无从插手。七宝琉璃塔的第三魂技「三曰魂」要增幅最大精神力上限，
 * 所以补了这条口子：实现本接口的效果会在最大精神力聚合时被扫描到，
 * 返回值 = 「在当前聚合值之上再加多少」（与 {@code PotionAttribute} 同语义）。</p>
 */
public interface JingshenliAttribute {

    /**
     * @param value 当前已聚合的最大精神力（裸值 + 加点），返回值会直接加在它上面
     */
    float getMaxjingshenli(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value);
}

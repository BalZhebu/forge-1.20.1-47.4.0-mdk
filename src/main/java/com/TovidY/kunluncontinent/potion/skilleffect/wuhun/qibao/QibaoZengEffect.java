package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;

/**
 * 七宝琉璃塔·六曰增：全属性 +75%~240%（<b>不含最大精神力</b>）。
 * 覆盖 {@link com.TovidY.kunluncontinent.potion.PotionAttribute} 的全部 12 项战斗属性。
 */
public class QibaoZengEffect extends QibaoBuffEffect {

    public QibaoZengEffect() {
        super(0xC9A6F0);
    }

    @Override public float getWugong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getWufang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getMaxshengming(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getBaojilv(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getBaojishanghai(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getZhenshang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getWuchuan(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getKangbao(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getXixue(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getMinghzong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getShanbi(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
    @Override public float getShengminghuifu(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return v * ratio(en); }
}

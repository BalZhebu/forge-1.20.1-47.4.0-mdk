package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;

/**
 * 七宝琉璃塔·四曰防：最终<b>防御</b>与<b>最大生命</b>各 +70%~230%。
 */
public class QibaoFangEffect extends QibaoBuffEffect {

    public QibaoFangEffect() {
        super(0xF2E6B0);
    }

    @Override
    public float getWufang(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry);
    }

    @Override
    public float getMaxshengming(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry) * 0.5f;   // 2026-12-16 削弱：生命只吃一半比例（+10%~40%）
    }

    // ---- 其余属性不增幅 ----
    @Override public float getWugong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getBaojishanghai(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getBaojilv(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getZhenshang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getWuchuan(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getKangbao(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getXixue(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMinghzong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShanbi(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShengminghuifu(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
}

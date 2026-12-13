package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;

/**
 * 七宝琉璃塔·五曰攻：最终<b>物攻</b>与<b>物穿</b>各 +80%~250%，
 * 并<b>固定</b>附加 +20% 暴击率、+100% 暴击伤害（不随比例放大）。
 *
 * <p>单位口径：{@code baojilv} / {@code baojishanghai} 都是「百分点」，
 * 所以固定加成直接返回 {@code 20f} / {@code 100f}。</p>
 */
public class QibaoGongEffect extends QibaoBuffEffect {

    /** 固定暴击率加成（百分点）。 */
    public static final float FIXED_BAOJILV = 20.0f;
    /** 固定暴击伤害加成（百分点，100 = +100%）。 */
    public static final float FIXED_BAOJISHANGHAI = 100.0f;

    public QibaoGongEffect() {
        super(0xE86A5A);
    }

    @Override
    public float getWugong(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry);
    }

    @Override
    public float getWuchuan(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry);
    }

    @Override
    public float getBaojilv(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return FIXED_BAOJILV;
    }

    @Override
    public float getBaojishanghai(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return FIXED_BAOJISHANGHAI;
    }

    // ---- 其余属性不增幅 ----
    @Override public float getWufang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getZhenshang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getKangbao(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getXixue(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMinghzong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShanbi(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShengminghuifu(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMaxshengming(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
}

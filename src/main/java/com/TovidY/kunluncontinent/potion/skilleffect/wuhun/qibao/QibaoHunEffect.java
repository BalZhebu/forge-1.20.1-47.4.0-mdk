package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import com.TovidY.kunluncontinent.potion.JingshenliAttribute;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;

/**
 * 七宝琉璃塔·三曰魂：最终<b>最大精神力上限</b>与<b>最大生命</b>各 +60%~220%。
 *
 * <p>精神力上限通过 {@link JingshenliAttribute} 接入
 * {@code ModAttributeAPI#getMaxjingshenli} 的效果扫描 ——
 * 这是全项目唯一会增幅精神力上限的增益效果。</p>
 */
public class QibaoHunEffect extends QibaoBuffEffect implements JingshenliAttribute {

    public QibaoHunEffect() {
        super(0x9FD8FF);
    }

    @Override
    public float getMaxjingshenli(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry);
    }

    @Override
    public float getMaxshengming(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry) * 0.5f;   // 2026-12-16 削弱：生命只吃一半比例（+12.5%~40%）
    }

    // ---- 其余属性不增幅 ----
    @Override public float getWugong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getWufang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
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

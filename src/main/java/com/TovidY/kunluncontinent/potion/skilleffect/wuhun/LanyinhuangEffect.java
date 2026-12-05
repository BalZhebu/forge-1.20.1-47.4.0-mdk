package com.TovidY.kunluncontinent.potion.skilleffect.wuhun;

import com.TovidY.kunluncontinent.potion.PotionAttribute;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

/**
 * 蓝银真身（第七魂技）的属性增幅。
 *
 * <h3>数值（用户钦定）</h3>
 * <ul>
 *   <li><b>基础属性全属性增幅 100%</b>：攻击 / 武防 / 暴伤 / 暴率 / 真伤 / 物穿 /
 *       抗暴 / 吸血 / 命中 / 闪避 / 回春，全部 {@code value × 1.0f}（即翻倍）；</li>
 *   <li><b>面板属性增加 30%</b>：生命上限 {@code value × 0.3f}。</li>
 * </ul>
 *
 * <p>对比参照：裂虎真身是 攻 +65% / 防 +10% / 暴伤 +25% / 暴率 +10% / 生命 +30%，
 * 蓝银真身控制系本体伤害弱，靠全面翻倍拉平。</p>
 */
public class LanyinhuangEffect extends MobEffect implements PotionAttribute {

    public LanyinhuangEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x59E6A0);
    }

    @Override public float getWugong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getWufang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getBaojishanghai(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getBaojilv(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getZhenshang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getWuchuan(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getKangbao(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getXixue(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getMinghzong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getShanbi(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getShengminghuifu(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 1.0f; }
    @Override public float getMaxshengming(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> t, float value) { return value * 0.3f; }
}

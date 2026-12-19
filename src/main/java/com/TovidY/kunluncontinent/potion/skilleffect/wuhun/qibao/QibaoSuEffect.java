package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;
import java.util.UUID;

/**
 * 七宝琉璃塔·二曰速：最终面板<b>闪避</b>与<b>吸血</b>各 +50%~210%；
 * 移动速度通过属性修饰符直接挂在效果上（比例越大移速越快，最高约 +15%）。
 *
 * <p>移速做成效果自带的属性修饰符而不是单独挂原版速度效果 ——
 * 这样「二曰速」就是单效果，能进 {@code BuffToggleState} 开关状态机
 * （一个条目只管一个效果）。数值 = 0.0025 × (amplifier + 1)，
 * amplifier 是比例×100（50~210）→ 移速 +7.7%~31.7%。</p>
 */
public class QibaoSuEffect extends QibaoBuffEffect {

    private static final UUID SPEED_UUID = UUID.fromString("7ca7ce41-2f0e-4b1e-9c3d-0f4e9d6a17b2");

    public QibaoSuEffect() {
        super(0x6FE3C4);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_UUID.toString(),
                0.0025D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public float getShanbi(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry);
    }

    @Override
    public float getXixue(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        return value * ratio(entry);
    }

    // ---- 其余属性不增幅 ----
    @Override public float getWugong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getWufang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getBaojishanghai(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getBaojilv(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getZhenshang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getWuchuan(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getKangbao(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMinghzong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShengminghuifu(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMaxshengming(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
}

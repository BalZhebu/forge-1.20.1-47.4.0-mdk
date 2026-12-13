package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;

/**
 * 七宝琉璃塔·七宝真身的<b>标记</b>效果：本体不提供任何属性增幅。
 *
 * <p>真身的真正收益是「所有魂技的精神力消耗 −30%」（含自身其它技能），
 * 逻辑在 {@code BaseSkillItem#getFinalCost(Player, float)} 里读
 * {@code ZhenshenState} 判定 —— 这里只负责图标、真身状态机的增益载体，
 * 以及让 {@code ZhenshenState} 能像其它五个真身一样续期/自动关闭。</p>
 */
public class QibaoliulitaZhenshenEffect extends QibaoBuffEffect {

    public QibaoliulitaZhenshenEffect() {
        super(0x7FD8E8);
    }

    // ---- 纯标记：全部 0 ----
    @Override public float getWugong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getWufang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMaxshengming(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getBaojilv(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getBaojishanghai(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getZhenshang(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getWuchuan(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getKangbao(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getXixue(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getMinghzong(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShanbi(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
    @Override public float getShengminghuifu(LivingEntity e, Map.Entry<MobEffect, MobEffectInstance> en, float v) { return 0; }
}

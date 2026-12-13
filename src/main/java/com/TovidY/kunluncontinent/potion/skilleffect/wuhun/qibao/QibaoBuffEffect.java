package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import com.TovidY.kunluncontinent.potion.PotionAttribute;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

/**
 * 七宝琉璃塔系列增幅效果的公共基类。
 *
 * <h3>倍率怎么携带</h3>
 * <p>{@code MobEffectInstance} 不支持自定义 NBT，而增幅比例（40%~250%）是
 * 施放瞬间按玩家等级算好的 —— 把比例 ×100 编进<b>原版 amplifier 槽位</b>：
 * {@code amplifier = 40} 即 +40%，{@code 250} 即 +250%。技能侧写、效果侧读，
 * 同一个效果类就能同时服务所有等级。</p>
 */
public abstract class QibaoBuffEffect extends MobEffect implements PotionAttribute {

    protected QibaoBuffEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }

    /** 从效果实例里还原增幅比例（0.40 ~ 2.50）。异常值回落到下限 40%。 */
    protected static float ratio(Map.Entry<MobEffect, MobEffectInstance> entry) {
        int amp = entry.getValue().getAmplifier();
        if (amp < 1) {
            amp = 40;   // 没带比例（异常路径）→ 按最低档
        }
        return Math.min(2.50f, amp / 100.0f);
    }
}

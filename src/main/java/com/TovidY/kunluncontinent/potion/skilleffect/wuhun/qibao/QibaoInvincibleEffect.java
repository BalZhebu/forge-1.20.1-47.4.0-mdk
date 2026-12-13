package com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao;

import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.nine.SkillQibao9;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Map;

/**
 * 七宝琉璃塔·九宝无敌神光（第九魂技）：
 * <ul>
 *   <li><b>绝对无敌 5 秒</b> —— 挡伤在 {@code QibaoProtectionHandler}；</li>
 *   <li><b>防御清零</b> —— 在 {@code ModAttributeAPI#getFangyu} 顶部直接拦（含护甲）；</li>
 *   <li><b>攻击转化</b> —— 施放瞬间把最终防御快照 ×1.5 写进玩家 persistentData
 *       （{@link SkillQibao9#NBT_FANGYU_SNAPSHOT}），本效果通过
 *       {@code getWugong} 把它作为<b>固定值</b>加回物攻。</li>
 * </ul>
 */
public class QibaoInvincibleEffect extends QibaoBuffEffect {

    public QibaoInvincibleEffect() {
        super(0xFFE9F2);
    }

    @Override
    public float getWugong(LivingEntity entity, Map.Entry<MobEffect, MobEffectInstance> entry, float value) {
        float snapshot = SkillQibao9.readFangyuSnapshot(entity);
        return snapshot > 0 ? snapshot : 0;
    }

    // ---- 其余属性不增幅（防御清零走 getFangyu 的专门分支）----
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

package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita;

import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import net.minecraft.world.entity.player.Player;

/**
 * 七宝琉璃塔九个魂技的公共工具。
 *
 * <h3>增幅比例的唯一公式</h3>
 * <pre>ratio = MIN + (MAX − MIN) × (等级 / 99)</pre>
 * <p>等级线性插值，99 级恰好取到 MAX（79 级死锁不影响公式本身）。
 * 所有魂技的百分比都走这里，改数值只动各技能类里的 MIN/MAX。</p>
 *
 * <h3>比例怎么带给效果类</h3>
 * <p>编进 {@code MobEffectInstance} 的 amplifier：{@code amplifier = round(ratio × 100)}，
 * 效果类侧 {@code QibaoBuffEffect#ratio} 还原。</p>
 *
 * <h3>表现</h3>
 * <p>开关瞬间不再有任何粒子/着色器（用户明确要求移除）；增益开启期间的
 * 蓝色半透明环绕由 {@link QibaoAura} 持续负责。</p>
 */
public final class QibaoSkills {

    /** 九宝神光护体的持续时间：5 分钟（挡满 8 次自动消散）。 */
    public static final int SHIELD_TICKS = 6000;
    /** 九宝无敌神光的持续时间：4 秒（固定，不随等级变；2026-12-16 由 5 秒削弱）。 */
    public static final int INVINCIBLE_TICKS = 80;

    private QibaoSkills() {
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    /** 等级 → 0~1 的插值系数（99 级 = 1）。 */
    public static float levelRatio(Player player) {
        return clamp01(ModAttributeAPI.getDengji(player) / 99.0f);
    }

    /** 按等级在 [min, max] 间线性插值（99 级 = max）。 */
    public static float ratio(float min, float max, Player player) {
        return min + (max - min) * levelRatio(player);
    }

    /** 比例 → amplifier（效果类用 amplifier / 100 还原）。 */
    public static int amplifier(float ratio) {
        return Math.round(ratio * 100.0f);
    }
}

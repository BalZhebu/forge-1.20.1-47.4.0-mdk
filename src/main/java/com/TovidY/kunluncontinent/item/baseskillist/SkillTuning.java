package com.TovidY.kunluncontinent.item.baseskillist;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 技能调参（「技能编辑」面板）的<b>唯一数值出口</b>。
 *
 * <h3>玩家能改什么</h3>
 * <p>每条魂技两个倍率，都是「相对它自己默认值」的比例：</p>
 * <ul>
 *   <li><b>伤害倍率</b> {@code damageScale}：乘在
 *       {@code getSkillBaseDamage × getDamageMultiplier × 年限倍率} 之后；</li>
 *   <li><b>范围倍率</b> {@code rangeScale}：乘在各技能写死的半径上
 *       （技能里所有半径都必须用 {@link #range(double)} 包一层）。</li>
 * </ul>
 *
 * <p><b>只加 buff / 纯控制的技能（如武魂真身）不可编辑</b>：伤害倍率为 0 且没有可调范围，
 * 面板里整行置灰、点进去也改不了（见 {@code SkillEditScreen}）。</p>
 *
 * <h3>代价：精神力</h3>
 * <pre>
 *   s ≤ 1   : 0.75 + 0.25·s      （s = 1/3 → 0.833，最多便宜 16.7%）
 *   1 &lt; s ≤ 3: s⁴                （2 倍 → 16 倍，3 倍 → 81 倍）
 *   s &gt; 3   : 81 · 2^(s-3)       （每多 1 倍再翻一倍：4 倍 → 162，5 倍 → 324 …）
 * </pre>
 * <p>伤害与范围两个倍率的系数<b>相乘</b>。</p>
 *
 * <h3>范围怎么拿到「当前正在放的技能」</h3>
 * <p>{@link BaseSkillItem#handleRelease} / 吟唱结束处会 {@link #push(Player, BaseSkillItem)}
 * 一份上下文，技能内部直接写 {@code inflate(SkillTuning.range(20.0))} 即可 ——
 * 不用把 player 参数一路传下去。服务端单线程，用 ThreadLocal 足够安全；
 * NPC（FakePlayer）没有调参数据时恒返回 1.0，行为完全不变。</p>
 */
public final class SkillTuning {

    /** 倍率下限：默认值的 1/3。 */
    public static final float MIN_SCALE = 1.0f / 3.0f;
    /** 推荐上限（提示用）：超过这个值精神力开始翻倍暴涨。 */
    public static final float SOFT_MAX_SCALE = 3.0f;
    /** 输入框允许的最大倍率（再大就不给了）。 */
    public static final float MAX_SCALE = 10.0f;

    /** 调低时的精神力系数：{@code LOW_BASE + LOW_SLOPE·s}。 */
    private static final float LOW_BASE = 0.75f;
    private static final float LOW_SLOPE = 0.25f;

    /** 1 ~ 3 倍之间的惩罚幂次（四次方）。 */
    private static final double HIGH_POWER = 4.0D;

    /** 超过 3 倍之后：每多 1 倍，精神力再翻一倍。 */
    private static final double OVERFLOW_DOUBLING_BASE = 2.0D;

    private SkillTuning() {
    }

    // ==================== 取值 / 夹取 ====================

    public static float clamp(float scale) {
        if (!Float.isFinite(scale)) return 1.0f;
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
    }

    /**
     * 精神力的调参系数（单看一个倍率）。
     *
     * <pre>
     *   s ≤ 1    : 0.75 + 0.25·s
     *   1 &lt; s ≤ 3 : s⁴
     *   s &gt; 3    : 81 · 2^(s-3)      ← 无上限，每多 1 倍再翻一倍
     * </pre>
     */
    public static float manaFactor(float scale) {
        float s = clamp(scale);
        if (s <= 1.0f) {
            return LOW_BASE + LOW_SLOPE * s;
        }
        double hard = Math.pow(SOFT_MAX_SCALE, HIGH_POWER);          // 3⁴ = 81
        if (s <= SOFT_MAX_SCALE) {
            return (float) Math.pow(s, HIGH_POWER);
        }
        return (float) (hard * Math.pow(OVERFLOW_DOUBLING_BASE, s - SOFT_MAX_SCALE));
    }

    /** 技能物品的注册路径（调参表的 key）；拿不到返回空串。 */
    public static String idOf(BaseSkillItem skill) {
        if (skill == null) return "";
        var key = ForgeRegistries.ITEMS.getKey(skill);
        return key == null ? "" : key.getPath();
    }

    // ==================== 玩家数据 ====================

    public static float damageScale(Player player, BaseSkillItem skill) {
        String id = idOf(skill);
        if (id.isEmpty() || player == null) {
            return 1.0f;
        }
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.getSkillDamageScale(id))
                .orElse(1.0f);
    }

    public static float rangeScale(Player player, BaseSkillItem skill) {
        String id = idOf(skill);
        if (id.isEmpty() || player == null) {
            return 1.0f;
        }
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.getSkillRangeScale(id))
                .orElse(1.0f);
    }

    /** 这个技能当前的整体精神力系数（伤害 × 范围）。 */
    public static float costFactor(Player player, BaseSkillItem skill) {
        return manaFactor(damageScale(player, skill)) * manaFactor(rangeScale(player, skill));
    }

    // ==================== 释放上下文（给技能内的 range() 用） ====================

    private record Ctx(Player player, BaseSkillItem skill) {
    }

    private static final ThreadLocal<Ctx> CONTEXT = new ThreadLocal<>();

    /** 进入一次技能执行：之后技能里的 {@link #range(double)} 才会按玩家倍率缩放。 */
    public static void push(Player player, BaseSkillItem skill) {
        CONTEXT.set(new Ctx(player, skill));
    }

    public static void pop() {
        CONTEXT.remove();
    }

    /**
     * 把技能写死的半径按玩家当前范围倍率放大/缩小。
     *
     * <p>没有上下文（NPC 施法、面板预览、非技能调用）时<b>原样返回</b>，保证行为与改之前一致。</p>
     */
    public static double range(double base) {
        Ctx ctx = CONTEXT.get();
        if (ctx == null || ctx.player() == null || ctx.skill() == null) {
            return base;
        }
        return base * rangeScale(ctx.player(), ctx.skill());
    }

    /**
     * 距离平方版的 {@link #range(double)}：给 {@code distanceToSqr(...) <= R*R} 这种写法用。
     *
     * <p>倍率是平方的，所以直接把整块 {@code R*R} 传进来：{@code SkillTuning.rangeSqr(R * R)}。</p>
     */
    public static double rangeSqr(double baseSquared) {
        Ctx ctx = CONTEXT.get();
        if (ctx == null || ctx.player() == null || ctx.skill() == null) {
            return baseSquared;
        }
        double s = rangeScale(ctx.player(), ctx.skill());
        return baseSquared * s * s;
    }
}

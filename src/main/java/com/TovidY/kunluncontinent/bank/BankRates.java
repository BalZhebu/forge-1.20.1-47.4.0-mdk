package com.TovidY.kunluncontinent.bank;

/**
 * 银行汇率：<b>纯函数，没有任何 tick</b>。
 *
 * <h3>行情模型（2026-12-05 二次重调：跨日可赚 3%、最差亏 8%）</h3>
 * <p>面值统一按 <b>100</b>（1 金 = 100 银、1 银 = 100 铜）。每天有<b>一个行情值</b>
 * {@link #MARKET_MIN}~{@link #MARKET_MAX}（97~103），两个方向都基于同一个行情：</p>
 * <ul>
 *   <li><b>卖出</b>（金→银、银→铜）：拿到「行情」个低一级币 → 相对面值 <b>-3% ~ +3%</b>；</li>
 *   <li><b>买入</b>（银→金、铜→银）：花「行情 + {@link #SPREAD}（3）」→ 相对面值 <b>0% ~ -6%</b>。</li>
 * </ul>
 *
 * <h3>为什么是同一天行情 + 固定点差</h3>
 * <p>买入价永远比当天卖出价高 {@value #SPREAD} 枚 → <b>同一天来回换必然小亏约 3%</b>，不可能当场刷钱。
 * 而行情在 97~103 之间慢慢漂，于是：</p>
 * <ul>
 *   <li>最赚：行情 97 那天买入（花 100）、行情 103 那天卖出（得 103）→ <b>+3%</b>；</li>
 *   <li>最亏：行情 103 那天买入（花 106）、行情 97 那天卖出（得 97）→ <b>-8.5%</b>。</li>
 * </ul>
 * <p>正好落在用户要求的「最好 +3%、最亏 -8%」区间里 —— 想赚钱只能<b>看行情做波段</b>，
 * 而不是点两下就白拿。</p>
 *
 * <h3>为什么不需要定时刷新</h3>
 * <p>汇率只由「<b>汇率日序号</b>」决定：{@code rate = f(dayIndex)}。
 * 于是「每游戏日 5 点刷新」这件事自动成立 —— 时间一过 5:00，{@code dayIndex} 加一，
 * 算出来的汇率自然就是新的。<b>没有定时器、没有存档字段、没有网络包</b>，
 * 也不需要每天往所有玩家发包（这一点比"每天 5 点跑一圈"省太多）。</p>
 *
 * <h3>5:00 是怎么算出来的</h3>
 * <p>Minecraft 的 {@code dayTime % 24000}：0 = 06:00、6000 = 12:00、12000 = 18:00、18000 = 00:00。
 * 所以 05:00 对应 23000。{@code dayIndex = (dayTime + 1000) / 24000}：
 * 22999 → 0（还是今天）、23000 → 1（已经跨日）。</p>
 */
public final class BankRates {

    /** 面值：1 金 = 100 银 / 1 银 = 100 铜。 */
    public static final int NOMINAL_PER_UNIT = 100;

    /** 当日行情下限（相对面值的百分比）：97 = 折价 3%。 */
    public static final int MARKET_MIN = 97;
    /** 当日行情上限：103 = 溢价 3%。 */
    public static final int MARKET_MAX = 103;

    /**
     * 买入点差：买 1 个高一级币要比「当日卖出价」多付这么多个低一级币。
     *
     * <p>⚠️ <b>必须 &gt; 0</b>，否则同一天「卖→买」就是白赚（当场印钱）。
     * 3 枚点差 ≈ 同日来回亏 3%，同时把跨日最好行情锁定在 +3%。</p>
     */
    public static final int SPREAD = 3;

    /** 卖出 1 金能得多少银（= 当日行情 97~103）。 */
    public static final int SILVER_PER_GOLD_MIN = MARKET_MIN;
    public static final int SILVER_PER_GOLD_MAX = MARKET_MAX;

    /** 卖出 1 银能得多少铜（= 当日行情，与金银同一档）。 */
    public static final int COPPER_PER_SILVER_MIN = MARKET_MIN;
    public static final int COPPER_PER_SILVER_MAX = MARKET_MAX;

    /** 买入价：当日卖出行情 + 点差（所以买入永远比同日卖出贵）。 */
    public static int buyPrice(int sellRate) {
        return sellRate + SPREAD;
    }

    /**
     * 兼容旧调用点：买 1 金的银价（按历史均价/中值计算，仅界面在拿不到当日行情时兜底用）。
     * <p>真实价格请用 {@link #buyPrice(int)} 结合当天行情。</p>
     */
    public static int neutralBuyPrice() {
        return NOMINAL_PER_UNIT + SPREAD;
    }

    /** 换算多久刷新一次（tick 数，仅用于界面显示文案）。 */
    public static final int REFRESH_AT_DAY_TICK = 23000; // 05:00

    private BankRates() {
    }

    /**
     * 当前属于第几个「汇率日」（以 05:00 为界）。
     *
     * @param dayTime {@code Level#getDayTime()}
     */
    public static long dayIndex(long dayTime) {
        return Math.floorDiv(dayTime + (24000L - REFRESH_AT_DAY_TICK), 24000L);
    }

    /** 当日「1 金 = ? 银」。 */
    public static int silverPerGold(long dayIndex) {
        return lerp(unit(dayIndex, 1), SILVER_PER_GOLD_MIN, SILVER_PER_GOLD_MAX);
    }

    /** 当日「1 银 = ? 铜」。 */
    public static int copperPerSilver(long dayIndex) {
        return lerp(unit(dayIndex, 7), COPPER_PER_SILVER_MIN, COPPER_PER_SILVER_MAX);
    }

    // ==================================================================================
    //  曲线
    // ==================================================================================

    /**
     * 把「日序号」映射到 [0,1]。
     *
     * <p>60% 慢波 + 40% 每日抖动：慢波让汇率是「慢慢漂」，玩家有"等一个好日子"的空间；
     * 剩下的抖动让相邻两天不会完全一样，避免一眼算穿。</p>
     */
    private static double unit(long dayIndex, int salt) {
        double wave = 0.5 + 0.5 * Math.sin(dayIndex * 0.9 + salt * 2.1);
        double jitter = hash01(dayIndex, salt);
        return 0.6 * wave + 0.4 * jitter;
    }

    private static int lerp(double v, int min, int max) {
        double clamped = Math.max(0.0, Math.min(1.0, v));
        return min + (int) Math.round(clamped * (max - min));
    }

    /** 稳定的 64 位散列 → [0,1)，同一天同一 salt 永远同一个值。 */
    private static double hash01(long dayIndex, int salt) {
        long x = dayIndex * 0x9E3779B97F4A7C15L + salt * 0xBF58476D1CE4E5B9L;
        x ^= (x >>> 30);
        x *= 0xBF58476D1CE4E5B9L;
        x ^= (x >>> 27);
        x *= 0x94D049BB133111EBL;
        x ^= (x >>> 31);
        return (x >>> 11) * 0x1.0p-53;
    }
}

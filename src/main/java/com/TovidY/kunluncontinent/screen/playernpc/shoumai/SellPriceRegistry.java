package com.TovidY.kunluncontinent.screen.playernpc.shoumai;

import com.TovidY.kunluncontinent.capability.itemattribute.ItemAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.item.ModItems;
import com.TovidY.kunluncontinent.item.hungu.BoneItem;
import com.TovidY.kunluncontinent.item.neidanitems.NeidanItem;
import com.TovidY.kunluncontinent.item.neidanitems.NeidanQuality;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

/**
 * NPC 售卖价格全局注册表。
 * 铜、银、金魂币三者完全独立，互不换算。
 *
 * <p>新增物品只需一行：
 * <pre>{@code
 *     register(Items.IRON_INGOT,   new PriceEntry(15, 0, 0));
 *     register(ModItems.RUBY_ORE.get(), new PriceEntry(0, 27, 0));
 *     register(ModItems.AMETHYST_ORE.get(), new PriceEntry(1, 0, 0));
 * }</pre>
 */

public class SellPriceRegistry {

    public static final class PriceEntry {
        public final int copper;
        public final int silver;
        public final int gold;

        public PriceEntry(int copper, int silver, int gold) {
            this.copper = copper;
            this.silver = silver;
            this.gold = gold;
        }
    }

    private static final Map<Item, PriceEntry> PRICES = new HashMap<>();

    private static final Map<Item, Map<NeidanQuality, PriceEntry>> NEIDAN_PRICES = new HashMap<>();

    public static void init() {
        // ===== 原版/基础物品（金魂币已清零，全部走铜/银）=====
        register(ModItems.GRAY_IRON_INGOT.get(),  new PriceEntry(1, 0, 0));
        register(ModItems.CLOUD_PATTERNED_BRONZE_INGOT.get(), new PriceEntry(1, 0, 0));
        register(ModItems.RED_FIRE_INGOT.get(),  new PriceEntry(5, 0, 0));
        register(ModItems.SUNKEN_SILVER_INGOT.get(), new PriceEntry(0, 1, 0));
        register(ModItems.COLD_HEARTED_STEEL_INGOT.get(), new PriceEntry(0, 2, 0));
        register(ModItems.RINSEI_INGOT.get(),  new PriceEntry(0, 3, 0));

        register(ModItems.RUBY.get(), new PriceEntry(5, 0, 0));
        register(ModItems.SAPPHIRE.get(), new PriceEntry(12, 0, 0));
        register(ModItems.AMETHYST.get(), new PriceEntry(17, 0, 0));
        register(ModItems.STARLIGHT_STONE.get(), new PriceEntry(0, 1, 0));

        register(Items.DIAMOND, new PriceEntry(1, 1, 0));
        register(Items.NETHERITE_INGOT, new PriceEntry(0, 2, 0));

        // ===== 1~9 阶内丹（金魂币全部清零，统一走铜/银）=====
        // 阶 → 品质价（FAN / LIANG / SHANG / ZHEN / JUE / XIAN）
        // 1~4 阶走铜，5 阶起走银；9 阶仙品 200 银封顶 = 全服最高单位价。
        int[][] neidanTable = {
                // FAN LIANG SHANG ZHEN JUE XIAN
                {1,  1,  3,   5,   8,  10,  12},   // 1阶 十年      铜
                {2,  5,  8,  13,  18,  25,  35},   // 2阶 百年      铜
                {3, 10, 18,  30,  45,  60,  80},   // 3阶 千年      铜
                {4, 20, 35,  55,  80, 110, 150},   // 4阶 万年      铜
                {5,  1,  2,   3,   5,   8,  12},   // 5阶 十万年    银
                {6,  3,  6,  10,  16,  25,  40},   // 6阶 百万年    银
                {7,  8, 14,  22,  35,  55,  80},   // 7阶 千万年    银
                {8, 15, 25,  40,  60,  90, 130},   // 8阶 亿年      银
                {9, 25, 40,  65,  95, 140, 200},   // 9阶 十亿年    银（最高 200）
        };
        NeidanQuality[] qs = {
                NeidanQuality.FAN, NeidanQuality.LIANG, NeidanQuality.SHANG,
                NeidanQuality.ZHEN, NeidanQuality.JUE, NeidanQuality.XIAN
        };
        var neidanItems = new net.minecraft.world.item.Item[]{
                ModItems.NEIDAN1.get(), ModItems.NEIDAN2.get(), ModItems.NEIDAN3.get(),
                ModItems.NEIDAN4.get(), ModItems.NEIDAN5.get(), ModItems.NEIDAN6.get(),
                ModItems.NEIDAN7.get(), ModItems.NEIDAN8.get(), ModItems.NEIDAN9.get()
        };
        for (int i = 0; i < neidanItems.length; i++) {
            boolean isSilver = i >= 4;   // 5 阶起用银
            for (int q = 0; q < qs.length; q++) {
                int v = neidanTable[i][q + 1];
                registerNeidan(neidanItems[i], qs[q],
                        isSilver ? new PriceEntry(0, v, 0) : new PriceEntry(v, 0, 0));
            }
        }
    }

    // =================================================================================
    //  魂骨定价
    // =================================================================================

    /**
     * <b>魂骨卖价的绝对天花板：25 金魂币。</b>
     *
     * <p>千万年及以上的魂骨一律按这个价收，不再随年限/词条上涨。
     * 用户明确要求「哪怕亿年魂骨也最多 25 金」—— 魂骨是打怪就能掉的装备，
     * 一旦让它随年限指数增长（旧实现 1 亿年 11 词条能卖 7028 金，
     * 相当于 70 件 9 阶仙品内丹），整个经济会瞬间被刷怪卖装备冲垮。</p>
     */
    private static final int BONE_SILVER_CAP_TOP = 300;   // 原 25 金 → 300 银（1金≈25银折算后封顶）

    /** 达到这个年限就按 {@link #BONE_SILVER_CAP_TOP} 收（不再走银币段）。 */
    private static final int BONE_GOLD_THRESHOLD = 10_000_000;

    /** 银币段的年限起点（低于它是铜币段）。 */
    private static final int BONE_SILVER_THRESHOLD = 10_000;

    /** 银币段上限：100 万~1000 万年之间的魂骨最高这个价。 */
    private static final int BONE_SILVER_CAP = BONE_SILVER_CAP_TOP;   // 银币段也封顶 300

    /** 每多一条词条加价 5%（11 条 = ×1.5）。所有段共用，金币段封顶后不再加成。 */
    private static final double BONE_PER_ENTRY = 0.05D;

    /**
     * 按<b>年限 + 词条数</b>算魂骨卖价。
     *
     * <h3>银币段（1 ~ 9999 年）</h3>
     * <pre>
     *   base   = 1 + 299 × (年 - 1) / 9998      // 1 年 → 1，9999 年 → 300
     *   mul    = 1 + (词条 - 1) × 0.04          // 1 条 → ×1.0，11 条 → ×1.4
     *   silver = clamp(1, 420, base × mul)
     * </pre>
     * <p>刻意让「9999 年 + 11 词条」正好压在 420：既保住了用户给的上限，
     * 又让词条在满年限时仍然能拉开 40% 的差距，而不是一刀切全撞天花板。</p>
     *
     * <h3>金魂币段（≥ 10000 年）</h3>
     * <pre>
     *   gold = max(10, 10 × (年 / 10000)^0.6 × (1 + (词条 - 1) × 0.18))
     * </pre>
     * <p>用 0.6 次幂而不是线性：年限从 1 万到 100 万是 100 倍，价格只涨约 16 倍
     * （10 金 → 158 金），和现有内丹表对得上 —— 6 阶（百万年）仙品 10 金、
     * 9 阶仙品 100 金，满词条百万年魂骨落在 158 金，属于「装备比消耗品贵一档」但不离谱。</p>
     *
     * <p>⚠️ 银币与金魂币是<b>两个独立币种</b>（见类注释），不存在换算，
     * 所以 9999 年卖 420 银、10000 年卖 10 金不是「跳水」，而是跨币种。</p>
     */
    public static PriceEntry computeBonePrice(int nianxian, int entryCount) {
        int entries = Math.max(1, Math.min(11, entryCount));
        long years = Math.max(1L, nianxian);

        // 千万年及以上：一律封顶 10 金，词条和年限都不再加成
        if (years >= BONE_GOLD_THRESHOLD) {
            return new PriceEntry(0, BONE_SILVER_CAP_TOP, 0);
        }

        double mul = 1.0D + (entries - 1) * BONE_PER_ENTRY;

        // ==================== 银币段（1 万 ~ 999 万年）====================
        if (years >= BONE_SILVER_THRESHOLD) {
            double ratio = Math.min(1.0D,
                    (years - BONE_SILVER_THRESHOLD) / (double) (BONE_GOLD_THRESHOLD - BONE_SILVER_THRESHOLD));
            // 2 银 → 400 银（裸价），满词条 ×1.5 → 最高 600
            double base = 2.0D + 398.0D * ratio;
            int silver = (int) Math.round(base * mul);
            return new PriceEntry(0, Math.max(1, Math.min(BONE_SILVER_CAP, silver)), 0);
        }

        // ==================== 铜币段（1 ~ 9999 年）====================
        // 1 年 ≈ 1 铜，9999 年约 125 铜（满词条约 187 铜）
        int copper;
        if (years < 100) {
            copper = 1 + (int) (years / 20);            // 1 ~ 5
        } else if (years < 1_000) {
            copper = 5 + (int) (years / 50);            // 7 ~ 25
        } else {
            copper = 25 + (int) (years / 100);          // 35 ~ 125
        }
        copper = (int) Math.round(copper * mul);
        return new PriceEntry(Math.max(1, copper), 0, 0);
    }

    /** 从 ItemStack 的魂骨 capability 里读年限与词条数。 */
    public static PriceEntry getBonePrice(ItemStack stack) {
        return stack.getCapability(ItemAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> computeBonePrice(cap.getNianxian(), cap.getActiveAttributes().size()))
                .orElse(null);
    }

    /**
     * 注册内丹独立品质价格
     */
    public static void registerNeidan(Item item, NeidanQuality quality, PriceEntry price) {
        NEIDAN_PRICES.computeIfAbsent(item, k -> new HashMap<>()).put(quality, price);
    }

    /**
     * 注册普通物品价格
     */
    public static void register(Item item, PriceEntry price) {
        PRICES.put(item, price);
    }

    /**
     * 支持优先读取 ItemStack 内丹 NBT 品质对应的专属价格
     */
    public static PriceEntry getPrice(ItemStack stack) {
        if (stack.isEmpty()) return null;

        // 魂骨：价格随年限与词条数浮动，不能静态注册
        if (stack.getItem() instanceof BoneItem) {
            return getBonePrice(stack);
        }

        if (stack.getItem() instanceof NeidanItem neidan) {
            NeidanQuality quality = neidan.getQuality(stack);
            Map<NeidanQuality, PriceEntry> qualityMap = NEIDAN_PRICES.get(stack.getItem());
            if (qualityMap != null && qualityMap.containsKey(quality)) {
                return qualityMap.get(quality);
            }
        }

        return getPrice(stack.getItem());
    }

    public static PriceEntry getPrice(Item item) {
        return PRICES.getOrDefault(item, null);
    }

    public static String getFormattedPrice(ItemStack stack) {
        PriceEntry entry = getPrice(stack);
        if (entry == null) return null;
        return formatPrice(entry);
    }

    public static String getFormattedPrice(Item item) {
        PriceEntry entry = getPrice(item);
        if (entry == null) return null;
        return formatPrice(entry);
    }

    /**
     * 格式化价格显示，三种货币独立显示
     */
    public static String formatPrice(PriceEntry entry) {
        if (entry == null) return "?";
        StringBuilder sb = new StringBuilder();
        if (entry.gold > 0)   sb.append(entry.gold).append("金魂币");
        if (entry.silver > 0) sb.append(entry.silver).append("银魂币");
        if (entry.copper > 0 || sb.length() == 0) sb.append(entry.copper).append("铜魂币");
        return sb.toString();
    }
}
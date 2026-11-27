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
 *     register(Items.IRON_INGOT,   new PriceEntry(30, 0, 0));
 *     register(ModItems.RUBY_ORE.get(), new PriceEntry(0, 5, 2));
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
        // ===== 原版/基础物品 =====
        register(ModItems.GRAY_IRON_INGOT.get(),  new PriceEntry(1, 0, 0));
        register(ModItems.CLOUD_PATTERNED_BRONZE_INGOT.get(), new PriceEntry(2, 0, 0));
        register(ModItems.RED_FIRE_INGOT.get(),  new PriceEntry(10, 0, 0));
        register(ModItems.SUNKEN_SILVER_INGOT.get(), new PriceEntry(0, 2, 0));
        register(ModItems.COLD_HEARTED_STEEL_INGOT.get(), new PriceEntry(0, 4, 0));
        register(ModItems.RINSEI_INGOT.get(),  new PriceEntry(0, 7, 0));

        register(ModItems.RUBY.get(), new PriceEntry(10, 0, 0));
        register(ModItems.SAPPHIRE.get(), new PriceEntry(25, 0, 0));
        register(ModItems.AMETHYST.get(), new PriceEntry(35,0, 0));
        register(ModItems.STARLIGHT_STONE.get(), new PriceEntry(0, 1, 0));

        register(Items.DIAMOND ,new PriceEntry(3, 1, 0));
        register(Items.NETHERITE_INGOT, new PriceEntry(0, 5, 0));

        // ===== 1阶到9阶 内丹品质独立价格配置 (共 54 种组合) =====

        // --- 1阶内丹 (NEIDAN1)十年 ---
        registerNeidan(ModItems.NEIDAN1.get(), NeidanQuality.FAN,   new PriceEntry(1, 0, 0));
        registerNeidan(ModItems.NEIDAN1.get(), NeidanQuality.LIANG, new PriceEntry(3, 0, 0));
        registerNeidan(ModItems.NEIDAN1.get(), NeidanQuality.SHANG, new PriceEntry(5, 0, 0));
        registerNeidan(ModItems.NEIDAN1.get(), NeidanQuality.ZHEN,  new PriceEntry(8, 0, 0));
        registerNeidan(ModItems.NEIDAN1.get(), NeidanQuality.JUE,   new PriceEntry(10, 0, 0));

        // --- 2阶内丹 (NEIDAN2)百年 ---
        registerNeidan(ModItems.NEIDAN2.get(), NeidanQuality.FAN,   new PriceEntry(5, 0, 0));
        registerNeidan(ModItems.NEIDAN2.get(), NeidanQuality.LIANG, new PriceEntry(8, 0, 0));
        registerNeidan(ModItems.NEIDAN2.get(), NeidanQuality.SHANG, new PriceEntry(13, 0, 0));
        registerNeidan(ModItems.NEIDAN2.get(), NeidanQuality.ZHEN,  new PriceEntry(15, 0, 0));
        registerNeidan(ModItems.NEIDAN2.get(), NeidanQuality.JUE,   new PriceEntry(0, 1, 0));

        // --- 3阶内丹 (NEIDAN3)千年 ---
        registerNeidan(ModItems.NEIDAN3.get(), NeidanQuality.FAN,   new PriceEntry(8, 0, 0));
        registerNeidan(ModItems.NEIDAN3.get(), NeidanQuality.LIANG, new PriceEntry(13, 0, 0));
        registerNeidan(ModItems.NEIDAN3.get(), NeidanQuality.SHANG, new PriceEntry(20, 0, 0));
        registerNeidan(ModItems.NEIDAN3.get(), NeidanQuality.ZHEN,  new PriceEntry(32, 1, 0));
        registerNeidan(ModItems.NEIDAN3.get(), NeidanQuality.JUE,   new PriceEntry(0, 2, 0));
        registerNeidan(ModItems.NEIDAN3.get(), NeidanQuality.XIAN,  new PriceEntry(0, 3, 0));

        // --- 4阶内丹 (NEIDAN4)万年 ---
        registerNeidan(ModItems.NEIDAN4.get(), NeidanQuality.FAN,   new PriceEntry(15, 0, 0));
        registerNeidan(ModItems.NEIDAN4.get(), NeidanQuality.LIANG, new PriceEntry(32, 0, 0));
        registerNeidan(ModItems.NEIDAN4.get(), NeidanQuality.SHANG, new PriceEntry(64, 3, 0));
        registerNeidan(ModItems.NEIDAN4.get(), NeidanQuality.ZHEN,  new PriceEntry(10, 5, 0));
        registerNeidan(ModItems.NEIDAN4.get(), NeidanQuality.JUE,   new PriceEntry(20, 8, 0));
        registerNeidan(ModItems.NEIDAN4.get(), NeidanQuality.XIAN,  new PriceEntry(0, 10, 0));

        // --- 5阶内丹 (NEIDAN5)十万年 ---
        registerNeidan(ModItems.NEIDAN5.get(), NeidanQuality.FAN,   new PriceEntry(0, 1, 0));
        registerNeidan(ModItems.NEIDAN5.get(), NeidanQuality.LIANG, new PriceEntry(0, 3, 0));
        registerNeidan(ModItems.NEIDAN5.get(), NeidanQuality.SHANG, new PriceEntry(0, 5, 0));
        registerNeidan(ModItems.NEIDAN5.get(), NeidanQuality.ZHEN,  new PriceEntry(0, 10, 0));
        registerNeidan(ModItems.NEIDAN5.get(), NeidanQuality.JUE,   new PriceEntry(0, 30, 0));  // 1金5银
        registerNeidan(ModItems.NEIDAN5.get(), NeidanQuality.XIAN,  new PriceEntry(0, 10, 1));  // 5金

        // --- 6阶内丹 (NEIDAN6)百万年 ---
        registerNeidan(ModItems.NEIDAN6.get(), NeidanQuality.FAN,   new PriceEntry(0, 10, 0));
        registerNeidan(ModItems.NEIDAN6.get(), NeidanQuality.LIANG, new PriceEntry(0, 20, 1));
        registerNeidan(ModItems.NEIDAN6.get(), NeidanQuality.SHANG, new PriceEntry(0, 30, 2));
        registerNeidan(ModItems.NEIDAN6.get(), NeidanQuality.ZHEN,  new PriceEntry(0, 40, 3));
        registerNeidan(ModItems.NEIDAN6.get(), NeidanQuality.JUE,   new PriceEntry(0, 30, 5));
        registerNeidan(ModItems.NEIDAN6.get(), NeidanQuality.XIAN,  new PriceEntry(0, 20, 10));

        // --- 7阶内丹 (NEIDAN7) ---
        registerNeidan(ModItems.NEIDAN7.get(), NeidanQuality.FAN,   new PriceEntry(0, 20, 1));
        registerNeidan(ModItems.NEIDAN7.get(), NeidanQuality.LIANG, new PriceEntry(0, 40, 3));
        registerNeidan(ModItems.NEIDAN7.get(), NeidanQuality.SHANG, new PriceEntry(0, 64, 5));
        registerNeidan(ModItems.NEIDAN7.get(), NeidanQuality.ZHEN,  new PriceEntry(0, 0, 15));
        registerNeidan(ModItems.NEIDAN7.get(), NeidanQuality.JUE,   new PriceEntry(0, 0, 20));
        registerNeidan(ModItems.NEIDAN7.get(), NeidanQuality.XIAN,  new PriceEntry(0, 0, 35));

        // --- 8阶内丹 (NEIDAN8) ---
        registerNeidan(ModItems.NEIDAN8.get(), NeidanQuality.FAN,   new PriceEntry(1, 0, 0));
        registerNeidan(ModItems.NEIDAN8.get(), NeidanQuality.LIANG, new PriceEntry(2, 0, 0));
        registerNeidan(ModItems.NEIDAN8.get(), NeidanQuality.SHANG, new PriceEntry(4, 0, 0));
        registerNeidan(ModItems.NEIDAN8.get(), NeidanQuality.ZHEN,  new PriceEntry(10, 0, 0));
        registerNeidan(ModItems.NEIDAN8.get(), NeidanQuality.JUE,   new PriceEntry(20, 0, 0));
        registerNeidan(ModItems.NEIDAN8.get(), NeidanQuality.XIAN,  new PriceEntry(40, 0, 0));

        // --- 9阶内丹 (NEIDAN9) ---
        registerNeidan(ModItems.NEIDAN9.get(), NeidanQuality.FAN,   new PriceEntry(3, 0, 0));
        registerNeidan(ModItems.NEIDAN9.get(), NeidanQuality.LIANG, new PriceEntry(8, 0, 0));
        registerNeidan(ModItems.NEIDAN9.get(), NeidanQuality.SHANG, new PriceEntry(18, 0, 0));
        registerNeidan(ModItems.NEIDAN9.get(), NeidanQuality.ZHEN,  new PriceEntry(40, 0, 0));
        registerNeidan(ModItems.NEIDAN9.get(), NeidanQuality.JUE,   new PriceEntry(70, 0, 0));
        registerNeidan(ModItems.NEIDAN9.get(), NeidanQuality.XIAN,  new PriceEntry(100, 0, 0)); // 100金
    }

    // =================================================================================
    //  魂骨定价
    // =================================================================================

    /**
     * 魂骨银币段的封顶值（用户设定的硬上限）。
     */
    private static final int BONE_SILVER_CAP = 420;

    /** 银币段的分界年限：低于它是银币，达到或超过就是金魂币。 */
    private static final int BONE_GOLD_THRESHOLD = 10000;

    /** 银币段「裸价」的上限（不含词条加成）。乘满词条后正好等于 {@link #BONE_SILVER_CAP}。 */
    private static final double BONE_SILVER_BASE_MAX = 300.0D;

    /** 每多一条词条，银币段加价 4%（11 条 = ×1.4）。 */
    private static final double BONE_SILVER_PER_ENTRY = 0.04D;

    /** 每多一条词条，金魂币段加价 18%（11 条 = ×2.8）—— 金档里词条的权重更高。 */
    private static final double BONE_GOLD_PER_ENTRY = 0.18D;

    /** 金魂币段的年限弹性指数：0.6 表示「年翻 10 倍、价约翻 4 倍」，不会随年限爆炸。 */
    private static final double BONE_GOLD_EXPONENT = 0.6D;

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

        if (years < BONE_GOLD_THRESHOLD) {
            double ratio = Math.min(1.0D, (years - 1) / (double) (BONE_GOLD_THRESHOLD - 2));
            double base = 1.0D + (BONE_SILVER_BASE_MAX - 1.0D) * ratio;
            double mul = 1.0D + (entries - 1) * BONE_SILVER_PER_ENTRY;
            int silver = (int) Math.round(base * mul);
            silver = Math.max(1, Math.min(BONE_SILVER_CAP, silver));
            return new PriceEntry(0, silver, 0);
        }

        double gold = 10.0D
                * Math.pow(years / (double) BONE_GOLD_THRESHOLD, BONE_GOLD_EXPONENT)
                * (1.0D + (entries - 1) * BONE_GOLD_PER_ENTRY);
        return new PriceEntry(0, 0, (int) Math.max(10L, Math.round(gold)));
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
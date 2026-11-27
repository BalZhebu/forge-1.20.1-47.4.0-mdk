package com.TovidY.kunluncontinent.screen.playernpc.buy;

import com.TovidY.kunluncontinent.bank.BankAccount;
import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity;
import com.TovidY.kunluncontinent.item.ModItems;
import com.TovidY.kunluncontinent.screen.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 自建的 NPC 交易栏（<b>购买</b>方向）。
 *
 * <h3>为什么要自己写，不扩展原版 {@code MerchantMenu}</h3>
 * <p>原版交易只有两个支付槽，而且一次交易的物品数量被 offer 的
 * {@code result.count} 卡死 —— 想买 64 个就要点 64 次。这里的做法是：
 * <b>商品全部铺成只读格子</b>，玩家选中一种，再选「×1 / ×8 / ×16 / ×64」，
 * 最后确认一次性结算。一个格子就能代表最多 64 个物品的交易量。</p>
 *
 * <h3>🚨 双端槽位必须一致</h3>
 * <p>{@code AbstractContainerMenu} 要求客户端与服务端的槽位<b>数量完全一致</b>，
 * 否则物品同步会整体错位（表现就是「商品全空、背包错行」）。所以商品列表
 * <b>不能只在服务端算</b>：服务端把展示数据写进 {@code openScreen} 的附加 buffer，
 * 客户端构造时读同一份，两边按同样的数量建槽。</p>
 *
 * <h3>为什么拆出 {@link BuyEntry}</h3>
 * <p>客户端不需要完整的 {@code MerchantOffer}（那玩意带 uses/maxUses/XP），
 * 只要能画的东西：商品图标 + 货币图标 + 单价。真正的结算只发生在服务端，
 * 那里还握着原版 offer 对象。</p>
 */
public class BuyMenu extends AbstractContainerMenu {

    // ==================== 布局（与 BuyScreen 共用） ====================

    public static final int PANEL_W = 268;
    public static final int PANEL_H = 228;

    /** 左侧列表：两列长条。 */
    public static final int LIST_COLS = 2;
    /** 一屏能放几行（滚动窗口高度）。 */
    public static final int LIST_VISIBLE_ROWS = 5;
    /** 单条长条尺寸（左侧 18×18 物品 + 右侧价格文字）。 */
    public static final int STRIP_W = 58;
    public static final int STRIP_H = 18;
    public static final int ROW_H = 20;
    public static final int COL_GAP = 4;
    public static final int LIST_X = 10;
    public static final int LIST_Y = 26;
    /** 左侧列表外框。 */
    public static final int LIST_BOX_X = 8;
    public static final int LIST_BOX_Y = 24;
    public static final int LIST_BOX_W = 132;
    public static final int LIST_BOX_H = 104;
    /** 右侧信息外框。 */
    public static final int INFO_BOX_X = 144;
    public static final int INFO_BOX_Y = 24;
    public static final int INFO_BOX_W = 116;
    public static final int INFO_BOX_H = 104;

    /** 一屏固定这么多个槽（滚动靠换内容实现，不移动槽位）。 */
    public static final int SLOT_COUNT = LIST_COLS * LIST_VISIBLE_ROWS;

    /** 一共最多能装多少条商品（靠滚动看剩下的）。 */
    public static final int MAX_ENTRIES = 40;

    public static final int INV_X = 10;
    public static final int INV_Y = 144;

    /** 数量上限（一个格子最多代表这么多件）。 */
    public static final int MAX_QUANTITY = 64;

    /** 按钮 id：数量 + / 数量 - / 确认。 */
    public static final int BTN_QTY_UP = 0;
    public static final int BTN_QTY_DOWN = 1;
    /** 切换「交易自动取币」开关。 */
    public static final int BTN_TOGGLE_BANK = 4;
    /** 选中第 N 条：{@code BTN_SELECT_BASE + 槽索引}。点长条任意位置都走这里。 */
    public static final int BTN_SELECT_BASE = 20;
    public static final int BTN_CONFIRM = 10;

    /** 连点判定窗口（tick）：两次点击间隔小于它就算「连续快按」，步进会翻倍。 */
    private static final int COMBO_WINDOW_TICKS = 6;

    // ==================== 展示数据 ====================

    /** 一格商品的全部展示信息（双端都持有）。 */
    public record BuyEntry(ItemStack result, ItemStack cost) {
        public static void write(FriendlyByteBuf buf, List<BuyEntry> entries) {
            buf.writeVarInt(entries.size());
            for (BuyEntry e : entries) {
                buf.writeItem(e.result());
                buf.writeItem(e.cost());
            }
        }

        static List<BuyEntry> read(FriendlyByteBuf buf) {
            int n = buf.readVarInt();
            List<BuyEntry> list = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                list.add(new BuyEntry(buf.readItem(), buf.readItem()));
            }
            return list;
        }
    }

    /**
     * 一条商品：原始 offer + 展示数据。<b>两者必须同序</b>，否则点第 N 条会买到别的。
     */
    private record Pair(MerchantOffer offer, BuyEntry entry) {
    }

    /**
     * 把 NPC 的报价整理成「已排序 + 已截断」的列表。
     *
     * <h3>排序规则（这条列表就是界面的展示顺序）</h3>
     * <ol>
     *   <li><b>先按币种</b>：铜 → 银 → 金 → 其它；</li>
     *   <li><b>同币种内按单价升序</b>：便宜的在上面。</li>
     * </ol>
     * <p>玩家一进来先看到「用铜币就能买」的东西，越往下越贵 —— 这比原来的随机顺序好扫。</p>
     */
    private static List<Pair> collectPairs(@Nullable PlayerNpcEntity npc, boolean descending) {
        List<Pair> pairs = new ArrayList<>();
        if (npc == null || npc.getOffers() == null) {
            return pairs;
        }

        for (MerchantOffer offer : npc.getOffers()) {
            if (offer == null || offer.getResult().isEmpty()) {
                continue;
            }

            // ⚠️ 原版 offer 在「总价 > 64」时会把价格拆成 costA + costB 两堆。
            //    这里合并成一个「总单价」的展示栈：本项目的货币只会用同一种物品
            //    （见 NpcTradeCatalog，costB 也是同种货币），所以直接相加是安全的。
            ItemStack costA = offer.getCostA();
            ItemStack costB = offer.getCostB();
            int unit = costA.getCount();
            if (!costB.isEmpty() && ItemStack.isSameItemSameTags(costB, costA)) {
                unit += costB.getCount();
            }
            ItemStack costView = costA.isEmpty()
                    ? ItemStack.EMPTY
                    : new ItemStack(costA.getItem(), unit);

            pairs.add(new Pair(offer, new BuyEntry(offer.getResult().copy(), costView)));
        }

        // 币种优先级 → 单价升序。List.sort 是稳定排序，同币同价的保持原顺序。
        Comparator<Pair> order = Comparator
                .comparingInt((Pair p) -> coinRank(p.entry().cost().getItem()))
                .thenComparingInt(p -> p.entry().cost().getCount());
        if (descending) {
            // 配置位「交易列表倒序」：币种和价格一起反过来（金魂币 / 贵的排最前）
            order = order.reversed();
        }
        pairs.sort(order);

        if (pairs.size() > MAX_ENTRIES) {
            return new ArrayList<>(pairs.subList(0, MAX_ENTRIES));
        }
        return pairs;
    }

    /** 币种排序权重：铜 0 / 银 1 / 金 2 / 其它 3。 */
    private static int coinRank(Item item) {
        if (item == ModItems.COPPER_SOUL_COIN.get()) {
            return 0;
        }
        if (item == ModItems.SILVER_SOUL_COIN.get()) {
            return 1;
        }
        if (item == ModItems.GOLDEN_SOUL_COIN.get()) {
            return 2;
        }
        return 3;
    }

    /** 展示数据列表（写 buffer 给客户端用；顺序与 {@link #collectPairs} 完全一致）。 */
    public static List<BuyEntry> collectEntries(@Nullable PlayerNpcEntity npc, boolean descending) {
        List<BuyEntry> list = new ArrayList<>();
        for (Pair pair : collectPairs(npc, descending)) {
            list.add(pair.entry());
        }
        return list;
    }

    /**
     * 配置位「交易列表倒序」(9) 是否开启。
     *
     * <p>默认关 → 铜币在前、价格从低到高；开 → 整个顺序反过来（金魂币 / 贵的在前）。</p>
     */
    public static boolean isListDescending(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return false;
        }
        return player.getCapability(
                        com.TovidY.kunluncontinent.capability.playerattributes
                                .PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.isConfigOpen(9))
                .orElse(false);
    }

    // ==================== 状态 ====================

    private final PlayerNpcEntity npc;

    /** 展示数据（双端都有，数量一致 → 槽位数量一致）。 */
    private final List<BuyEntry> entries;

    /** 真实报价（只有服务端有，结算用它扣次数）。 */
    @Nullable
    private final List<MerchantOffer> serverOffers;

    private int selectedIndex = 0;
    /** 当前倍数：1 ~ {@link #MAX_QUANTITY}。 */
    private int quantity = 1;

    /** 连点计数（服务端），决定步进是 1/1/2/4/8... */
    private int comboCount;
    private long lastClickTick = -999L;

    /**
     * 当前选中商品的剩余库存（-1 = 无限 / 客户端未知）。
     *
     * <p>服务端算，走 {@link DataSlot} 同步；购买后 {@code broadcastChanges}
     * 会把它一起推给客户端，所以界面上的「剩余 N」会实时减少。</p>
     */
    private int remainingCache = -1;

    /** 客户端构造：商品从 buffer 读。 */
    public BuyMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        super(ModMenuTypes.BUY_MENU.get(), id);
        this.npc = null;
        this.serverOffers = null;
        this.entries = BuyEntry.read(buf);
        addPlayerInventory(inv);
        addSyncSlots();
    }

    /** 服务端构造：带着 NPC 和它当前的报价表。 */
    public BuyMenu(int id, Inventory inv, @Nullable PlayerNpcEntity npc) {
        super(ModMenuTypes.BUY_MENU.get(), id);
        this.npc = npc;

        // 🚨 entries 与 serverOffers 必须来自同一份排序结果，否则
        //    「点第 3 条」在客户端显示的是 A、服务端结算的却是 B。
        List<Pair> pairs = collectPairs(npc, isListDescending(inv.player));
        this.entries = new ArrayList<>(pairs.size());
        List<MerchantOffer> real = new ArrayList<>(pairs.size());
        for (Pair pair : pairs) {
            this.entries.add(pair.entry());
            real.add(pair.offer());
        }
        this.serverOffers = real;

        addPlayerInventory(inv);
        addSyncSlots();
    }

    // 商品列表的布局与绘制全部搬到 BuyScreen（不再用 Slot），
    // 这里只保留背包槽。

    private void addPlayerInventory(Inventory inv) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, INV_X + col * 18, INV_Y + 58));
        }
    }

    private void addSyncSlots() {
        addDataSlot(new DataSlot() {
            @Override public int get() { return selectedIndex; }
            @Override public void set(int value) { selectedIndex = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return quantity; }
            @Override public void set(int value) { quantity = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() { return computeRemaining(selectedIndex); }
            @Override public void set(int value) { remainingCache = value; }
        });

    }

    // ==================== 查询（客户端绘制用） ====================

    public int getVisibleCount() { return entries.size(); }

    /** 按索引取一格商品（tooltip / 列表绘制用）。 */
    /** 全部商品（最多 {@link #MAX_ENTRIES} 条），客户端拿它整张列表自绘。 */
    public List<BuyEntry> getEntries() {
        return entries;
    }

    @Nullable
    public BuyEntry entryAt(int index) {
        return index >= 0 && index < entries.size() ? entries.get(index) : null;
    }

    @Nullable
    public BuyEntry getSelectedEntry() {
        return selectedIndex >= 0 && selectedIndex < entries.size() ? entries.get(selectedIndex) : null;
    }

    public int getSelectedIndex() { return selectedIndex; }

    public int getQuantity() {
        return Math.max(1, Math.min(MAX_QUANTITY, quantity));
    }

    /** 单价（多少个货币物品）。 */
    public int getUnitCost() {
        BuyEntry entry = getSelectedEntry();
        return entry == null || entry.cost().isEmpty() ? 0 : entry.cost().getCount();
    }

    public ItemStack getCurrencyIcon() {
        BuyEntry entry = getSelectedEntry();
        return entry == null ? ItemStack.EMPTY : entry.cost();
    }

    public ItemStack getResultIcon() {
        BuyEntry entry = getSelectedEntry();
        return entry == null ? ItemStack.EMPTY : entry.result();
    }

    /** 一次确认总共要付多少货币。 */
    public int getTotalCost() {
        return getUnitCost() * getQuantity();
    }

    /** 一次确认总共能拿到多少个商品。 */
    public int getTotalResult() {
        BuyEntry entry = getSelectedEntry();
        return entry == null ? 0 : entry.result().getCount() * getQuantity();
    }

    public boolean isOutOfStock() {
        BuyEntry entry = getSelectedEntry();
        if (entry == null) {
            return true;
        }
        MerchantOffer offer = serverOffer(selectedIndex);
        // 客户端（offer == null）无法判断库存，按「可买」处理，真正拦截在服务端
        return offer != null && offer.isOutOfStock();
    }

    /**
     * 某条商品还能买几次；{@code -1} 表示不限（或客户端没有 offer 数据）。
     *
     * <p>⚠️ {@code maxUses <= 0} 在原版里等于「无限」，不是「已卖完」——
     * {@code isOutOfStock()} 那种 {@code uses >= maxUses} 的写法只对正数成立。</p>
     */
    private int computeRemaining(int index) {
        MerchantOffer offer = serverOffer(index);
        if (offer == null) {
            return -1;
        }
        int max = offer.getMaxUses();
        return max <= 0 ? -1 : Math.max(0, max - offer.getUses());
    }

    /** 界面读这个：当前选中商品还剩几次（-1 = 不限）。 */
    public int getSelectedRemaining() {
        return remainingCache;
    }

    @Nullable
    private MerchantOffer serverOffer(int index) {
        return serverOffers != null && index >= 0 && index < serverOffers.size()
                ? serverOffers.get(index) : null;
    }

    // ==================== 交互 ====================

    /** 点商品格 = 选中，不搬物品。 */
    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        // 商品列表已经不是槽了，选中一律走 clickMenuButton(BTN_SELECT_BASE + 全局索引)
        super.clicked(slotId, button, type, player);
    }

    /**
     * 数量 + / -，以及确认购买。
     *
     * <h3>连点加速</h3>
     * <p>隔得久（> {@link #COMBO_WINDOW_TICKS}）→ 步进 1；连续快按时步进按
     * 1、1、2、4、8、16… 递增，这样从 1 按到 64 不用点几十下，慢点又能精确调。</p>
     */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        switch (id) {
            case BTN_QTY_UP -> {
                quantity = Math.min(MAX_QUANTITY, getQuantity() + nextStep(player));
                broadcastChanges();
                return true;
            }
            case BTN_QTY_DOWN -> {
                quantity = Math.max(1, getQuantity() - nextStep(player));
                broadcastChanges();
                return true;
            }
            case BTN_TOGGLE_BANK -> {
                var cap = com.TovidY.kunluncontinent.bank.BankAccount.capability(player);
                if (cap != null) {
                    cap.toggleConfig(com.TovidY.kunluncontinent.bank.BankAccount.CONFIG_AUTO_TRADE);
                    // ⚠️ toggleConfig 只改本地，必须手动同步，否则客户端图标状态不跟着变
                    if (player instanceof ServerPlayer sp) {
                        com.TovidY.kunluncontinent.network.SynsAPI.synsPlayerAttribute(sp);
                    }
                }
                return true;
            }
            case BTN_CONFIRM -> {
                return tryBuy(player);
            }
            default -> {
                // 选中第 N 条：id = BTN_SELECT_BASE + 全局索引
                int index = id - BTN_SELECT_BASE;
                if (index >= 0 && index < entries.size()) {
                    if (index != selectedIndex) {
                        selectedIndex = index;
                        quantity = 1;
                        broadcastChanges();
                    }
                    return true;
                }
                return false;
            }
        }
    }

    /** 计算这一步该走多大，并推进连点计数。 */
    private int nextStep(Player player) {
        long now = player.level().getGameTime();
        if (now - lastClickTick <= COMBO_WINDOW_TICKS) {
            comboCount++;
        } else {
            comboCount = 0;
        }
        lastClickTick = now;
        // combo 0/1 → 1，2 → 2，3 → 4，4 → 8 ...
        return 1 << Math.max(0, comboCount - 1);
    }

    /**
     * 真正结算：验货 → 扣货币 → 给物品。
     *
     * <p>顺序刻意是「先算总价 → 检查货币够不够 → 检查背包放不放得下 → 才动手扣」，
     * 这样任何一步失败都不会出现「钱扣了货没给」的半成品状态。</p>
     */
    private boolean tryBuy(Player player) {
        MerchantOffer offer = serverOffer(selectedIndex);
        if (offer == null) {
            return false;   // 客户端调用永远走不到结算
        }
        if (offer.isOutOfStock()) {
            tell(player, "§c这件货已经卖完了。");
            return false;
        }

        int qty = getQuantity();

        // 🚨 批量购买必须和库存上限对齐：只判「卖完了」不够，
        //    剩 10 次的时候一次买 64 份照样会超卖。
        int remaining = computeRemaining(selectedIndex);
        if (remaining >= 0 && qty > remaining) {
            tell(player, "§c库存不足：这件最多还能买 §e" + remaining + " §c个。");
            return false;
        }

        Item currency = offer.getCostA().getItem();
        int totalCost = getUnitCost() * qty;
        int totalItems = offer.getResult().getCount() * qty;

        // ⚠️ 顺序很重要：先确认背包放得下，再去银行取钱。
        //    反过来的话，「取完钱发现放不下」会让银行余额白白变少（钱虽回到背包，但玩家会以为被吞了）。
        ItemStack give = offer.getResult().copyWithCount(totalItems);
        if (!canFit(player, give)) {
            tell(player, "§c背包放不下了，先清一清再买。");
            return false;
        }

        // 背包 + 银行 够不够？够才动手取 —— 否则「取一半又买不成」，
        // 钱白白从银行挪到背包里，玩家会以为被吞了。
        int have = countItem(player, currency);
        if (have < totalCost) {
            BankAccount.Coin coin = BankAccount.Coin.byItem(currency);
            var cap = BankAccount.capability(player);
            boolean autoTrade = coin != null && cap != null
                    && cap.isConfigOpen(BankAccount.CONFIG_AUTO_TRADE);
            int bankStored = autoTrade ? BankAccount.getStored(cap, coin) : 0;

            if (have + bankStored >= totalCost) {
                if (player instanceof ServerPlayer sp) {
                    BankAccount.withdraw(sp, coin, totalCost - have);
                }
            } else {
                tell(player, "§c" + currency.getDescription().getString() + " 不够：需要 §e"
                        + totalCost + " §c个，背包 §e" + have
                        + (autoTrade ? " §c+ 银行 §e" + bankStored : "") + " §c个。");
                return false;
            }
        }
        if (countItem(player, currency) < totalCost) {
            tell(player, "§c" + currency.getDescription().getString()
                    + " 不够，需要 §e" + totalCost + " §c个。");
            return false;
        }

        consumeItem(player, currency, totalCost);
        ItemStack leftover = give.copy();
        player.getInventory().add(leftover);
        if (!leftover.isEmpty()) {
            player.drop(leftover, false);
        }

        for (int i = 0; i < qty; i++) {
            offer.increaseUses();
        }
        if (player instanceof ServerPlayer sp) {
            if (npc != null) {
                npc.notifyTrade(offer);
            }
            sp.containerMenu.broadcastChanges();
            // 🚨 必须同步属性：银行余额/背包变动都在 capability 里，
            //    只发槽位同步的话界面上的「金/银/铜」还是扣款前的旧数字。
            com.TovidY.kunluncontinent.network.SynsAPI.synsPlayerAttribute(sp);
        }
        tell(player, "§a已购买 §e" + totalItems + " §a个 "
                + offer.getResult().getHoverName().getString());
        return true;
    }

    private static boolean canFit(Player player, ItemStack stack) {
        if (stack.getCount() > 64 * 36) {
            return false;
        }
        int free = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (slot.isEmpty()) {
                free += 64;
            } else if (ItemStack.isSameItemSameTags(slot, stack)) {
                free += Math.max(0, slot.getMaxStackSize() - slot.getCount());
            }
            if (free >= stack.getCount()) {
                return true;
            }
        }
        return false;
    }

    private static int countItem(Player player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void consumeItem(Player player, Item item, int amount) {
        for (int i = 0; i < player.getInventory().getContainerSize() && amount > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(item)) {
                continue;
            }
            int take = Math.min(amount, stack.getCount());
            stack.shrink(take);
            amount -= take;
        }
    }

    private static void tell(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;   // 商品格不能拖，背包内也不做快捷移动
    }

    @Override
    public boolean stillValid(Player player) {
        return npc == null || (npc.isAlive() && player.distanceToSqr(npc) < 64.0D);
    }

    @Nullable
    public PlayerNpcEntity getNpc() {
        return npc;
    }
}

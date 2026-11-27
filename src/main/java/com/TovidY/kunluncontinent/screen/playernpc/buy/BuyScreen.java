package com.TovidY.kunluncontinent.screen.playernpc.buy;

import com.TovidY.kunluncontinent.bank.BankAccount;
import com.TovidY.kunluncontinent.item.ModItems;
import com.TovidY.kunluncontinent.screen.KunlunContainerScreen;
import com.TovidY.kunluncontinent.screen.KunlunGuiHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * 自建交易栏的绘制层。
 *
 * <h3>商品列表为什么彻底不用 Slot</h3>
 * <p>之前用 10 个只读槽 + 服务端换内容做滚动，一路踩三个坑：</p>
 * <ul>
 *   <li><b>错位</b>：图标走槽同步、价格用本地 {@code scrollRows} 算 —— 两个数据源一旦差一帧，
 *       图标和价格就对不上；</li>
 *   <li><b>卡顿</b>：每次滚轮都要等服务端往返 + {@code broadcastChanges}；</li>
 *   <li><b>点击选中错商品</b>：滚动行号是异步同步过来的，滚完立刻点就是旧值。</li>
 * </ul>
 * <p>现在列表是<b>纯绘制</b>：图标 {@code renderItem}、价格 {@code drawString}，全部来自同一份
 * {@code entries}；滚动是纯客户端字段 {@link #localScroll}，零延迟；
 * 点击时把「窗口位置 + 滚动行」换算成全局序号，用按钮包发给服务端。</p>
 */
public class BuyScreen extends KunlunContainerScreen<BuyMenu> {

    private static final int GOLD = 0xFFE6B800;
    private static final int GOLD_DIM = 0xFF8A6D3B;
    private static final int TEXT = 0xFFDDDDDD;
    private static final int TEXT_DIM = 0xFF8A93A5;
    private static final int STRIP_BG = 0xFF0D1117;
    private static final int STRIP_BG_SEL = 0xFF1E2A3A;

    // ---- 右侧信息区 ----
    private static final int NAME_Y = 28;
    private static final int COST_ROW_Y = 46;
    private static final int TOTAL_ROW_Y = 62;
    private static final int QTY_ROW_Y = 80;
    private static final int CONFIRM_Y = 100;

    private static final int QBTN_W = 16;
    private static final int QBTN_H = 16;

    // ---- 银行区块 ----
    private static final int BANK_BOX_X = 176;
    private static final int BANK_BOX_Y = 144;
    private static final int BANK_BOX_W = 88;
    /** 和背包同高（144~224）：标题 + 三行余额 + 小按钮全部装在框内。 */
    private static final int BANK_BOX_H = 80;
    private static final int BANK_ICON_X = 181;
    private static final int BANK_Y = 160;
    private static final int BANK_ROW_H = 13;
    /** 图标缩到 0.8（≈13px），才塞得进 13px 行距而不互相压住。 */
    private static final float BANK_ICON_SCALE = 0.8F;
    private static final int BANK_BTN_Y = 204;
    private static final int BANK_BTN_H = 14;

    /** 已向下滚了几行（纯客户端，0 = 最上面）。 */
    private int localScroll;

    private KunlunGuiHelper.HandDrawnButton bankButton;

    public BuyScreen(BuyMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = BuyMenu.PANEL_W;
        this.imageHeight = BuyMenu.PANEL_H;
        this.inventoryLabelY = -9999;
        this.titleLabelY = -9999;
    }

    // ==================== 布局换算 ====================

    private static int stripX(int slot) {
        return BuyMenu.LIST_X + (slot % BuyMenu.LIST_COLS) * (BuyMenu.STRIP_W + BuyMenu.COL_GAP);
    }

    private static int stripY(int slot) {
        return BuyMenu.LIST_Y + (slot / BuyMenu.LIST_COLS) * BuyMenu.ROW_H;
    }

    /** 格子序号 → 商品全局序号。 */
    private int globalAt(int slot) {
        return (localScroll + slot / BuyMenu.LIST_COLS) * BuyMenu.LIST_COLS
                + slot % BuyMenu.LIST_COLS;
    }

    private int totalRows() {
        return (this.menu.getVisibleCount() + BuyMenu.LIST_COLS - 1) / BuyMenu.LIST_COLS;
    }

    private int maxScroll() {
        return Math.max(0, totalRows() - BuyMenu.LIST_VISIBLE_ROWS);
    }

    // ==================== 初始化 ====================

    @Override
    protected void init() {
        super.init();

        int bx = this.leftPos + BuyMenu.INFO_BOX_X;
        int by = this.topPos;

        addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                this.font, bx + 74, by + QTY_ROW_Y, QBTN_W, QBTN_H,
                Component.literal("§c-"),
                b -> clickButton(BuyMenu.BTN_QTY_DOWN),
                () -> List.of(Component.literal("§7数量 -1"),
                        Component.literal("§8连续快按会加速"))));

        addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                this.font, bx + 94, by + QTY_ROW_Y, QBTN_W, QBTN_H,
                Component.literal("§a+"),
                b -> clickButton(BuyMenu.BTN_QTY_UP),
                () -> List.of(Component.literal("§7数量 +1"),
                        Component.literal("§8连续快按会加速"))));

        this.bankButton = addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                this.font, this.leftPos + BANK_BOX_X + 4, this.topPos + BANK_BTN_Y,
                BANK_BOX_W - 8, BANK_BTN_H,
                Component.literal("自动取币"),
                b -> clickButton(BuyMenu.BTN_TOGGLE_BANK),
                () -> List.of(Component.literal("§7买不够时自动从银行取币"),
                        Component.literal("§8与配置面板里的是同一个开关"))));

        addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                this.font, bx + 4, by + CONFIRM_Y, BuyMenu.INFO_BOX_W - 8, 20,
                Component.literal("确认购买"),
                b -> clickButton(BuyMenu.BTN_CONFIRM),
                () -> this.menu.getSelectedEntry() == null
                        ? List.of(Component.literal("§7先选一件商品"))
                        : List.of(Component.literal("§7合计 §e" + this.menu.getTotalCost()),
                                  Component.literal("§7可得 §f" + this.menu.getTotalResult() + " §7个"))));
    }

    /** 🚨 必须发包给服务端，客户端直接调 {@code clickMenuButton} 服务端收不到。 */
    private void clickButton(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    // ==================== 背景 ====================

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        KunlunGuiHelper.renderKunlunBackground(g, x, y, BuyMenu.PANEL_W, BuyMenu.PANEL_H);

        g.fill(x + 8, y + 20, x + BuyMenu.PANEL_W - 8, y + 21, 0x66D4AF37);

        drawSubPanel(g, x + BuyMenu.LIST_BOX_X, y + BuyMenu.LIST_BOX_Y,
                BuyMenu.LIST_BOX_W, BuyMenu.LIST_BOX_H);
        drawSubPanel(g, x + BuyMenu.INFO_BOX_X, y + BuyMenu.INFO_BOX_Y,
                BuyMenu.INFO_BOX_W, BuyMenu.INFO_BOX_H);

        // 商品长条 + 图标（全部手绘，不走 Slot）
        var entries = this.menu.getEntries();
        for (int slot = 0; slot < BuyMenu.SLOT_COUNT; slot++) {
            int global = globalAt(slot);
            if (global >= entries.size()) {
                break;
            }
            BuyMenu.BuyEntry entry = entries.get(global);
            int sx = x + stripX(slot);
            int sy = y + stripY(slot);
            boolean selected = global == this.menu.getSelectedIndex();

            g.fill(sx, sy, sx + BuyMenu.STRIP_W, sy + BuyMenu.STRIP_H,
                    selected ? STRIP_BG_SEL : STRIP_BG);
            g.renderOutline(sx, sy, BuyMenu.STRIP_W, BuyMenu.STRIP_H,
                    selected ? GOLD : 0xFF374151);

            // 图标：18×18 槽内居中（16×16 图标 +1 偏移）
            g.renderItem(entry.result(), sx + 2, sy + 1);
        }

        drawScrollbar(g);

        int divY = y + BuyMenu.INV_Y - 10;
        g.fill(x + 8, divY, x + BuyMenu.PANEL_W - 8, divY + 1, 0x66D4AF37);

        // 玩家背包槽底
        for (var slot : this.menu.slots) {
            if (slot.container instanceof Inventory) {
                KunlunGuiHelper.renderSlotBackground(g, x + slot.x - 1, y + slot.y - 1, false);
            }
        }
    }

    private void drawSubPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0x40000000);
        g.renderOutline(x, y, w, h, GOLD_DIM);
    }

    /** 列表右侧的细滚动条：轨道 + 按比例定位的滑块。 */
    private void drawScrollbar(GuiGraphics g) {
        int total = totalRows();
        int visible = BuyMenu.LIST_VISIBLE_ROWS;
        if (total <= visible) {
            return;
        }

        int trackX = this.leftPos + BuyMenu.LIST_BOX_X + BuyMenu.LIST_BOX_W - 6;
        int trackY = this.topPos + BuyMenu.LIST_Y;
        int trackH = visible * BuyMenu.ROW_H;

        g.fill(trackX, trackY, trackX + 3, trackY + trackH, 0xFF0A0D13);
        g.renderOutline(trackX, trackY, 3, trackH, 0xFF2A3447);

        int thumbH = Math.max(10, trackH * visible / total);
        int travel = trackH - thumbH;
        int max = Math.max(1, maxScroll());
        int thumbY = trackY + travel * Math.min(localScroll, max) / max;

        g.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, GOLD);
        g.renderOutline(trackX, thumbY, 3, thumbH, 0xFFE6B800);
    }

    // ==================== 文字 ====================

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        var font = this.font;

        g.drawString(font, "交易", 10, 7, GOLD, false);

        // 长条上的价格
        var entries = this.menu.getEntries();
        for (int slot = 0; slot < BuyMenu.SLOT_COUNT; slot++) {
            int global = globalAt(slot);
            if (global >= entries.size()) {
                break;
            }
            BuyMenu.BuyEntry entry = entries.get(global);
            int sx = stripX(slot);
            int sy = stripY(slot);
            String price = entry.cost().getCount() + currencySuffix(entry.cost().getItem());
            g.drawString(font, font.plainSubstrByWidth(price, BuyMenu.STRIP_W - 22),
                    sx + 21, sy + 5,
                    global == this.menu.getSelectedIndex() ? GOLD : currencyColor(entry.cost().getItem()),
                    false);
        }

        drawBankBalances(g);

        BuyMenu.BuyEntry entry = this.menu.getSelectedEntry();
        if (entry == null) {
            g.drawString(font, "没有可交易的商品", BuyMenu.INFO_BOX_X + 6, NAME_Y, TEXT_DIM, false);
            return;
        }

        // 名字 + 右侧剩余库存（名字先按剩余空间截断，别把库存数字挤掉）
        int remaining = this.menu.getSelectedRemaining();
        String stockText = remaining < 0 ? "§7不限" : "§7剩 §f" + remaining;
        int stockW = font.width(stockText);

        String name = entry.result().getHoverName().getString();
        g.drawString(font, font.plainSubstrByWidth(name, BuyMenu.INFO_BOX_W - 12 - stockW),
                BuyMenu.INFO_BOX_X + 6, NAME_Y, GOLD, false);

        g.drawString(font, stockText,
                BuyMenu.INFO_BOX_X + BuyMenu.INFO_BOX_W - 6 - stockW, NAME_Y,
                remaining == 0 ? 0xFFFF7070 : TEXT_DIM, false);

        drawCostRow(g, "单价", entry.cost().getItem(), this.menu.getUnitCost(), COST_ROW_Y);
        drawCostRow(g, "合计", entry.cost().getItem(), this.menu.getTotalCost(), TOTAL_ROW_Y);

        g.drawString(font, "数量", BuyMenu.INFO_BOX_X + 6, QTY_ROW_Y + 4, TEXT_DIM, false);
        g.drawString(font, "×" + this.menu.getQuantity(),
                BuyMenu.INFO_BOX_X + 34, QTY_ROW_Y + 4, GOLD, false);
    }

    private void drawCostRow(GuiGraphics g, String label, Item currency, int amount, int y) {
        var font = this.font;
        g.drawString(font, label, BuyMenu.INFO_BOX_X + 6, y + 2, TEXT_DIM, false);

        int cursor = BuyMenu.INFO_BOX_X + 34;
        if (currency != null && currency != Items.AIR) {
            g.renderItem(new ItemStack(currency), cursor, y - 2);
            cursor += 18;
        }
        g.drawString(font, amount + currencySuffix(currency), cursor + 1, y + 2,
                currencyColor(currency), false);
    }

    private void drawBankBalances(GuiGraphics g) {
        var player = this.minecraft == null ? null : this.minecraft.player;
        if (player == null) {
            return;
        }
        var font = this.font;

        drawSubPanel(g, BANK_BOX_X, BANK_BOX_Y, BANK_BOX_W, BANK_BOX_H);
        g.drawString(font, "银行", BANK_BOX_X + 5, BANK_BOX_Y + 4, GOLD, false);
        g.fill(BANK_BOX_X + 4, BANK_BOX_Y + 15, BANK_BOX_X + BANK_BOX_W - 4, BANK_BOX_Y + 16,
                0x40D4AF37);

        int y = BANK_Y;
        for (BankAccount.Coin coin : new BankAccount.Coin[]{
                BankAccount.Coin.GOLD, BankAccount.Coin.SILVER, BankAccount.Coin.COPPER}) {
            // 图标贴左边并缩到 0.8（13px），这样 13px 行距下行与行不会互相压住
            g.pose().pushPose();
            g.pose().translate(BANK_ICON_X, y - 2, 0);
            g.pose().scale(BANK_ICON_SCALE, BANK_ICON_SCALE, 1.0F);
            g.renderItem(new ItemStack(coin.item()), 0, 0);
            g.pose().popPose();
            int amount = BankAccount.getStored(player, coin);
            String text = BankAccount.fmt(amount);
            int tx = BANK_BOX_X + BANK_BOX_W - 6 - font.width(text);
            g.drawString(font, text, tx, y + 1,
                    amount > 0 ? coin.color() : 0xFF606878, false);
            y += BANK_ROW_H;
        }
    }

    /** 币种简称。 */
    private static String currencySuffix(Item item) {
        if (item == ModItems.COPPER_SOUL_COIN.get()) {
            return "铜";
        }
        if (item == ModItems.SILVER_SOUL_COIN.get()) {
            return "银";
        }
        if (item == ModItems.GOLDEN_SOUL_COIN.get()) {
            return "金";
        }
        return "";
    }

    private static int currencyColor(Item item) {
        if (item == ModItems.COPPER_SOUL_COIN.get()) {
            return 0xFFD08A4A;
        }
        if (item == ModItems.SILVER_SOUL_COIN.get()) {
            return 0xFFC8D0DC;
        }
        if (item == ModItems.GOLDEN_SOUL_COIN.get()) {
            return 0xFFFFD54A;
        }
        return TEXT;
    }

    // ==================== tooltip ====================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (this.bankButton != null && this.minecraft != null && this.minecraft.player != null) {
            var cap = BankAccount.capability(this.minecraft.player);
            boolean on = cap != null && cap.isConfigOpen(BankAccount.CONFIG_AUTO_TRADE);
            this.bankButton.setMessage(Component.literal(on ? "§a自动取币 开" : "§7自动取币 关"));
        }

        super.render(g, mouseX, mouseY, partialTick);

        double px = toPanelX(mouseX) - this.leftPos;
        double py = toPanelY(mouseY) - this.topPos;

        // 商品长条
        int slot = stripSlotAt(px, py);
        if (slot >= 0) {
            int global = globalAt(slot);
            BuyMenu.BuyEntry entry = this.menu.entryAt(global);
            if (entry != null) {
                g.renderComponentTooltip(this.font, List.of(
                        entry.result().getHoverName().copy().withStyle(ChatFormatting.GOLD),
                        Component.literal("单价 " + entry.cost().getCount()
                                + currencySuffix(entry.cost().getItem())
                                + "§7（" + entry.cost().getHoverName().getString() + "）"),
                        Component.literal("点一下选中，右侧调数量")
                                .withStyle(ChatFormatting.DARK_GRAY)
                ), mouseX, mouseY);
                return;
            }
        }

        // 按钮
        for (var child : this.children()) {
            if (child instanceof KunlunGuiHelper.HandDrawnButton btn) {
                btn.renderTooltip(g, mouseX, mouseY);
            }
        }

        // 背包槽
        var hovered = inventorySlotAt(px, py);
        if (hovered != null && !hovered.getItem().isEmpty()) {
            g.renderTooltip(this.font, hovered.getItem(), mouseX, mouseY);
        }
    }

    /** 鼠标（面板坐标）落在第几个商品格子（含价格区）。 */
    private int stripSlotAt(double mx, double my) {
        int lx = (int) Math.floor(mx) - BuyMenu.LIST_X;
        int ly = (int) Math.floor(my) - BuyMenu.LIST_Y;
        if (lx < 0 || ly < 0) {
            return -1;
        }
        int colStride = BuyMenu.STRIP_W + BuyMenu.COL_GAP;
        int col = lx / colStride;
        if (col >= BuyMenu.LIST_COLS || lx % colStride >= BuyMenu.STRIP_W) {
            return -1;
        }
        int row = ly / BuyMenu.ROW_H;
        if (ly % BuyMenu.ROW_H >= BuyMenu.STRIP_H) {
            return -1;
        }
        int slot = row * BuyMenu.LIST_COLS + col;
        if (slot >= BuyMenu.SLOT_COUNT) {
            return -1;
        }
        return globalAt(slot) < this.menu.getVisibleCount() ? slot : -1;
    }

    private net.minecraft.world.inventory.Slot inventorySlotAt(double px, double py) {
        for (var slot : this.menu.slots) {
            if (!(slot.container instanceof Inventory)) {
                continue;
            }
            double sx = slot.x - 1;
            double sy = slot.y - 1;
            if (px >= sx && px < sx + 18 && py >= sy && py < sy + 18) {
                return slot;
            }
        }
        return null;
    }

    // ==================== 交互 ====================

    /** 整条（含价格区）都能点：换算成全局序号发按钮包。 */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double px = toPanelX(mouseX) - this.leftPos;
        double py = toPanelY(mouseY) - this.topPos;

        int slot = stripSlotAt(px, py);
        if (slot >= 0) {
            clickButton(BuyMenu.BTN_SELECT_BASE + globalAt(slot));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * 滚轮：<b>纯本地</b>，不发给服务端。
     *
     * <p>列表已经不是槽了，滚动只影响「画哪几条」，服务端完全不需要知道 ——
     * 这样滚轮零延迟，也不会出现「滚完立刻点选中错商品」。</p>
     */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int max = maxScroll();
        if (max <= 0) {
            return true;
        }
        int next = (int) Math.max(0, Math.min(max, localScroll - Math.signum(delta)));
        localScroll = next;
        return true;
    }
}

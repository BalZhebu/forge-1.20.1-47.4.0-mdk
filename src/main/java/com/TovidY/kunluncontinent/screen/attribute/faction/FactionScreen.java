package com.TovidY.kunluncontinent.screen.attribute.faction;

import com.TovidY.kunluncontinent.capability.faction.FactionCapability;
import com.TovidY.kunluncontinent.capability.faction.FactionEntry;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.C2SFactionActionPacket;
import com.TovidY.kunluncontinent.screen.KunlunContainerScreen;
import com.TovidY.kunluncontinent.screen.KunlunGuiHelper;
import com.TovidY.kunluncontinent.screen.attribute.AttributeTabBar;
import com.TovidY.kunluncontinent.screen.attribute.AttributeTabs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 属性面板的「阵营」页签（330×190）。
 *
 * <h3>布局</h3>
 * <pre>
 *  ┌ 阵营面板 ────────────────────────────────────────────────┐
 *  │ 【同盟概览】                 │ [我的同盟][附近实体]        │
 *  │  生物同盟 n / 30             │ ┌───────────────────────┐ │
 *  │  玩家同盟 n / 30             │ │● 僵尸            [+] │ │
 *  │  ─────────                  │ │● 阿呆 · 骷髅      [+] │ │
 *  │  · 木棍右键生物 = 拉入       │ │…                      │ │
 *  │  · 潜行 + 右键 = 移出        │ └───────────────────────┘ │
 *  │  · 玩家要对方点「加入」      │                          │
 *  │ [领取盟约木棍]               │                          │
 *  │ [刷新附近实体]               │                          │
 *  │ [清空同盟]                   │                          │
 *  └──────────────────────────────────────────────────────────┘
 * </pre>
 *
 * <h3>为什么列表和行按钮全部手绘、不走 widget</h3>
 * <p>行长 / 行数随数据变化，widget 需要在 {@code version} 变化时重建，
 * 控件生命周期比数据麻烦得多。手绘 + {@link #mouseClicked} 自己算行号更稳，
 * 也不会出现「删完最后一个，按钮还挂在已消失的行上」。</p>
 *
 * <h3>长名字</h3>
 * <p>超出列宽的名字走 {@link #drawMarquee}：裁剪 + 匀速横向滚动（含首尾循环），
 * 不会把文字顶出边框，也不会因为名字太长把「+ / ×」按钮挤掉。</p>
 */
public class FactionScreen extends KunlunContainerScreen<FactionMenu> implements AttributeTabBar.Host {

    /** 列表可见行数。 */
    private static final int ROWS = 8;
    /** 行高。 */
    private static final int ROW_H = 17;
    /** 左侧概览区宽度（含按钮）。 */
    private static final int LEFT_W = 140;
    /** 列表区域（面板坐标）。 */
    private static final int LIST_X = 156;
    private static final int LIST_Y = 46;
    private static final int LIST_W = 164;
    /** 两个小标签的位置。 */
    private static final int TAB_Y = 26;
    private static final int TAB_W = 78;
    private static final int TAB_H = 16;

    private boolean nearbyTab;
    private int scroll;
    private long lastVersion = Long.MIN_VALUE;

    public FactionScreen(FactionMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 330;
        this.imageHeight = 190;
    }

    // ==================================================================================
    //  构建
    // ==================================================================================

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;

        AttributeTabBar.buildTabs(this, AttributeTabs.PAGE_FACTION);

        int x = this.leftPos + 10;
        this.addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(this.font, x, this.topPos + 124,
                LEFT_W, 18, Component.literal("领取盟约木棍"),
                b -> sendAction(C2SFactionActionPacket.GIVE_WAND, null),
                () -> List.of(Component.literal("§7背包里发一根盟约木棍"),
                        Component.literal("§7右键生物拉入、潜行右键移出"))));

        this.addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(this.font, x, this.topPos + 146,
                LEFT_W, 18, Component.literal("刷新附近实体"),
                b -> {
                    nearbyTab = true;
                    sendAction(C2SFactionActionPacket.REFRESH, null);
                },
                () -> List.of(Component.literal("§7重新扫描 32 格内的实体"))));

        this.addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(this.font, x, this.topPos + 168,
                LEFT_W, 18, Component.literal("清空同盟"),
                b -> sendAction(C2SFactionActionPacket.CLEAR, null),
                () -> List.of(Component.literal("§c清空整张名单（双向同盟两边都会解除）"))));
    }

    // ==================================================================================
    //  渲染
    // ==================================================================================

    @Override
    protected void renderPanel(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.renderPanel(guiGraphics, mouseX, mouseY, partialTicks);

        for (var child : this.children()) {
            if (child instanceof KunlunGuiHelper.HandDrawnButton btn) {
                btn.renderTooltip(guiGraphics, mouseX, mouseY);
            }
        }
        renderRowTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        KunlunGuiHelper.renderKunlunBackground(gui, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);

        gui.drawString(this.font, "§6阵营面板", this.leftPos + 12, this.topPos + 10, 0xFFFFFF, true);
        gui.fill(this.leftPos + 10, this.topPos + 22, this.leftPos + this.imageWidth - 10, this.topPos + 23, 0xFF8A6D3B);

        renderOverview(gui);
        renderTabs(gui, mouseX, mouseY);
        renderList(gui, mouseX, mouseY);
    }

    private void renderOverview(GuiGraphics gui) {
        int x = this.leftPos + 12;
        int y = this.topPos + 30;

        gui.drawString(this.font, "§e【同盟概览】", x, y, 0xFFFFFF, true);

        int mobs = 0;
        int players = 0;
        for (FactionEntry entry : FactionClientData.allies()) {
            if (entry.player()) {
                players++;
            } else {
                mobs++;
            }
        }
        gui.drawString(this.font, "§7生物同盟： " + color(mobs, FactionCapability.MAX_MOBS) + mobs
                + " §7/ §f" + FactionCapability.MAX_MOBS, x, y + 14, 0xFFFFFF, false);
        gui.drawString(this.font, "§7玩家同盟： " + color(players, FactionCapability.MAX_PLAYERS) + players
                + " §7/ §f" + FactionCapability.MAX_PLAYERS, x, y + 26, 0xFFFFFF, false);

        gui.fill(x, y + 40, x + LEFT_W - 6, y + 41, 0x40FFFFFF);

        gui.drawString(this.font, "§8· 木棍右键生物 = 拉入", x, y + 46, 0xFFFFFF, false);
        gui.drawString(this.font, "§8· 潜行 + 右键 = 移出", x, y + 58, 0xFFFFFF, false);
        gui.drawString(this.font, "§8· 玩家要对方点「加入」", x, y + 70, 0xFFFFFF, false);
        gui.drawString(this.font, "§8· 敌对仅限 8000 年以下", x, y + 82, 0xFFFFFF, false);
    }

    private String color(int value, int max) {
        return value >= max ? "§c" : "§a";
    }

    private void renderTabs(GuiGraphics gui, int mouseX, int mouseY) {
        int x0 = this.leftPos + LIST_X;
        int y0 = this.topPos + TAB_Y;
        drawTab(gui, x0, y0, TAB_W, "我的同盟", !nearbyTab, mouseX, mouseY);
        drawTab(gui, x0 + TAB_W + 6, y0, TAB_W, "附近实体", nearbyTab, mouseX, mouseY);
    }

    private void drawTab(GuiGraphics gui, int x, int y, int width, String label,
                         boolean selected, int mouseX, int mouseY) {
        boolean hovered = inside(mouseX, mouseY, x, y, width, TAB_H);
        int bg = selected ? 0xFF2A364F : (hovered ? 0xFF1F2937 : 0xFF111827);
        int border = selected ? 0xFFE6B800 : (hovered ? 0xFF9CA3AF : 0xFF4B5563);
        gui.fill(x, y, x + width, y + TAB_H, bg);
        gui.renderOutline(x, y, width, TAB_H, border);
        if (selected) {
            gui.fill(x, y, x + width, y + 2, 0xFFFFD700);
        }
        int textX = x + (width - this.font.width(label)) / 2;
        gui.drawString(this.font, label, textX, y + 4, selected ? 0xFFFFFF : 0xCCCCCC, false);
    }

    private void renderList(GuiGraphics gui, int mouseX, int mouseY) {
        List<FactionEntry> entries = current();
        int maxScroll = Math.max(0, entries.size() - ROWS);
        if (scroll > maxScroll) {
            scroll = maxScroll;
        }

        int x = this.leftPos + LIST_X;
        int y = this.topPos + LIST_Y;
        int h = ROWS * ROW_H;

        gui.fill(x, y, x + LIST_W, y + h, 0x55000000);
        gui.renderOutline(x, y, LIST_W, h, 0xFF374151);

        if (entries.isEmpty()) {
            String hint = nearbyTab ? "§7附近没有可加入的实体" : "§7同盟名单为空";
            gui.drawString(this.font, hint, x + 6, y + 6, 0xAAAAAA, false);
            return;
        }

        for (int row = 0; row < ROWS; row++) {
            int index = scroll + row;
            if (index >= entries.size()) {
                break;
            }
            FactionEntry entry = entries.get(index);
            int rowY = y + row * ROW_H;
            boolean hovered = inside(mouseX, mouseY, x + 1, rowY, LIST_W - 2, ROW_H);

            if (hovered) {
                gui.fill(x + 1, rowY, x + LIST_W - 1, rowY + ROW_H, 0x33FFD700);
            }

            // 状态点：玩家=青色，生物=金色，已消失=暗红
            int dotColor;
            if (!entry.online()) {
                dotColor = 0xFF7A2E2E;
            } else if (entry.player()) {
                dotColor = 0xFF4FC3F7;
            } else {
                dotColor = 0xFFE6B800;
            }
            gui.fill(x + 6, rowY + 6, x + 12, rowY + 12, dotColor);

            // 名字（超长自动滚动）+ 类型
            String name = entry.online() ? entry.name() : entry.name() + " §8(已消失)";
            int textX = x + 16;
            int textMax = LIST_W - 40;
            drawMarquee(gui, entry.online() ? "§f" + name : "§7" + name, textX, rowY + 2, textMax, 0xFFFFFF);
            gui.drawString(this.font, "§8" + entry.subtitle(), textX, rowY + 10, 0xFFFFFF, false);

            // 行按钮：我的同盟 = ×，附近实体 = +
            int btnX = x + LIST_W - 20;
            int btnY = rowY + 2;
            boolean btnHovered = inside(mouseX, mouseY, btnX, btnY, 14, 13);
            int btnBg = btnHovered ? 0xFF7A2E2E : 0xFF181F2C;
            if (nearbyTab) {
                btnBg = btnHovered ? 0xFF2E7A3C : 0xFF181F2C;
            }
            gui.fill(btnX, btnY, btnX + 14, btnY + 13, btnBg);
            gui.renderOutline(btnX, btnY, 14, 13, btnHovered ? 0xFFFFF0A0 : 0xFF4A5568);
            String glyph = nearbyTab ? "+" : "×";
            gui.drawString(this.font, glyph, btnX + (14 - this.font.width(glyph)) / 2, btnY + 3,
                    btnHovered ? 0xFFFFFF : 0xDDDDDD, false);
        }

        // 滚动条：内容超过一屏时右侧出现细条
        if (entries.size() > ROWS) {
            int barX = x + LIST_W - 4;
            int barH = Math.max(12, h * ROWS / entries.size());
            int barY = y + (int) ((h - barH) * (scroll / (float) Math.max(1, entries.size() - ROWS)));
            gui.fill(barX, y + 1, barX + 3, y + h - 1, 0x33FFFFFF);
            gui.fill(barX, barY, barX + 3, barY + barH, 0xFFE6B800);
        }
    }

    /** 超宽文字：裁剪 + 循环滚动（每像素 40ms → 约 25 px/s，慢慢滚）。 */
    private void drawMarquee(GuiGraphics gui, String text, int x, int y, int maxWidth, int fallbackColor) {
        int width = this.font.width(text);
        if (width <= maxWidth) {
            gui.drawString(this.font, text, x, y, fallbackColor, false);
            return;
        }
        int gap = 20;
        int span = width + gap;
        int offset = (int) ((System.currentTimeMillis() / 40L) % span);

        gui.enableScissor(x, y - 1, x + maxWidth, y + 9);
        gui.drawString(this.font, text, x - offset, y, fallbackColor, false);
        int second = x - offset + span;
        if (second < x + maxWidth) {
            gui.drawString(this.font, text, second, y, fallbackColor, false);
        }
        gui.disableScissor();
    }

    private void renderRowTooltip(GuiGraphics gui, int mouseX, int mouseY) {
        List<FactionEntry> entries = current();
        int x = this.leftPos + LIST_X;
        int y = this.topPos + LIST_Y;
        for (int row = 0; row < ROWS; row++) {
            int index = scroll + row;
            if (index >= entries.size()) {
                break;
            }
            int rowY = y + row * ROW_H;
            if (!inside(mouseX, mouseY, x + 1, rowY, LIST_W - 2, ROW_H)) {
                continue;
            }
            FactionEntry entry = entries.get(index);
            gui.renderComponentTooltip(this.font, List.of(
                    Component.literal("§f" + entry.name()),
                    Component.literal("§7类型：§f" + entry.subtitle()),
                    Component.literal(entry.online() ? "§a当前在场" : "§c已不在此维度 / 已消失"),
                    Component.literal("§8UUID：" + entry.uuid())
            ), mouseX, mouseY);
            return;
        }
    }

    // ==================================================================================
    //  交互
    // ==================================================================================

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // ⚠️ 基类只在 super 里做缩放换算，所以这里先自己换算再判矩形
            double mx = toPanelX(mouseX);
            double my = toPanelY(mouseY);
            if (handleTabs(mx, my) || handleRow(mx, my)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleTabs(double mx, double my) {
        int x0 = this.leftPos + LIST_X;
        int y0 = this.topPos + TAB_Y;
        if (inside(mx, my, x0, y0, TAB_W, TAB_H)) {
            nearbyTab = false;
            scroll = 0;
            return true;
        }
        if (inside(mx, my, x0 + TAB_W + 6, y0, TAB_W, TAB_H)) {
            nearbyTab = true;
            scroll = 0;
            sendAction(C2SFactionActionPacket.REFRESH, null);
            return true;
        }
        return false;
    }

    private boolean handleRow(double mx, double my) {
        List<FactionEntry> entries = current();
        int x = this.leftPos + LIST_X;
        int y = this.topPos + LIST_Y;
        for (int row = 0; row < ROWS; row++) {
            int index = scroll + row;
            if (index >= entries.size()) {
                break;
            }
            int rowY = y + row * ROW_H;
            int btnX = x + LIST_W - 20;
            if (inside(mx, my, btnX, rowY + 2, 14, 13)) {
                FactionEntry entry = entries.get(index);
                UUID id = entry.uuid();
                if (nearbyTab) {
                    sendAction(entry.player()
                            ? C2SFactionActionPacket.ADD_PLAYER
                            : C2SFactionActionPacket.ADD_MOB, id);
                } else {
                    sendAction(C2SFactionActionPacket.REMOVE, id);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        double mx = toPanelX(mouseX);
        double my = toPanelY(mouseY);
        if (inside(mx, my, this.leftPos + LIST_X, this.topPos + LIST_Y, LIST_W, ROWS * ROW_H)) {
            int maxScroll = Math.max(0, current().size() - ROWS);
            scroll = Mth.clamp(scroll + (delta < 0 ? 1 : -1), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private List<FactionEntry> current() {
        List<FactionEntry> entries = nearbyTab ? FactionClientData.nearby() : FactionClientData.allies();
        long version = FactionClientData.version();
        if (version != lastVersion) {
            lastVersion = version;
            scroll = Mth.clamp(scroll, 0, Math.max(0, entries.size() - ROWS));
        }
        return entries;
    }

    private void sendAction(int action, @Nullable UUID target) {
        NetworkHandler.sendToServer(new C2SFactionActionPacket(action, target));
    }

    private static boolean inside(double mx, double my, int x, int y, int width, int height) {
        return mx >= x && mx < x + width && my >= y && my < y + height;
    }

    // ==================================================================================
    //  AttributeTabBar.Host
    // ==================================================================================

    @Override
    public int leftPos() {
        return this.leftPos;
    }

    @Override
    public int topPos() {
        return this.topPos;
    }

    @Override
    public int imageWidth() {
        return this.imageWidth;
    }

    @Override
    public net.minecraft.client.gui.Font font() {
        return this.font;
    }

    @Override
    public void addWidget(net.minecraft.client.gui.components.AbstractWidget widget) {
        this.addRenderableWidget(widget);
    }
}

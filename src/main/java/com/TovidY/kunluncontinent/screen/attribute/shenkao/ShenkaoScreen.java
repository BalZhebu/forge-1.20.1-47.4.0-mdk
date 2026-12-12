package com.TovidY.kunluncontinent.screen.attribute.shenkao;

import com.TovidY.kunluncontinent.screen.KunlunContainerScreen;
import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import com.TovidY.kunluncontinent.godclass.GodRank;
import com.TovidY.kunluncontinent.godclass.buff.GodBuff;
import com.TovidY.kunluncontinent.godclass.buff.GodBuffs;
import com.TovidY.kunluncontinent.godclass.interfac.GodClientData;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.C2SCheckTaskPacket;
import com.TovidY.kunluncontinent.network.client.C2SEnterCelestial;
import com.TovidY.kunluncontinent.screen.KunlunGuiHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Collections;
import com.TovidY.kunluncontinent.screen.attribute.AttributeTabBar;
import com.TovidY.kunluncontinent.screen.attribute.AttributeTabs;

/**
 * 神考 / 神祇面板。
 *
 * <p>同一块面板按状态分两种形态：</p>
 * <ul>
 *   <li><b>神考中</b>（{@code !isGod}）：显示当前神位、考核阶段、任务目标、奖励。</li>
 *   <li><b>已成神</b>（{@code isGod}）：变成<b>神祇面板</b> —— 不显示考核内容，
 *       改为展示「当前神位 / 称谓 / 被动增幅」，并在角落放「进入神界」按钮。</li>
 * </ul>
 *
 * <p>⚠️ 面板<b>没有任何物品栏槽位</b>（见 {@code ShenkaoMenu}）。</p>
 */
public class ShenkaoScreen extends KunlunContainerScreen<ShenkaoMenu> implements AttributeTabBar.Host {

    public ShenkaoScreen(ShenkaoMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        this.imageWidth = 330;
        this.imageHeight = 190;

        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    protected void init() {
        this.imageWidth = 330;
        this.imageHeight = 190;
        super.init();

        // 顶部页签：全部由注册表统一生成（新增面板只需在 AttributeTabs 注册一行）
        AttributeTabBar.buildTabs(this, AttributeTabs.PAGE_SHENKAO);

        int top = this.topPos;

        // 未封神：才需要「进度检查」按钮
        if (!GodClientData.isGod) {
            // 【孤竹神】第九考是事件考（幽冥登天）：按钮改作「开启试炼考核」，点一下才开始判定
            boolean loneBambooTrial = com.TovidY.kunluncontinent.godclass.LoneBambooGodPath.GOD_ID
                    .equals(GodClientData.godId) && GodClientData.currentStage == 9;
            this.addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, this.leftPos + this.imageWidth - 95, top + 12, 85, 18,
                    Component.literal(loneBambooTrial ? "§2开启试炼考核" : "进度检查"),
                    b -> NetworkHandler.INSTANCE.sendToServer(new C2SCheckTaskPacket()),
                    () -> Collections.singletonList(Component.literal(loneBambooTrial
                            ? "§7在 §eY ≤ -60 §7处点击开始幽冥登天\n§7中途禁止飞行、禁止落地"
                            : "点击检查并提交神考进度"))
            ));
        } else {
            // ⭐ 神祇面板：右下角一个按钮，按当前维度自动切换「进入/离开神界」（省面板空间）
            boolean inCelestial = isInCelestial();
            this.addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, this.leftPos + this.imageWidth - 95, top + this.imageHeight - 28, 80, 18,
                    Component.literal(inCelestial ? "§6离开神界" : "§b进入神界"),
                    b -> NetworkHandler.INSTANCE.sendToServer(new C2SEnterCelestial()),
                    () -> Collections.singletonList(Component.literal(inCelestial
                            ? "§7离开神界，返回主世界\n§7有主世界重生点 → 回那里\n§7没有 → 回世界出生点"
                            : "§7进入神界\n§7有神界重生点 → 回床边\n§7没有 → 寻一处露天陆地"))
            ));
        }

        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    /**
     * 客户端当前是否在神界维度 —— <b>只用于按钮文字 / tooltip</b>。
     *
     * <p>真正的进/出判定在服务端 {@code CelestialTeleport#toggle} 里做（以服务端维度为准），
     * 这里只影响玩家看到的提示文案。</p>
     */
    private static boolean isInCelestial() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        return mc.level != null && mc.level.dimension()
                == com.TovidY.kunluncontinent.worldgen.ModDimensions.CELESTIAL_REALM_LEVEL_KEY;
    }

    @Override
    protected void renderPanel(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.renderPanel(guiGraphics, mouseX, mouseY, partialTick);

        this.renderTooltip(guiGraphics, mouseX, mouseY);

        int textLeft = this.leftPos + 15;
        int top = this.topPos;

        if (GodClientData.isGod) {
            renderGodPanel(guiGraphics, textLeft, top);
        } else {
            renderExamPanel(guiGraphics, textLeft, top);
        }
    }

    // ==================== 神考中 ====================

    private void renderExamPanel(GuiGraphics g, int textLeft, int top) {
        int maxWidth = textMaxWidth();
        int bottom = top + this.imageHeight - 6;

        String titleStr = "当前神位: §c" + (GodClientData.godName.isEmpty() ? "无" : GodClientData.godName);
        String stageStr = "考核阶段: 第 " + GodClientData.currentStage + " 考";
        g.drawString(this.font, titleStr, textLeft, top + 14, 0xFFFFFF, true);
        g.drawString(this.font, stageStr, textLeft, top + 28, 0x55FF55, true);

        g.fill(this.leftPos + 10, top + 40, this.leftPos + this.imageWidth - 10, top + 41, 0xFF8A6D3B);

        // 考核目标：按面板宽度自动换行（孤竹第九考那种长句子不会再顶出屏幕）
        int y = top + 48;
        String rawContent = GodClientData.currentDesc.replace("\n", "");
        y = drawWrapped(g, "§e考核目标: §f" + rawContent, textLeft, y, maxWidth, 11, bottom);

        y += 2;
        y = drawWrapped(g, "当前进度: §e" + GodClientData.taskProgress
                + " §f/ §a" + GodClientData.requiredCount, textLeft, y, maxWidth, 11, bottom);

        y += 6;
        if (y > bottom) {
            return;
        }
        g.drawString(this.font, "§6考核奖励:", textLeft, y, 0xFFFFFF, true);
        y += 14;

        String rText = GodClientData.rewardDesc;
        if (rText != null && !rText.isEmpty()) {
            for (String line : rText.split("\n")) {
                if (line.isEmpty()) {
                    continue;
                }
                if (y > bottom) {
                    break;
                }
                y = drawWrapped(g, line, textLeft, y, maxWidth, 11, bottom);
            }
        }
    }

    // ==================== 自动换行 ====================

    /** 文本可用宽度：左右各留 15 像素（面板宽 330 → 300）。 */
    private int textMaxWidth() {
        return this.imageWidth - 30;
    }

    /**
     * 按<b>像素宽度</b>自动换行，返回下一行的 y。
     *
     * <p>为什么不用 {@code Font#split}：那条路返回 {@code FormattedText}，
     * 再取字符串时颜色码会丢；而考核文案是靠 {@code §x} 上色的。</p>
     *
     * <p>规则：逐字符累加宽度，超宽就断行；断行后<b>沿用当前颜色码</b>（否则下一行会变回白色）；
     * {@code §} 与其后的字符作为一个整体处理，绝不从中间切开。</p>
     *
     * @param bottomLimit 超过这个 y 就不再绘制（防止文案把面板撑爆）
     */
    private int drawWrapped(GuiGraphics g, String text, int x, int y, int maxWidth,
                           int lineHeight, int bottomLimit) {
        for (String line : wrapText(text, maxWidth)) {
            if (y + lineHeight > bottomLimit) {
                break;
            }
            g.drawString(this.font, line, x, y, 0xFFFFFF, true);
            y += lineHeight;
        }
        return y;
    }

    /** 换行核心：保留 {@code §} 颜色码，按像素宽度切分。 */
    private java.util.List<String> wrapText(String text, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        StringBuilder line = new StringBuilder();
        String currentColor = "";
        int lineWidth = 0;
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            // 颜色码整体消费
            if (c == '§' && i + 1 < text.length()) {
                currentColor = text.substring(i, i + 2);
                line.append(currentColor);
                i += 2;
                continue;
            }
            int charWidth = this.font.width(String.valueOf(c));
            if (lineWidth + charWidth > maxWidth && lineWidth > 0) {
                lines.add(line.toString());
                line.setLength(0);
                // 换行后补回当前颜色，避免下一行变白
                if (!currentColor.isEmpty()) {
                    line.append(currentColor);
                }
                lineWidth = 0;
            }
            line.append(c);
            lineWidth += charWidth;
            i++;
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    // ==================== 神祇面板 ====================

    /**
     * 神祇面板：神位 + 称谓（占位）+ 被动增幅。
     *
     * <p>⭐ 被动增幅从 {@link GodBuffs#ALL_PASSIVES} 里按神位 id 查，
     * <b>新增神位被动这里自动多一行，不用改这个方法</b>。</p>
     */
    private void renderGodPanel(GuiGraphics g, int textLeft, int top) {
        int y = top + 14;

        // ① 当前神位
        String godName = GodClientData.godName.isEmpty() ? "无" : GodClientData.godName;
        g.drawString(this.font, "§6当前神位: §e" + godName, textLeft, y, 0xFFFFFF, true);
        y += 14;

        int level = ModAttributeAPI.getDengji(net.minecraft.client.Minecraft.getInstance().player);
        GodRank rank = GodRank.of(level);
        String rankStr = rank == null
                ? "§7— —（未达 " + GodRank.MIN_LEVEL + " 级）"
                : rank.display() + " §7(Lv." + level + ")";
        g.drawString(this.font, "§6称谓: " + rankStr, textLeft, y, 0xFFFFFF, true);
        y += 16;

        g.fill(this.leftPos + 10, y, this.leftPos + this.imageWidth - 10, y + 1, 0xFF8A6D3B);
        y += 8;

        g.drawString(this.font, "§d◆ 被动增幅", textLeft, y, 0xFFFFFF, true);
        y += 12;

        GodBuff buff = GodBuffs.of(GodClientData.godId);
        if (buff == null) {
            g.drawString(this.font, "§8（该神位暂无被动）", textLeft, y, 0xFFFFFF, true);
        } else {
            // 被动说明也可能很长（孤竹那条就一长句），同样按面板宽度自动换行
            drawWrapped(g, buff.toLine().getString(), textLeft, y, textMaxWidth(), 11,
                    top + this.imageHeight - 6);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
    }

    @Override
    protected void renderBg(GuiGraphics gui, float pPartialTick, int pMouseX, int pMouseY) {
        // 统一背景
        KunlunGuiHelper.renderKunlunBackground(gui, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);

        // 槽位衬底：神考/神祇面板**没有槽位**，所以这里什么都不画。
        // （保留原遍历会有 NPE 风险 —— menu.slots 为空列表时无需处理）
    }

    // ==================== AttributeTabBar.Host 实现 ====================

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

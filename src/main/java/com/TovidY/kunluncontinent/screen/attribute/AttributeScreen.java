package com.TovidY.kunluncontinent.screen.attribute;

import com.TovidY.kunluncontinent.screen.KunlunContainerScreen;
import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.screen.KunlunGuiHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;


import static net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse;

//属性面板渲染
public class AttributeScreen extends KunlunContainerScreen<AttributeMenu> implements AttributeTabBar.Host {

    private float xMouse;
    private float yMouse;

    public AttributeScreen(AttributeMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        this.imageWidth = 330;
        this.imageHeight = 190;
    }

    @Override
    protected void init() {
        super.init();

        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;

        // 顶部页签：全部由注册表统一生成（新增面板只需在 AttributeTabs 注册一行）
        AttributeTabBar.buildTabs(this, AttributeTabs.PAGE_ATTRIBUTE);
        AttributeTabBar.buildConfigButton(this);
    }

    // ==================== AttributeTabBar.Host 实现（暴露 protected 成员给工具类） ====================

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

    @Override
    protected void renderPanel(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.renderPanel(guiGraphics, mouseX, mouseY, partialTicks);

        this.xMouse = (float) mouseX;
        this.yMouse = (float) mouseY;

        for (var child : this.children()) {
            if (child instanceof KunlunGuiHelper.HandDrawnButton btn) {
                btn.renderTooltip(guiGraphics, mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {

        KunlunGuiHelper.renderKunlunBackground(gui, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);

        gui.drawString(this.font, "§6属性面板", this.leftPos + 12, this.topPos + 10, 0xFFFFFF, true);
        gui.fill(this.leftPos + 10, this.topPos + 22, this.leftPos + this.imageWidth - 10, this.topPos + 23, 0xFF8A6D3B);

        Player player = this.minecraft.player;
        if (player == null) return;

        renderFormattedAttributes(gui, player);

        int entityX = this.leftPos + 260;
        int entityY = this.topPos + 115;

        gui.fill(entityX - 35, entityY - 80, entityX + 35, entityY + 10, 0x40000000);
        gui.renderOutline(entityX - 35, entityY - 80, 70, 90, 0xFF4A5568);

        renderEntityInInventoryFollowsMouse(gui, entityX, entityY, 32, (float) entityX - this.xMouse, (float) entityY - this.yMouse, player);
    }

    private void renderFormattedAttributes(GuiGraphics gui, Player player) {
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(attributes -> {

            // 显示完整数值还是缩写，由配置面板的「数值显示模式」+ 是否按住 Shift 共同决定：
            //   · 默认模式：缩写为主，按住 Shift 看完整
            //   · 反转模式：完整为主，按住 Shift 看缩写
            boolean showFull = KunlunGuiHelper.shouldShowFullNumbers();

            int topStartY = this.topPos + 28;
            int topX = this.leftPos + 12;
            int topWidth = 195;
            int topRowHeight = 13;

            String hpStr = showFull
                    ? String.format("%,d / %,d", (long) player.getHealth(), (long) player.getMaxHealth())
                    : KunlunGuiHelper.formatLargeNumber(player.getHealth()) + " / " + KunlunGuiHelper.formatLargeNumber(player.getMaxHealth());

            float maxMpVal = ModAttributeAPI.getMaxjingshenli(player);
            String mpStr = showFull
                    ? String.format("%,d / %,d", (long) attributes.getJingshenli(), (long) maxMpVal)
                    : KunlunGuiHelper.formatLargeNumber(attributes.getJingshenli()) + " / " + KunlunGuiHelper.formatLargeNumber(maxMpVal);

            String expStr = showFull
                    ? String.format("%,d / %,d", (long) attributes.getJingyan(), (long) attributes.getMaxjingyan())
                    : KunlunGuiHelper.formatLargeNumber(attributes.getJingyan()) + " / " + KunlunGuiHelper.formatLargeNumber(attributes.getMaxjingyan());

            gui.drawString(this.font, "§c生命", topX, topStartY, 0xFFFFFF, false);
            gui.drawString(this.font, "§f" + hpStr, topX + topWidth - this.font.width(hpStr), topStartY, 0xFFFFFF, false);

            gui.drawString(this.font, "§b精神", topX, topStartY + topRowHeight, 0xFFFFFF, false);
            gui.drawString(this.font, "§f" + mpStr, topX + topWidth - this.font.width(mpStr), topStartY + topRowHeight, 0xFFFFFF, false);

            gui.drawString(this.font, "§a经验", topX, topStartY + topRowHeight * 2, 0xFFFFFF, false);
            gui.drawString(this.font, "§f" + expStr, topX + topWidth - this.font.width(expStr), topStartY + topRowHeight * 2, 0xFFFFFF, false);

            int lineY = topStartY + topRowHeight * 3 + 2;
            gui.fill(topX, lineY, topX + topWidth, lineY + 1, 0x40FFFFFF);

            int gridStartY = lineY + 6;
            int col1X = topX;
            int col2X = topX + 102;
            int labelWidth = 42;
            int gridRowHeight = 12;

            AttributeEntry[] col1Entries = new AttributeEntry[]{
                    new AttributeEntry("等级", attributes.getDengji()),
                    new AttributeEntry("攻击力", ModAttributeAPI.getGongji(player)),
                    new AttributeEntry("防御力", ModAttributeAPI.getFangyu(player)),
                    new AttributeEntry("暴击率", String.format("%.1f%%", ModAttributeAPI.getBaojilv(player))),
                    new AttributeEntry("暴击伤害", String.format("%.1f%%", ModAttributeAPI.getBaojishanghai(player))),
                    new AttributeEntry("生命恢复", ModAttributeAPI.getShengminghuifu(player))
            };

            java.util.List<AttributeEntry> col2 = new java.util.ArrayList<>(java.util.List.of(
                    new AttributeEntry("吸血", ModAttributeAPI.getXixue(player)),
                    new AttributeEntry("闪避", ModAttributeAPI.getShanbi(player)),
                    new AttributeEntry("命中", ModAttributeAPI.getMingzhong(player)),
                    new AttributeEntry("物穿", ModAttributeAPI.getWuchuan(player)),
                    new AttributeEntry("抗暴", ModAttributeAPI.getKangbao(player))
            ));
            // 彩蛋神位：选了「我独自成神」才显示这两行（信仰之力 + 目标经验值）
            if (attributes.getEggGodChoice() == com.TovidY.kunluncontinent.godclass.egg.EggGodPath.CHOICE_SELF
                    && !attributes.isGod()) {
                col2.add(new AttributeEntry("信仰之力",
                        String.format("%,.0f", attributes.getFaithPower())));
                col2.add(new AttributeEntry("目标经验",
                        String.format("%,.0f", attributes.getEggGodTargetExp())));
            }
            AttributeEntry[] col2Entries = col2.toArray(new AttributeEntry[0]);

            // 渲染左列
            for (int i = 0; i < col1Entries.length; i++) {
                int y = gridStartY + i * gridRowHeight;
                gui.drawString(this.font, "§7" + col1Entries[i].label, col1X, y, 0xFFFFFF, false);
                gui.drawString(this.font, "§e" + col1Entries[i].getValue(showFull), col1X + labelWidth, y, 0xFFFFFF, false);
            }

            // 渲染右列
            for (int i = 0; i < col2Entries.length; i++) {
                int y = gridStartY + i * gridRowHeight;
                gui.drawString(this.font, "§7" + col2Entries[i].label, col2X, y, 0xFFFFFF, false);
                gui.drawString(this.font, "§e" + col2Entries[i].getValue(showFull), col2X + labelWidth, y, 0xFFFFFF, false);
            }

            int maxRows = Math.max(col1Entries.length, col2Entries.length);
            int hintY = gridStartY + (maxRows * gridRowHeight) + 4;
            // 提示文案要跟着模式走：默认模式按 Shift 看完整，反转模式按 Shift 看缩写
            Component hintText = KunlunGuiHelper.isNumberModeInverted()
                    ? Component.translatable("gui.kunluncontinent.shift_hint_compact")
                    : Component.translatable("gui.kunluncontinent.shift_hint");

            // 按住 Shift 时高亮提示文本（两种模式下 Shift 都会改变显示口径）
            boolean shiftHeld = hasShiftDown();
            int hintColor = shiftHeld ? 0xFFFFAA00 : 0x88AAAAAA;
            gui.drawString(this.font, hintText, topX, hintY, hintColor, false);

            // 右下角基础信息
            int infoX = this.leftPos + 215;
            int infoY = this.topPos + 135;
            int infoW = 105;
            int infoH = 48;

            gui.fill(infoX, infoY, infoX + infoW, infoY + infoH, 0x40000000);
            gui.renderOutline(infoX, infoY, infoW, infoH, 0xFF8A6D3B);

            int xiulianTime = attributes.getXiulianTime();
            String timeText = "§7修炼时间: §a" + (xiulianTime / 60) + "分" + (xiulianTime % 60) + "秒";
            gui.drawString(this.font, timeText, infoX + 4, infoY + 5, 0xFFFFFF, true);

            String tianfuText = "§7天赋等级: §b" + attributes.getXiantianTalent() + " 级";
            gui.drawString(this.font, tianfuText, infoX + 4, infoY + 18, 0xFFFFFF, true);

            float baseRate = attributes.getTupochenggonglv();
            float levelPenalty = attributes.getDengji() * 0.5f;
            float finalDisplayRate = Math.max(5.0f, baseRate - levelPenalty);
            String rateColor = finalDisplayRate <= 5.0f ? "§c" : "§a";
            String rateText = "§7突破概率: " + rateColor + String.format("%.1f%%", finalDisplayRate);
            gui.drawString(this.font, rateText, infoX + 4, infoY + 31, 0xFFFFFF, true);
        });
    }

    // 内部类修改：支持双模数值存储与响应
    private static class AttributeEntry {
        final String label;
        final String rawStringValue;
        final double doubleValue;
        final boolean isNumeric;

        AttributeEntry(String label, String stringValue) {
            this.label = label;
            this.rawStringValue = stringValue;
            this.doubleValue = 0;
            this.isNumeric = false;
        }

        AttributeEntry(String label, double doubleValue) {
            this.label = label;
            this.rawStringValue = null;
            this.doubleValue = doubleValue;
            this.isNumeric = true;
        }

        /**
         * @param showFull {@code true} = 完整数值（千分位）；{@code false} = 缩写（1.2M / 5.3B）。
         *                 这个值已经由 {@link KunlunGuiHelper#shouldShowFullNumbers()} 把
         *                 「配置面板的显示模式」和「是否按住 Shift」合并算好了，本类不再自己判断。
         */
        String getValue(boolean showFull) {
            if (!isNumeric) {
                return rawStringValue;
            }
            if (showFull) {
                if (doubleValue == (long) doubleValue) {
                    return String.format("%,d", (long) doubleValue); // 完整数值：千分位整数
                }
                return String.format("%,.1f", doubleValue); // 小数格式
            }
            return KunlunGuiHelper.formatLargeNumber(doubleValue); // 缩写格式 (1.2M, 5.3B 等)
        }
    }
}
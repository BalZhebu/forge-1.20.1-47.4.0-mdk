package com.TovidY.kunluncontinent.screen.attribute.skill;

import com.TovidY.kunluncontinent.screen.KunlunScreenBase;
import com.TovidY.kunluncontinent.Init.KeyMappingInit;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.FlySpeedTuning;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.event.client.SkillTargetingClient;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SkillWheelScreen extends KunlunScreenBase {
    private final PlayerAttributeCapability cap;
    private int hoveredSlot = -1;

    private int bindingIndex = -1;
    private boolean isLocked = false;

    private static final int LEFT_PANEL_WIDTH = 130;
    private static final int LEFT_PANEL_HEIGHT = 200;
    private static final int ITEM_HEIGHT = 18;

    // ── 飞行速度档位按钮（左侧面板底部空白区）──
    /** 飞行区标题的基线 Y（相对 panelY）。 */
    private static final int FLY_TITLE_DY = 172;
    /** −/+ 按钮的顶边 Y（相对 panelY）与高度。 */
    private static final int FLY_BTN_DY = 182;
    private static final int FLY_BTN_SIZE = 14;
    /** −/+ 按钮宽度。 */
    private static final int FLY_BTN_W = 20;

    /**
     * 布局设计基准：左侧按键面板（中心左移 250）+ 右侧技能详情（中心右移 270），
     * 总宽约 525、总高约 222 —— 取 560×260 留出边距。
     */
    private static final int DESIGN_WIDTH = 560;
    private static final int DESIGN_HEIGHT = 260;

    public SkillWheelScreen(PlayerAttributeCapability cap) {
        super(Component.literal("Skill Wheel"), DESIGN_WIDTH, DESIGN_HEIGHT);
        this.cap = cap;
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null) {
            this.minecraft.mouseHandler.releaseMouse();
        }
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.mouseHandler.isMouseGrabbed()) {
            this.minecraft.mouseHandler.releaseMouse();
        }

        // 整屏暗化由基类在缩放外画（见 KunlunScreenBase#renderBackdrop）

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        if (cap == null) return;
        String currentWuhun = cap.getWuhunName();
        if (currentWuhun == null) return;
        BaseSkillItem[] skills = cap.getWuhunSkillsMap().get(currentWuhun);
        if (skills == null) {
            skills = new BaseSkillItem[0];
        }

        drawLeftKeybindPanel(graphics, mouseX, mouseY, centerX, centerY);

        this.hoveredSlot = -1;
        for (int i = 0; i < 9; i++) {
            float startAngle = i * 40.0f + 2.0f;
            float endAngle = (i + 1) * 40.0f - 2.0f;
            boolean isHovered = isMouseInSector(mouseX, mouseY, centerX, centerY, i);
            if (isHovered) this.hoveredSlot = i;
            int color = isHovered ? 0xAAFFFFFF : 0x66333333;
            drawSector(graphics, centerX, centerY, 60, 100, startAngle, endAngle, color);
            double iconAngle = Math.toRadians(i * 40 - 70);
            int iconX = (int) (centerX + Math.cos(iconAngle) * 80) - 8;
            int iconY = (int) (centerY + Math.sin(iconAngle) * 80) - 8;

            if (i < skills.length && skills[i] != null) {
                ItemStack stack = new ItemStack(skills[i]);
                float scale = 2.5f;
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                graphics.pose().pushPose();
                graphics.pose().translate(iconX + 8, iconY + 8, 100);
                graphics.pose().scale(scale, scale, 1.0f);
                graphics.pose().translate(-8, -8, 0);
                graphics.renderItem(stack, 0, 0);
                graphics.renderItemDecorations(this.font, stack, 0, 0);
                graphics.pose().popPose();
            }
        }

        // ── 「技能编辑」按钮（轮盘正下方，点击进入调参面板）──
        int editW = 92;
        int editH = 16;
        int editX = centerX - editW / 2;
        int editY = centerY + 104;
        boolean editHover = mouseX >= editX && mouseX <= editX + editW
                && mouseY >= editY && mouseY <= editY + editH;
        graphics.fill(editX, editY, editX + editW, editY + editH, editHover ? 0xC06B4A2A : 0x80202020);
        graphics.renderOutline(editX, editY, editW, editH, 0xFF8A6D3B);
        // 七宝琉璃塔时这个位置的入口换成「常增幅名单」专属面板
        boolean qibaoActive = com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname.qibaoliulita
                .equals(cap.getWuhunName());
        graphics.drawCenteredString(this.font, qibaoActive ? "§b常增幅名单" : "§f技能编辑",
                centerX, editY + 4, 0xFFFFFF);

        // 4. 右侧技能详情面板
        if (hoveredSlot != -1 && skills != null && hoveredSlot < skills.length && skills[hoveredSlot] != null) {
            BaseSkillItem s = skills[hoveredSlot];
            graphics.drawCenteredString(this.font, s.getName(ItemStack.EMPTY), centerX, centerY - 5, 0xFFAA00);
            int panelWidth = 145;
            int panelX = centerX + 120;
            int panelY = centerY - 60;
            float costMultiplier = 1.0f;
            List<MobAttributeCapability> rings = cap.getMonsterCapabilityLists().get(currentWuhun);
            if (rings != null && hoveredSlot < rings.size()) {
                int nx = (int) rings.get(hoveredSlot).getNianxian();
                costMultiplier = s.getCostMultiplier(nx);
            }
            graphics.fill(panelX - 5, panelY - 5, panelX + panelWidth + 5, panelY + 120, 0xAA000000);
            graphics.renderOutline(panelX - 5, panelY - 5, panelWidth + 10, 125, 0xFFD4AF37);
            int currentY = panelY;
            graphics.drawString(this.font, s.getName(ItemStack.EMPTY), panelX, currentY, 0xFFAA00);
            currentY += 15;
            String typeTag = s.getCastTime() <= 0 ? "§a[瞬发]" : "§e[吟唱: " + (s.getCastTime()/20.0f) + "s]";
            graphics.drawString(this.font, typeTag, panelX, currentY, 0xFFFFFF);
            currentY += 15;
            Component dynamicDesc = s.getDynamicDescription(this.minecraft.player, costMultiplier);
            var lines = this.font.split(dynamicDesc, panelWidth);
            for (var line : lines) {
                graphics.drawString(this.font, line, panelX, currentY, 0xAAAAAA);
                currentY += 10;
            }
            if (rings != null && hoveredSlot < rings.size()) {
                long nianxian = rings.get(hoveredSlot).getNianxian();
                int nxColor = 0xFFFFFF;
                currentY += 7;
                graphics.drawString(this.font, "§7魂技年限: " + String.format("%,d", nianxian) + "年", panelX, currentY, nxColor);
            }
            currentY += 15;
            // 冷却按 1 位小数显示：常规魂技是整秒（3 秒），特殊魂技可能是 0.5 秒 ——
            // 用整数除法会把 0.5 秒显示成「0秒」
            float cooldownSeconds = s.getCooldownTicks() / 20.0f;
            String cooldownText = (cooldownSeconds == Math.round(cooldownSeconds))
                    ? String.valueOf((int) cooldownSeconds)
                    : String.format("%.1f", cooldownSeconds);
            graphics.drawString(this.font, "§b魂技冷却: " + cooldownText + "秒", panelX, currentY, 0x55FFFF);
        } else {
            graphics.drawCenteredString(this.font, "§7选择魂技", centerX, centerY - 5, 0xFFFFFF);
        }
    }

    private void drawLeftKeybindPanel(GuiGraphics graphics, int mouseX, int mouseY, int centerX, int centerY) {
        int panelX = centerX - 120 - LEFT_PANEL_WIDTH;

        int panelY = centerY - (LEFT_PANEL_HEIGHT / 2) + 20;

        graphics.fill(panelX - 5, panelY - 22, panelX + LEFT_PANEL_WIDTH + 5, panelY + LEFT_PANEL_HEIGHT, 0xAA000000);
        graphics.renderOutline(panelX - 5, panelY - 22, LEFT_PANEL_WIDTH + 10, LEFT_PANEL_HEIGHT + 22, 0xFFD4AF37);

        // 先算出「哪些槽位共用了同一个物理键」。
        // 共用的那几行一次按下就会一起触发 —— 服务端会走「一键释放」：
        // 逐个、按序、跨 tick 释放，并在最后给一条汇总提示（见 SkillBatchRelease）。
        Map<Integer, List<Integer>> slotsByKey = new LinkedHashMap<>();
        for (int i = 0; i < 9; i++) {
            KeyMapping km = KeyMappingInit.SKILL_KEYS[i];
            if (km.isUnbound()) {
                continue;
            }
            slotsByKey.computeIfAbsent(km.getKey().getValue(), k -> new ArrayList<>()).add(i);
        }
        boolean hasSharedKey = false;
        for (List<Integer> group : slotsByKey.values()) {
            if (group.size() > 1) {
                hasSharedKey = true;
                break;
            }
        }

        graphics.drawString(this.font, "§e快捷释放设置", panelX, panelY - 18, 0xFFFFFF);

        // 有共用键时，把副标题换成说明 —— 空间只够放这一行
        graphics.drawString(this.font,
                hasSharedKey ? "§b同键→依次释放 §7(吟唱仅1次)" : "§7(点击改键后可松开R)",
                panelX, panelY - 8, 0xAAAAAA);

        String[] numbers = {"一", "二", "三", "四", "五", "六", "七", "八", "九"};

        for (int i = 0; i < 9; i++) {
            int itemY = panelY + 10 + i * ITEM_HEIGHT;
            int btnX = panelX + 70;
            int btnW = 55;
            int btnH = 14;

            boolean isHovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= itemY && mouseY <= itemY + btnH;

            KeyMapping km = KeyMappingInit.SKILL_KEYS[i];
            boolean isShared = !km.isUnbound()
                    && slotsByKey.getOrDefault(km.getKey().getValue(), List.of()).size() > 1;

            // 共用键的行：左侧画一根青色竖条 + 名字染成青色，一眼能看出"这几行是连在一起的"
            if (isShared) {
                graphics.fill(panelX - 4, itemY + 1, panelX - 1, itemY + btnH - 1, 0xFF55DDFF);
            }
            graphics.drawString(this.font, "第" + numbers[i] + "魂技", panelX, itemY + 3,
                    isShared ? 0x55DDFF : 0xDDDDDD);

            String keyName = km.isUnbound() ? "§7未指定" : km.getTranslatedKeyMessage().getString();

            int btnColor = (bindingIndex == i) ? 0xFF55FF55 : (isHovered ? 0xAAFFFFFF : 0x66333333);
            if (bindingIndex == i) {
                keyName = "> 按任意键 <";
            }

            graphics.fill(btnX, itemY, btnX + btnW, itemY + btnH, btnColor);
            graphics.renderOutline(btnX, itemY, btnW, btnH, isShared ? 0xFF55DDFF : 0xFF888888);
            graphics.drawCenteredString(this.font, keyName, btnX + btnW / 2, itemY + 3, 0xFFFFFF);
        }

        drawFlySpeedControls(graphics, mouseX, mouseY, panelX, panelY);
    }

    /**
     * 左侧按键面板底部的飞行速度调节区。
     *
     * <p>面板高 {@link #LEFT_PANEL_HEIGHT}=200，9 行按键占到 panelY+168，
     * 所以 172~196 这段是空余的，正好放标题 + 一对按钮 + 进度条。</p>
     *
     * <p>数值全部来自 {@link FlySpeedTuning}（唯一权威表）；
     * 点击只发 {@link CPacketChangeFlySpeed}，由服务端改档并回同步。</p>
     */
    private void drawFlySpeedControls(GuiGraphics graphics, int mouseX, int mouseY, int panelX, int panelY) {
        int level = cap.getFlySpeedLevel();
        String levelName = FlySpeedTuning.levelName(level);

        // 标题行：档位名 + 速度/耗神倍率
        graphics.drawString(this.font, "§b飞行 " + levelName, panelX, panelY + FLY_TITLE_DY, 0xFFFFFF);
        graphics.drawString(this.font,
                "§7速§f×" + trim(FlySpeedTuning.speedMultiplier(level))
                        + " §7耗§f×" + trim(FlySpeedTuning.costMultiplier(level)),
                panelX + 52, panelY + FLY_TITLE_DY, 0xAAAAAA);

        int btnY = panelY + FLY_BTN_DY;
        drawFlyButton(graphics, mouseX, mouseY, panelX, btnY, "-",
                level > 0, 0xFF55FF55);
        drawFlyButton(graphics, mouseX, mouseY, panelX + LEFT_PANEL_WIDTH - FLY_BTN_W, btnY, "+",
                level < FlySpeedTuning.MAX_LEVEL, 0xFFFFAA00);

        int barX = panelX + FLY_BTN_W + 4;
        int barW = LEFT_PANEL_WIDTH - (FLY_BTN_W + 4) * 2;
        int barY = btnY + FLY_BTN_SIZE / 2 - 1;
        graphics.fill(barX, barY, barX + barW, barY + 3, 0xFF1A1A1A);
        graphics.renderOutline(barX - 1, barY - 1, barW + 2, 5, 0xFF555555);

        int segCount = FlySpeedTuning.MAX_LEVEL + 1;
        float segW = (float) barW / segCount;
        for (int i = 0; i <= level; i++) {
            int x0 = barX + Math.round(i * segW);
            int x1 = (i == segCount - 1) ? barX + barW
                    : barX + Math.round((i + 1) * segW) - 1;
            graphics.fill(x0, barY, x1, barY + 3, 0xFF55CCFF);
        }
    }

    /** 画一个 ± 小按钮；到顶/到底时置灰。 */
    private void drawFlyButton(GuiGraphics graphics, int mouseX, int mouseY, int x, int y, String label,
                               boolean enabled, int accent) {
        boolean hovered = enabled && mouseX >= x && mouseX <= x + FLY_BTN_W
                && mouseY >= y && mouseY <= y + FLY_BTN_SIZE;
        int bg = !enabled ? 0xFF3A3A3A : (hovered ? (accent & 0x00FFFFFF) | 0x99000000 : 0x66222222);
        graphics.fill(x, y, x + FLY_BTN_W, y + FLY_BTN_SIZE, bg);
        graphics.renderOutline(x, y, FLY_BTN_W, FLY_BTN_SIZE, enabled ? accent : 0xFF666666);
        graphics.drawCenteredString(this.font, label, x + FLY_BTN_W / 2, y + 3,
                enabled ? 0xFFFFFF : 0x888888);
    }

    /** 整数倍率不带小数点。 */
    private static String trim(float value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    @Override
    public boolean mouseClicked(double screenX, double screenY, int button) {
        // 面板可能被整体缩放过：先把屏幕坐标换算成"内容坐标"再做命中判断。
        // ⚠️ super 仍然要传原始的 screenX/screenY —— 基类内部还会再换算一次，
        //    这里传已经换算过的会变成"换算两次"。
        double mouseX = panelX(screenX);
        double mouseY = panelY(screenY);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // 「技能编辑」按钮（轮盘正下方）：命中优先于扇形选择
        int editBtnW = 92;
        int editBtnH = 16;
        int editBtnX = centerX - editBtnW / 2;
        int editBtnY = centerY + 104;
        if (mouseX >= editBtnX && mouseX <= editBtnX + editBtnW
                && mouseY >= editBtnY && mouseY <= editBtnY + editBtnH) {
            // 七宝琉璃塔：这个位置换成「常增幅名单」专属面板（只有开启七宝武魂时才能进）
            if (com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname.qibaoliulita
                    .equals(cap.getWuhunName())) {
                this.minecraft.setScreen(new QibaoSupportScreen(cap));
            } else {
                this.minecraft.setScreen(new SkillEditScreen(cap));
            }
            return true;
        }

        int panelX = centerX - 120 - LEFT_PANEL_WIDTH;
        int panelY = centerY - (LEFT_PANEL_HEIGHT / 2) + 20; // 匹配下移后的坐标

        // 飞行速度 −/+ 按钮（放在按键行判定之后、super 之前，坐标与 drawFlySpeedControls 一致）
        int flyBtnY = panelY + FLY_BTN_DY;
        int level = cap.getFlySpeedLevel();
        if (flyBtnY <= mouseY && mouseY <= flyBtnY + FLY_BTN_SIZE) {
            int minusX = panelX;
            int plusX = panelX + LEFT_PANEL_WIDTH - FLY_BTN_W;
            if (mouseX >= minusX && mouseX <= minusX + FLY_BTN_W && level > 0) {
                NetworkHandler.sendToServer(new CPacketChangeFlySpeed(-1));
                return true;
            }
            if (mouseX >= plusX && mouseX <= plusX + FLY_BTN_W && level < FlySpeedTuning.MAX_LEVEL) {
                NetworkHandler.sendToServer(new CPacketChangeFlySpeed(+1));
                return true;
            }
        }

        for (int i = 0; i < 9; i++) {
            int itemY = panelY + 10 + i * ITEM_HEIGHT;
            int btnX = panelX + 70;
            int btnW = 55;
            int btnH = 14;

            if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= itemY && mouseY <= itemY + btnH) {
                this.bindingIndex = i;
                this.isLocked = true;
                return true;
            }
        }
        return super.mouseClicked(screenX, screenY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingIndex != -1) {
            int wheelKeyCode = KeyMappingInit.SKILL_WHEEL.getKey().getValue();

            if (keyCode == wheelKeyCode) {
                return true;
            }

            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                KeyMappingInit.SKILL_KEYS[bindingIndex].setKey(InputConstants.UNKNOWN);
            } else {
                InputConstants.Key newKey = InputConstants.Type.KEYSYM.getOrCreate(keyCode);
                KeyMappingInit.SKILL_KEYS[bindingIndex].setKey(newKey);
            }

            KeyMapping.resetMapping();
            bindingIndex = -1;
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void tick() {
        super.tick();

        if (isLocked) {
            return;
        }

        int rKeyCode = KeyMappingInit.SKILL_WHEEL.getKey().getValue();
        long windowHandle = Minecraft.getInstance().getWindow().getWindow();
        if (GLFW.glfwGetKey(windowHandle, rKeyCode) == GLFW.GLFW_RELEASE) {
            this.onClose();
        }
    }

    @Override
    public void onClose() {
        if (hoveredSlot != -1) {
            // 客户端同步镜像选中槽位（单体魂技锁定释放靠客户端这份表判断）
            SkillTargetingClient.mirrorWheelSelection(Minecraft.getInstance(), hoveredSlot);
            NetworkHandler.INSTANCE.sendToServer(new CPacketSelectSkill(hoveredSlot));
        }
        super.onClose();
    }

    private boolean isMouseInSector(int mx, int my, int cx, int cy, int slotIndex) {
        double dist = Math.sqrt(Math.pow(mx - cx, 2) + Math.pow(my - cy, 2));
        if (dist < 30 || dist > 110) return false;
        double angle = Math.toDegrees(Math.atan2(my - cy, mx - cx)) + 90;
        if (angle < 0) angle += 360;
        return (int)(angle / 40) == slotIndex;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void drawSector(GuiGraphics graphics, float cx, float cy, float innerR, float outerR, float startAngle, float endAngle, int color) {
        float alpha = (float) (color >> 24 & 255) / 255.0F;
        float red = (float) (color >> 16 & 255) / 255.0F;
        float green = (float) (color >> 8 & 255) / 255.0F;
        float blue = (float) (color & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (float i = startAngle; i <= endAngle; i += 2) {
            float rad = (float) Math.toRadians(i - 90);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            bufferbuilder.vertex(cx + cos * outerR, cy + sin * outerR, 0).color(red, green, blue, alpha).endVertex();
            bufferbuilder.vertex(cx + cos * innerR, cy + sin * innerR, 0).color(red, green, blue, alpha).endVertex();
        }

        BufferUploader.drawWithShader(bufferbuilder.end());
        RenderSystem.disableBlend();
    }
}
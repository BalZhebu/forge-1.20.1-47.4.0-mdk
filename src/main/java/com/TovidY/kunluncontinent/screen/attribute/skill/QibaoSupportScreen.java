package com.TovidY.kunluncontinent.screen.attribute.skill;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSupport;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.CPacketQibaoPanel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

/**
 * 七宝琉璃塔专属面板（技能轮盘 →「技能编辑」位置入口，<b>只有开启七宝武魂时才能打开</b>）。
 *
 * <p>与阵营面板同一套思路但功能少很多，只做一件事：维护<b>常增幅白名单</b>。</p>
 * <ul>
 *   <li>顶部实时显示：可常增幅名额（已用 / 上限）、常增幅范围；</li>
 *   <li>名单列表：左键点击一行 = 移出名单（服务端包）；</li>
 *   <li>底部按钮：领取「七宝白名单木棍」（右键玩家加入名单、潜行右键移出）。</li>
 * </ul>
 * <p>名单数据来自客户端 capability（随属性包同步），所有改动都走服务端包。</p>
 */
public class QibaoSupportScreen extends Screen {

    private static final int PANEL_W = 260;
    private static final int PANEL_H = 200;
    private static final int ROW_H = 16;
    private static final int MAX_ROWS = 8;

    private final PlayerAttributeCapability cap;
    private int panelX;
    private int panelY;

    public QibaoSupportScreen(PlayerAttributeCapability cap) {
        super(Component.literal("七宝琉璃塔·常增幅"));
        this.cap = cap;
    }

    @Override
    protected void init() {
        this.panelX = (this.width - PANEL_W) / 2;
        this.panelY = (this.height - PANEL_H) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        g.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xD0101620);
        g.renderOutline(panelX, panelY, PANEL_W, PANEL_H, 0xFF5FA8E8);

        int centerX = panelX + PANEL_W / 2;
        g.drawCenteredString(this.font, "§b§l七宝琉璃塔 · 常增幅名单", centerX, panelY + 8, 0xFFFFFFFF);

        if (!Wuhunname.qibaoliulita.equals(cap.getWuhunName())) {
            g.drawCenteredString(this.font, "§c请先开启七宝琉璃塔武魂", centerX, panelY + 90, 0xFFFF8080);
            return;
        }

        int level = cap.getDengji();
        int capacity = QibaoSupport.capacity(level);
        int used = cap.getQibaoWhitelist().size();
        int range = (int) Math.round(QibaoSupport.range(level));

        g.drawString(this.font, "§f可常增幅名额：§e" + used + " §7/ §e" + capacity
                + " §8（自己不计入）", panelX + 12, panelY + 26, 0xFFFFFFFF, false);
        g.drawString(this.font, "§f常增幅范围：§e" + range + " §f格", panelX + 12, panelY + 40, 0xFFFFFFFF, false);
        g.drawString(this.font, "§8名单里的人/非敌对生物开着增益、在范围内且名额未满时自动吃增幅",
                panelX + 12, panelY + 54, 0xFF888888, false);

        List<UUID> list = cap.getQibaoWhitelist();
        int listTop = panelY + 68;
        if (list.isEmpty()) {
            g.drawString(this.font, "§7（名单为空 —— 先领一根白名单木棍）", panelX + 16, listTop + 4, 0xFFFFFFFF, false);
        } else {
            for (int i = 0; i < Math.min(list.size(), MAX_ROWS); i++) {
                UUID id = list.get(i);
                int rowY = listTop + i * ROW_H;
                boolean hover = mouseX >= panelX + 10 && mouseX <= panelX + PANEL_W - 10
                        && mouseY >= rowY && mouseY <= rowY + ROW_H - 2;
                if (hover) {
                    g.fill(panelX + 10, rowY, panelX + PANEL_W - 10, rowY + ROW_H - 2, 0x40304A60);
                }
                g.drawString(this.font, "§b" + (i + 1) + ". §f" + displayName(id)
                        + (hover ? "   §c§l点击移出" : ""), panelX + 16, rowY + 2, 0xFFFFFFFF, false);
            }
            if (list.size() > MAX_ROWS) {
                g.drawString(this.font, "§8…… 还有 " + (list.size() - MAX_ROWS) + " 人",
                        panelX + 16, listTop + MAX_ROWS * ROW_H + 2, 0xFF888888, false);
            }
        }

        // 底部按钮
        int btnW = 150;
        int btnH = 18;
        int btnX = centerX - btnW / 2;
        int btnY = panelY + PANEL_H - 28;
        boolean btnHover = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;
        g.fill(btnX, btnY, btnX + btnW, btnY + btnH, btnHover ? 0xC03A6B9A : 0x80304A60);
        g.renderOutline(btnX, btnY, btnW, btnH, 0xFF5FA8E8);
        g.drawCenteredString(this.font, "§f领取「白名单木棍」", centerX, btnY + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !Wuhunname.qibaoliulita.equals(cap.getWuhunName())) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int centerX = this.width / 2;

        // 底部「领取木棍」
        int btnW = 150;
        int btnH = 18;
        int btnX = centerX - btnW / 2;
        int btnY = panelY + PANEL_H - 28;
        if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
            NetworkHandler.INSTANCE.sendToServer(CPacketQibaoPanel.giveWand());
            return true;
        }

        // 点击名单行 = 移出
        List<UUID> list = cap.getQibaoWhitelist();
        int listTop = panelY + 68;
        for (int i = 0; i < Math.min(list.size(), MAX_ROWS); i++) {
            int rowY = listTop + i * ROW_H;
            if (mouseX >= panelX + 10 && mouseX <= panelX + PANEL_W - 10
                    && mouseY >= rowY && mouseY <= rowY + ROW_H - 2) {
                NetworkHandler.INSTANCE.sendToServer(CPacketQibaoPanel.remove(list.get(i)));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private String displayName(UUID id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            var player = mc.level.getPlayerByUUID(id);
            if (player != null) {
                return player.getName().getString();
            }
            for (var e : mc.level.entitiesForRendering()) {
                if (e instanceof net.minecraft.world.entity.LivingEntity living && e.getUUID().equals(id)) {
                    return living.getName().getString();
                }
            }
        }
        String s = id.toString();
        return "§8（离线）§7" + s.substring(0, 8);
    }
}

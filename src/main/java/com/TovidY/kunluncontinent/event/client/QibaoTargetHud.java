package com.TovidY.kunluncontinent.event.client;

import com.TovidY.kunluncontinent.KlMain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 七宝「临时增幅」的悬浮信息窗口：长按 V 选人时，在准心右侧显示
 * <b>目标名称 + 3 秒进度条</b>。
 *
 * <p>准心和目标在屏幕上基本重合，所以「准心右侧」≈「实体右侧」——
 * 比把实体世界坐标反投影到屏幕稳定得多（镜头晃动/贴脸时不会乱飘）。
 * 敌对目标显示红色「不可增幅」。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QibaoTargetHud {

    private static final int PANEL_W = 118;
    private static final int PANEL_H = 34;

    private QibaoTargetHud() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!QibaoTargetingClient.isAiming() || mc.player == null || mc.screen != null) {
            return;
        }
        LivingEntity target = QibaoTargetingClient.getTarget();
        if (target == null) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        int x = screenW / 2 + 24;
        int y = screenH / 2 - PANEL_H / 2;

        // 背景 + 描边
        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xB0121820);
        g.renderOutline(x, y, PANEL_W, PANEL_H, 0xFF5FA8E8);

        // 名称（过长截断）
        String name = target.getName().getString();
        if (mc.font.width(name) > PANEL_W - 12) {
            name = mc.font.plainSubstrByWidth(name, PANEL_W - 18) + "…";
        }
        g.drawString(mc.font, name, x + 6, y + 5, 0xFFD8F2FF, false);

        // 进度条
        int barX = x + 6;
        int barY = y + 19;
        int barW = PANEL_W - 12;
        int barH = 8;
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF203040);

        boolean hostile = QibaoTargetingClient.targetIsHostile();
        float progress = hostile ? 1.0F : QibaoTargetingClient.getProgress();
        int filled = (int) (barW * progress);
        int color = hostile ? 0xFFCC4444 : 0xFF4FB8FF;
        g.fill(barX, barY, barX + filled, barY + barH, color);

        if (hostile) {
            g.drawString(mc.font, "§c敌对：不可增幅", barX, y + 5, 0xFFFF8080, false);
        }
    }
}

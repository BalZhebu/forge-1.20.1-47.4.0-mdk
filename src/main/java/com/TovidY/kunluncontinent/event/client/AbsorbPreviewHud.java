package com.TovidY.kunluncontinent.event.client;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.hunhuanattributes.AbsorbAttributePreview;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerHunhuanAPI;
import com.TovidY.kunluncontinent.entity.hunhuan.HunhuanEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Objects;

/**
 * 吸收魂环时的屏幕中央「全息属性总览」。
 *
 * <p>玩家骑上魂环实体（{@link HunhuanEntity}）即进入吸收状态，这里在 HUD 层绘制一块
 * 半透明青色全息框：扫描线、流动光束、四角准星、呼吸描边，框内按当前附体武魂列出
 * 这枚魂环<b>实际会给的 11 项属性</b>（已套削弱档位与武魂配比，算法见
 * {@link AbsorbAttributePreview}）。</p>
 *
 * <p>数据全部读客户端已同步的「魂环实体 capability + 本地玩家 capability」，
 * 不需要服务端发包；下车 / 吸收完成自动淡出。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AbsorbPreviewHud {

    // ---- 全息配色（RGB，实际绘制再乘 alpha） ----
    private static final int C_CYAN = 0x66F2FF;
    private static final int C_CYAN_DEEP = 0x33B8E8;
    private static final int C_ICE = 0xEAFDFF;
    private static final int C_LABEL = 0x93D9EC;
    private static final int C_VALUE = 0xA6FFE0;
    private static final int C_GOLD = 0xFFD86B;
    private static final int C_BG_TOP = 0x0C253F;
    private static final int C_BG_BOTTOM = 0x04101D;
    private static final int C_BAR_BG = 0x0A2238;

    // ---- 运行时状态 ----
    private static int trackedRingId = -1;
    private static long trackedNianxian = -1L;
    private static long rideStartTick = 0L;
    private static String cachedWuhunName;
    private static boolean cachedFromFallback;
    private static AbsorbAttributePreview.Preview cachedPreview;
    private static float fade = 0f;
    private static float targetFade = 0f;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            reset();
            return;
        }

        boolean absorbing = mc.player.getVehicle() instanceof HunhuanEntity
                && mc.screen == null && !mc.options.hideGui;

        if (absorbing) {
            HunhuanEntity ring = (HunhuanEntity) mc.player.getVehicle();
            long nx = ring.getNianxianSync();
            if (nx <= 0) {
                MobAttributeCapability rc = ring.getCapability(MobAttributeCapabilityProvider.CAPABILITY).orElse(null);
                if (rc != null) nx = rc.getNianxian();
            }
            if (nx <= 0) nx = trackedNianxian; // 极端情况下沿用上次年限
            if (trackedRingId != ring.getId() || trackedNianxian != nx) {
                trackedRingId = ring.getId();
                trackedNianxian = nx;
                rideStartTick = mc.level.getGameTime();
                cachedPreview = null;
                cachedWuhunName = null;
            }
            rebuildIfNeeded(mc, ring, nx);
            targetFade = 1f;
        } else {
            targetFade = 0f;
        }

        fade += (targetFade - fade) * 0.28f;
        if (fade < 0.01f) {
            fade = 0f;
        }
        if (!absorbing && fade <= 0.01f) {
            trackedRingId = -1;
            cachedPreview = null;
            cachedWuhunName = null;
        }
    }

    private static void rebuildIfNeeded(Minecraft mc, HunhuanEntity ring, long nx) {
        PlayerAttributeCapability pcap = mc.player
                .getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).orElse(null);
        if (pcap == null) return;
        String wuhun = AbsorbAttributePreview.resolveActiveWuhun(pcap);
        MobAttributeCapability ringCap = ring.getCapability(MobAttributeCapabilityProvider.CAPABILITY).orElse(null);
        boolean fallback = ringCap == null
                || ringCap.getNianxian() != nx
                || ringCap.getMaxshengming() <= 0f
                || ringCap.getGongji() <= 0f
                || ringCap.getBaojilv() <= 0f;
        // 上次是用兜底数据拼的，现在真实属性包到了 → 重算一次；其余情况保持缓存不闪烁
        if (cachedPreview != null && Objects.equals(cachedWuhunName, wuhun)
                && !(cachedFromFallback && !fallback)) {
            return;
        }
        if (fallback) {
            // 属性包尚未到达客户端时的兜底：按年限现造一份近似环属性
            ringCap = new MobAttributeCapability();
            ringCap.initNianxian(nx);
        }
        cachedWuhunName = wuhun;
        cachedFromFallback = fallback;
        cachedPreview = AbsorbAttributePreview.build(ringCap, pcap);
    }

    private static void reset() {
        trackedRingId = -1;
        trackedNianxian = -1L;
        rideStartTick = 0L;
        cachedWuhunName = null;
        cachedFromFallback = false;
        cachedPreview = null;
        fade = 0f;
        targetFade = 0f;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (fade <= 0.01f || cachedPreview == null) return;
        if (mc.options.hideGui || mc.screen != null) return;

        AbsorbAttributePreview.Preview pv = cachedPreview;
        List<AbsorbAttributePreview.StatEntry> entries = pv.entries();
        if (entries == null || entries.isEmpty()) return;

        GuiGraphics gui = event.getGuiGraphics();
        Font font = mc.font;
        float partial = event.getPartialTick();

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        int w = 320;
        int rows = (entries.size() + 1) / 2;
        int rowH = 12;
        boolean hasSpirit = pv.spiritGain() > 0.001f;
        int h = 46 + rows * rowH + 6 + (hasSpirit ? 12 : 0) + 14 + 12;

        // 呼吸浮动 + 微妙闪烁
        float t = (mc.level.getGameTime() % 24000L) + partial;
        float floatY = (float) Math.sin(t * 0.07f) * 1.6f;
        float breathe = 0.88f + 0.12f * (float) Math.sin(t * 0.16f);
        float flicker = 0.96f + 0.04f * (float) Math.sin(t * 0.9f + (float) Math.sin(t * 0.23f) * 2f);
        float a = clamp01(fade * flicker);

        int x = (sw - w) / 2;
        int y = (sh - h) / 2 - 8 + (int) floatY;

        // ===== 1. 外发光 =====
        gui.fill(x - 6, y - 6, x + w + 6, y + h + 6, argb(C_CYAN_DEEP, a * 0.05f));
        gui.fill(x - 3, y - 3, x + w + 3, y + h + 3, argb(C_CYAN, a * 0.07f));
        gui.fill(x - 1, y - 1, x + w + 1, y + h + 1, argb(C_CYAN, a * 0.18f));

        // ===== 2. 主体半透明渐变底 =====
        gui.fillGradient(x, y, x + w, y + h, argb(C_BG_TOP, a * 0.86f), argb(C_BG_BOTTOM, a * 0.92f));
        // 顶部青色光晕
        gui.fillGradient(x + 1, y + 1, x + w - 1, y + 34, argb(C_CYAN, a * 0.12f), argb(C_CYAN, 0f));

        // ===== 3. 扫描线纹理 + 流动光束 =====
        gui.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        int scanColor = argb(C_CYAN, a * 0.045f);
        for (int ly = y + 2; ly < y + h - 1; ly += 4) {
            gui.fill(x + 1, ly, x + w - 1, ly + 1, scanColor);
        }
        // 垂直网格淡线
        int gridColor = argb(C_CYAN, a * 0.035f);
        for (int gx = x + 20; gx < x + w - 10; gx += 28) {
            gui.fill(gx, y + 1, gx + 1, y + h - 1, gridColor);
        }
        // 移动扫描光束
        int span = h + 26;
        float beamF = (t * 26f) % span;
        int beamY = (int) (y - 13 + beamF);
        gui.fillGradient(x + 1, beamY - 9, x + w - 1, beamY, argb(C_CYAN, 0f), argb(C_CYAN, a * 0.10f));
        gui.fill(x + 1, beamY, x + w - 1, beamY + 1, argb(C_ICE, a * 0.38f * breathe));
        gui.fillGradient(x + 1, beamY + 1, x + w - 1, beamY + 10, argb(C_CYAN, a * 0.10f), argb(C_CYAN, 0f));
        gui.disableScissor();

        // ===== 4. 全息描边 + 四角准星 =====
        int border = argb(C_CYAN, a * (0.52f + 0.22f * breathe));
        int borderHi = argb(C_ICE, a * 0.85f * breathe);
        // 四条边（1px 青色 + 内侧微弱高光）
        gui.fill(x, y, x + w, y + 1, border);
        gui.fill(x, y + h - 1, x + w, y + h, border);
        gui.fill(x, y, x + 1, y + h, border);
        gui.fill(x + w - 1, y, x + w, y + h, border);
        // 四角 L 形加粗括号
        int cLen = 16, cThick = 2;
        // 左上
        gui.fill(x - 1, y - 1, x + cLen, y + cThick - 1, borderHi);
        gui.fill(x - 1, y - 1, x + cThick - 1, y + cLen, borderHi);
        // 右上
        gui.fill(x + w - cLen, y - 1, x + w + 1, y + cThick - 1, borderHi);
        gui.fill(x + w - cThick + 1, y - 1, x + w + 1, y + cLen, borderHi);
        // 左下
        gui.fill(x - 1, y + h - cThick + 1, x + cLen, y + h + 1, borderHi);
        gui.fill(x - 1, y + h - cLen, x + cThick - 1, y + h + 1, borderHi);
        // 右下
        gui.fill(x + w - cLen, y + h - cThick + 1, x + w + 1, y + h + 1, borderHi);
        gui.fill(x + w - cThick + 1, y + h - cLen, x + w + 1, y + h + 1, borderHi);

        // ===== 5. 标题区 =====
        String title = "魂 环 吸 收 · 属 性 总 览";
        int titleW = font.width(title);
        // 标题后方的青色发光条
        gui.fill(x + 14, y + 9, x + 18, y + 20, argb(C_CYAN, a * 0.9f));
        gui.fill(x + w - 18, y + 9, x + w - 14, y + 20, argb(C_CYAN, a * 0.9f));
        drawText(gui, font, title, x + (w - titleW) / 2, y + 10, C_ICE, a);
        // 副标题：年限 + 武魂 + 神赐标记
        String yearStr = String.format("%,d", pv.nianxian()) + " 年魂环";
        String sub = yearStr + "  ·  " + (cachedWuhunName == null ? "未知武魂" : cachedWuhunName);
        if (pv.shenci()) sub += "  ·  神赐不削弱";
        drawText(gui, font, sub, x + (w - font.width(sub)) / 2, y + 22, pv.shenci() ? C_GOLD : C_CYAN, a * 0.92f);

        // 分隔线（中间亮两端淡）
        int divY = y + 36;
        gui.fillGradient(x + 12, divY, x + w / 2, divY + 1, argb(C_CYAN, 0f), argb(C_CYAN, a * 0.55f));
        gui.fillGradient(x + w / 2, divY, x + w - 12, divY + 1, argb(C_CYAN, a * 0.55f), argb(C_CYAN, 0f));
        gui.fill(x + w / 2 - 2, divY - 1, x + w / 2 + 2, divY + 2, argb(C_CYAN, a * 0.7f));

        // ===== 6. 属性两列总览 =====
        int margin = 18;
        int colGap = 14;
        int colW = (w - margin * 2 - colGap) / 2;
        int leftX = x + margin;
        int rightX = leftX + colW + colGap;
        int leftCount = (entries.size() + 1) / 2;
        int statY = y + 45;

        for (int i = 0; i < entries.size(); i++) {
            AbsorbAttributePreview.StatEntry e = entries.get(i);
            boolean leftCol = i < leftCount;
            int row = leftCol ? i : i - leftCount;
            int bx = leftCol ? leftX : rightX;
            int by = statY + row * rowH + (int) (Math.sin(t * 0.05f + i * 0.7f) * 0.6f);

            // 行首小方块（全息标点）
            gui.fill(bx, by + 3, bx + 3, by + 6, argb(C_CYAN, a * 0.85f));
            gui.fill(bx + 1, by + 4, bx + 2, by + 5, argb(C_ICE, a * 0.7f));
            String label = e.label();
            drawText(gui, font, label, bx + 7, by, C_LABEL, a * 0.95f);

            String valStr = "+" + formatValue(e.value()) + (e.percent() ? "%" : "");
            int vw = font.width(valStr);
            drawText(gui, font, valStr, bx + colW - 4 - vw, by, C_VALUE, a);
        }

        // ===== 7. 底部信息 =====
        int afterStats = statY + rows * rowH;
        int infoY = afterStats + 1;
        if (hasSpirit) {
            String spiritStr = "灵 力 回 馈  ·  最大精神力 +" + formatValue(pv.spiritGain());
            drawText(gui, font, spiritStr, x + (w - font.width(spiritStr)) / 2, infoY, C_GOLD, a * 0.96f);
            infoY += 12;
        }

        // 进度
        long elapsedTicks = mc.level.getGameTime() - rideStartTick;
        int durationSec = PlayerHunhuanAPI.getAbsorbDurationSeconds(Math.max(1L, pv.nianxian()));
        float elapsedSec = Math.max(0f, (elapsedTicks + partial) / 20f);
        float progress = clamp01(elapsedSec / Math.max(1, durationSec));
        float remain = Math.max(0f, durationSec - elapsedSec);

        int noteY = infoY + 4;
        String noteLeft = "预计获得  ·  削减档位中值估算";
        drawText(gui, font, noteLeft, x + margin, noteY, C_LABEL, a * 0.72f);
        String noteRight = String.format("%d%%  ·  剩余 %.1fs", (int) (progress * 100f), remain);
        int nrW = font.width(noteRight);
        drawText(gui, font, noteRight, x + w - margin - nrW, noteY, C_CYAN, a * 0.9f);

        // 进度条
        int barY = noteY + 11;
        int barH = 5;
        int bx1 = x + margin, bx2 = x + w - margin;
        gui.fill(bx1, barY, bx2, barY + barH, argb(C_BAR_BG, a * 0.95f));
        // 进度条外框
        gui.fill(bx1 - 1, barY - 1, bx2 + 1, barY, argb(C_CYAN, a * 0.35f));
        gui.fill(bx1 - 1, barY + barH, bx2 + 1, barY + barH + 1, argb(C_CYAN, a * 0.35f));
        gui.fill(bx1 - 1, barY, bx1, barY + barH, argb(C_CYAN, a * 0.35f));
        gui.fill(bx2, barY, bx2 + 1, barY + barH, argb(C_CYAN, a * 0.35f));
        int innerW = bx2 - bx1 - 2;
        int fillW = (int) (innerW * progress);
        if (fillW > 0) {
            // 主填充条 + 顶部高光
            gui.fill(bx1 + 1, barY + 1, bx1 + 1 + fillW, barY + barH - 1, argb(C_CYAN, a * 0.88f));
            gui.fill(bx1 + 1, barY + 1, bx1 + 1 + fillW, barY + 2, argb(C_ICE, a * 0.92f));
            // 前进端亮点
            int headX = Math.min(bx2 - 1, bx1 + 1 + fillW);
            gui.fill(headX - 1, barY, headX + 1, barY + barH, argb(C_ICE, a));
        }
        // 10% 刻度
        for (int s = 1; s < 10; s++) {
            int tx = bx1 + 1 + innerW * s / 10;
            gui.fill(tx, barY + 1, tx + 1, barY + barH - 1, argb(0x03101C, a * 0.55f));
        }
    }

    private static String formatValue(float v) {
        if (Math.abs(v - Math.round(v)) < 0.05f) {
            return String.format("%,d", Math.round(v));
        }
        return String.format("%,.1f", v);
    }

    private static void drawText(GuiGraphics gui, Font font, String text, int x, int y, int rgb, float alpha) {
        gui.drawString(font, text, x, y, argb(rgb, alpha), true);
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : Math.min(v, 1f);
    }

    private static int argb(int rgb, float alpha) {
        int a = (int) (clamp01(alpha) * 255f);
        return (a << 24) | (rgb & 0xFFFFFF);
    }
}

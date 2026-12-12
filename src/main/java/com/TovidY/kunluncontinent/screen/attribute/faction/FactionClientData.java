package com.TovidY.kunluncontinent.screen.attribute.faction;

import com.TovidY.kunluncontinent.capability.faction.FactionEntry;

import java.util.List;

/**
 * 阵营面板的客户端镜像（由 {@code S2CFactionListPacket} / {@code S2CFactionNearbyPacket} 维护）。
 *
 * <p>纯静态数据，不 import 任何客户端类；只有 {@code ClientPacketHandlers} 和
 * {@link FactionScreen} 会碰它，所以放专用服务器上也不会被加载。</p>
 *
 * <p>⚠️ 名单<b>不</b>走 capability 同步：阵营只在面板里有意义，
 * 用两个低频包比给玩家加一路常驻同步通道干净得多。</p>
 */
public final class FactionClientData {

    private static List<FactionEntry> allies = List.of();
    private static List<FactionEntry> nearby = List.of();

    /** 每次数据变化 +1，界面据此决定要不要重置滚动位置。 */
    private static long version;

    private FactionClientData() {
    }

    public static List<FactionEntry> allies() {
        return allies;
    }

    public static List<FactionEntry> nearby() {
        return nearby;
    }

    public static long version() {
        return version;
    }

    public static void setAllies(List<FactionEntry> entries) {
        allies = entries == null ? List.of() : List.copyOf(entries);
        version++;
    }

    public static void setNearby(List<FactionEntry> entries) {
        nearby = entries == null ? List.of() : List.copyOf(entries);
        version++;
    }

    /** 退出世界时清空，避免把上个世界的名单画到新世界里。 */
    public static void clear() {
        allies = List.of();
        nearby = List.of();
        version++;
    }
}

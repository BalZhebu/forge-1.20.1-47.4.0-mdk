package com.TovidY.kunluncontinent.capability.hunhuanattributes;

import com.TovidY.kunluncontinent.capability.mobattributes.HunhuanWeakener;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.QibaoliuliWuhun;

import java.util.ArrayList;
import java.util.List;

/**
 * 吸收魂环时的「属性总览」预估。
 *
 * <p>完全复用服务端吸收逻辑的同一套公式（保证面板和实际到手一致）：</p>
 * <ol>
 *   <li>{@link HunhuanWeakener#weakenExpected} —— 与 {@code weaken} 同一张档位表，
 *       但取区间中值（不掷随机，避免面板数值每帧乱跳）；神赐魂环不削弱；</li>
 *   <li>{@link WuhunAttributeProfile#apply} —— 按当前附体武魂的配比改写；</li>
 *   <li>当前附体是七宝琉璃塔时，再走 {@link QibaoliuliWuhun#applySupportWeaken}，
 *       属性保留 20%，并把折算出的最大精神力一起显示。</li>
 * </ol>
 */
public final class AbsorbAttributePreview {

    /** 一条属性展示项；percent=true 的项在 UI 里带 % 后缀（数值本身就是百分点）。 */
    public record StatEntry(String label, float value, boolean percent) {}

    /**
     * @param nianxian   魂环年限
     * @param entries    11 项属性（按面板顺序，过滤掉 0 值）
     * @param spiritGain 七宝琉璃塔吸环折算的最大精神力（没有则为 0）
     * @param shenci     是否神赐魂环（不削弱）
     */
    public record Preview(long nianxian, List<StatEntry> entries, float spiritGain, boolean shenci) {
    }

    private AbsorbAttributePreview() {
    }

    /**
     * 与 {@code PlayerHunhuanAPI#addHunhuan} 取「当前附体武魂名」的口径一致：
     * 优先 {@code hunhuankuaiguan}，越界时回落到最后一个武魂。
     */
    public static String resolveActiveWuhun(PlayerAttributeCapability playerCap) {
        if (playerCap == null) return null;
        List<String> names = playerCap.getWuhunListsname();
        if (names == null || names.isEmpty()) return null;
        int activeIndex = playerCap.getHunhuankuaiguan();
        if (activeIndex < 0 || activeIndex >= names.size()) {
            activeIndex = names.size() - 1;
        }
        return names.get(activeIndex);
    }

    public static Preview build(MobAttributeCapability ring, PlayerAttributeCapability playerCap) {
        if (ring == null || playerCap == null) return null;
        String activeName = resolveActiveWuhun(playerCap);
        if (activeName == null) return null;

        // ① 削弱（预览取档位中值）
        MobAttributeCapability preview = HunhuanWeakener.weakenExpected(ring);
        // 清掉历史配比快照，确保 WuhunAttributeProfile 以本次削弱结果为新基准
        preview.setProfileBase(null);
        preview.setProfileWuhun("");

        // ② 附体武魂配比
        WuhunAttributeProfile.apply(preview, activeName);

        // ③ 七宝琉璃塔：属性再保留 20%，折算最大精神力
        float spiritGain = 0f;
        if (QibaoliuliWuhun.isActiveWuhun(playerCap)) {
            spiritGain = QibaoliuliWuhun.applySupportWeaken(preview);
        }

        List<StatEntry> entries = new ArrayList<>();
        add(entries, "生命", preview.getMaxshengming(), false);
        add(entries, "攻击", preview.getGongji(), false);
        add(entries, "防御", preview.getFangyu(), false);
        add(entries, "命中", preview.getMingzhong(), false);
        add(entries, "闪避", preview.getShanbi(), false);
        add(entries, "暴击率", preview.getBaojilv(), true);
        add(entries, "暴击伤害", preview.getBaojishanghai(), true);
        add(entries, "抗暴", preview.getKangbao(), false);
        add(entries, "物穿", preview.getWuchuan(), false);
        add(entries, "吸血", preview.getXixue(), false);
        add(entries, "回春", preview.getShengminghuifu(), false);

        return new Preview(ring.getNianxian(), entries, spiritGain, ring.isShenci());
    }

    private static void add(List<StatEntry> list, String label, float value, boolean percent) {
        if (Math.abs(value) < 0.001f) return;
        list.add(new StatEntry(label, value, percent));
    }
}

package com.TovidY.kunluncontinent.item.baseskillist;

import java.util.HashMap;
import java.util.Map;

/**
 * 魂技的<b>默认范围</b>表（格）。
 *
 * <h3>为什么需要这张表</h3>
 * <p>「技能编辑」面板要显示「默认范围 ×倍率 = 实际范围」，但每个技能的半径是写在自己
 * {@code executeEffect} 里的常量（{@code inflate(20.0)}）。技能本身只有在<b>释放时</b>
 * 才会用到它，面板拿不到 —— 所以在这里登记一份「默认值」。</p>
 *
 * <p>⚠️ <b>改技能范围时这张表要同步改</b>：它就是面板显示与倍率换算的基准。
 * 表里没有的技能 = 没有可调范围（面板里范围滑条会置灰）。</p>
 *
 * <p>多条半径的技能（例如先减速 30 格、再造成伤害 10 格）取<b>主判定半径</b>（较大那个）。</p>
 */
public final class SkillRanges {

    /** 技能物品注册路径 → 默认半径（格）。 */
    private static final Map<String, Double> DEFAULTS = new HashMap<>();

    static {
        // ── 八荒戟 ──
        put("skill_bahuang_2", 5);
        put("skill_bahuang_5", 30);
        put("skill_bahuang_8", 50);
        put("skill_bahuang_9", 20);
        // ── 蓝银皇 ──
        put("skill_lanyinhuang_1", 6);
        put("skill_lanyinhuang_2", 7);
        put("skill_lanyinhuang_3", 20);
        put("skill_lanyinhuang_4", 25);
        put("skill_lanyinhuang_5", 12);
        put("skill_lanyinhuang_6", 8);
        // ── 裂金虎（1b~1e 是变体；1 的范围随年限浮动，这里登记 1 倍时的基准）──
        put("skill_leijinhu_1", 6);
        put("skill_leijinhu_1b", 5);
        put("skill_leijinhu_1c", 3);
        put("skill_leijinhu_1d", 3.5);
        put("skill_leijinhu_1e", 4);
        put("skill_leijinhu_2", 20);
        put("skill_leijinhu_3", 3);
        put("skill_leijinhu_4", 2);
        put("skill_leijinhu_5", 5);
        put("skill_leijinhu_9", 10);
        // ── 磐石巨猿 ──
        put("skill_panshijuyuan_1", 7);
        put("skill_panshijuyuan_1b", 3.5);
        put("skill_panshijuyuan_1c", 3);
        put("skill_panshijuyuan_1d", 3.5);
        put("skill_panshijuyuan_3", 10);
        // ── 破魂枪 ──
        put("skill_pohun_3", 3.5);
        put("skill_pohun_9", 1.5);
        // ── 七杀剑 ──
        put("skill_qishajian_2", 5);
        put("skill_qishajian_4", 6);
        put("skill_qishajian_5", 8);
        put("skill_qishajian_8", 30);
        put("skill_qishajian_9", 80);
        // ── 天使 ──
        put("skill_tianshi_6", 30);
    }

    private SkillRanges() {
    }

    private static void put(String id, double range) {
        DEFAULTS.put(id, range);
    }

    /** 这个技能有没有可调范围。 */
    public static boolean hasRange(String skillId) {
        return skillId != null && DEFAULTS.containsKey(skillId);
    }

    /** 默认半径（格）；没登记返回 0。 */
    public static double defaultRange(String skillId) {
        Double v = DEFAULTS.get(skillId);
        return v == null ? 0.0D : v;
    }
}

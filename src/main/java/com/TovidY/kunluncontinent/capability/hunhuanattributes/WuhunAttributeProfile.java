package com.TovidY.kunluncontinent.capability.hunhuanattributes;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <b>武魂属性档案</b> —— 每个武魂吸收魂环时，把环的 11 项属性按自己的"特长配比"改写。
 *
 * <h3>为什么做在"吸收那一刻"</h3>
 * <p>环的属性完全由年限决定（{@code baselineOf} + {@code applyGrowth}），7 个武魂同年的环
 * 一模一样，所以「高攻 / 高防 / 均衡」根本没有落点。而吸收路径上只有一个改写点
 * （{@code HunhuanWeakener#weaken} 之后），在这里改：
 * <ul>
 *   <li>环自己的数值就带上了武魂特色 → tooltip 直接看得到，不用解释；</li>
 *   <li>面板 / 伤害 / 减伤全链路自动生效（{@code getWuhunBonus} 只是求和）；</li>
 *   <li>魂骨、加点、药水、护甲这些通用成长不受影响；</li>
 *   <li>NPC 走同一条路（{@code NpcSoulGenerator}），也会带上特色。</li>
 * </ul>
 *
 * <h3>配比设计原则</h3>
 * <p>每一项都是<b>正负成对</b>的：招牌项拉高，短板项砍低，靠互相抵消把总战力压在 ±10% 内
 * （{@code /kunluncontinent wuhunattr recalc} 会把每个武魂的加权战力打出来对账）。</p>
 *
 * <h3>⚠️ 幂等</h3>
 * <p>改写前会把原始的 11 项属性快照进环自己的 NBT（{@code profileBase}）。
 * 以后再次 {@link #apply}（换武魂重算 / 调试命令）都是从快照重新算，
 * <b>不会越乘越离谱</b>。神赐魂环同样吃配比（按用户要求：吃权重但保持不削弱）。</p>
 */
public final class WuhunAttributeProfile {

    /** 一项配比：乘到环的对应属性上。 */
    public record Profile(float gongji, float fangyu, float maxshengming,
                          float baojilv, float baojishanghai, float kangbao,
                          float xixue, float mingzhong, float shanbi, float wuchuan,
                          float shengminghuifu) {

        /** 是不是「不改动」的默认配比。 */
        public boolean isNeutral() {
            return gongji == 1f && fangyu == 1f && maxshengming == 1f && baojilv == 1f
                    && baojishanghai == 1f && kangbao == 1f && xixue == 1f && mingzhong == 1f
                    && shanbi == 1f && wuchuan == 1f && shengminghuifu == 1f;
        }
    }

    /** 未知武魂 / 未配置：原样不动。 */
    public static final Profile NEUTRAL = new Profile(1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f);

    private static final Map<String, Profile> PROFILES = new LinkedHashMap<>();

    static {
        // 破魂枪：穿透爆发 —— 攻极高、穿透拉满，代价是防御与血量
        PROFILES.put(Wuhunname.pohunqiang, new Profile(
                1.45f, 0.70f, 0.90f,
                1.00f, 1.15f, 0.90f,
                0.90f, 1.10f, 0.90f, 1.70f,
                1.00f));

        // 八荒戟：重攻偏均 —— 攻高、血防略高，暴击类平庸
        PROFILES.put(Wuhunname.bahuangji, new Profile(
                1.30f, 1.10f, 1.10f,
                0.95f, 1.20f, 1.00f,
                0.90f, 1.00f, 0.90f, 1.00f,
                1.00f));

        // 七杀剑：玻璃大炮 —— 攻/暴击/暴伤拉满，防血抗暴全砍
        PROFILES.put(Wuhunname.qishajian, new Profile(
                1.55f, 0.55f, 0.75f,
                1.80f, 1.50f, 0.55f,
                1.20f, 1.10f, 1.10f, 0.90f,
                0.80f));

        // 裂金虎：吸血暴击 —— 吸血极强，攻/暴击偏高，防血略低
        PROFILES.put(Wuhunname.liejinhu, new Profile(
                1.30f, 0.80f, 0.95f,
                1.30f, 1.10f, 0.90f,
                1.90f, 1.00f, 1.00f, 1.10f,
                1.10f));

        // 磐石巨猿：铁壁高血 —— 防血抗暴极高，攻/吸血/穿透大砍
        PROFILES.put(Wuhunname.panshijuyuan, new Profile(
                0.70f, 1.85f, 1.65f,
                0.80f, 0.90f, 1.45f,
                0.60f, 0.90f, 0.70f, 0.70f,
                1.20f));

        // 天使：全能偏回复 —— 每项都高一点，但没有极端项，回春拉满
        PROFILES.put(Wuhunname.tianshi, new Profile(
                1.20f, 1.20f, 1.25f,
                1.10f, 1.10f, 1.10f,
                1.00f, 1.10f, 1.10f, 1.00f,
                1.60f));

        // 蓝银皇：控制/命中闪避 —— 身心灵活型，攻防平凡，命中闪避穿透偏高
        PROFILES.put(Wuhunname.lanyinhuang, new Profile(
                1.00f, 1.15f, 1.05f,
                1.05f, 1.00f, 1.10f,
                0.90f, 1.25f, 1.15f, 1.20f,
                1.05f));
    }

    private WuhunAttributeProfile() {
    }

    /** 取某个武魂的配比（未配置 → {@link #NEUTRAL}）。 */
    public static Profile of(String wuhunName) {
        if (wuhunName == null) {
            return NEUTRAL;
        }
        return PROFILES.getOrDefault(wuhunName, NEUTRAL);
    }

    /** 已配置的全部武魂（调试命令 / 面板展示用）。 */
    public static Map<String, Profile> all() {
        return new HashMap<>(PROFILES);
    }

    /**
     * 把武魂配比应用到一枚环上（<b>幂等</b>：总是从 NBT 快照重新算）。
     *
     * @param ring      要改写的环（吸收时的新环 / 老存档里的已有环）
     * @param wuhunName 这枚环归属的武魂（{@link Wuhunname} 常量）
     */
    public static void apply(MobAttributeCapability ring, String wuhunName) {
        if (ring == null) {
            return;
        }
        Profile profile = of(wuhunName);
        // 默认配比：如果这枚环之前被别的武魂改过（有快照），要还原回原始值
        CompoundTag base = ring.getProfileBase();
        if (profile.isNeutral() && base == null) {
            return;
        }
        if (base == null) {
            base = snapshot(ring);
            ring.setProfileBase(base);
        }
        ring.setProfileWuhun(wuhunName == null ? "" : wuhunName);

        // 血量：当前血量跟着最大生命的倍率走（保持满血比例，不给它单独的系数）
        float hpMult = profile.maxshengming();

        ring.setGongji(base.getFloat("gongji") * profile.gongji());
        ring.setWufang(base.getFloat("fangyu") * profile.fangyu());
        ring.setMaxshengming(base.getFloat("maxshengming") * hpMult);
        ring.setShengming(base.getFloat("shengming") * hpMult);
        ring.setBaojilv(base.getFloat("baojilv") * profile.baojilv());
        ring.setBaojishanghai(base.getFloat("baojishanghai") * profile.baojishanghai());
        ring.setKangbao(base.getFloat("kangbao") * profile.kangbao());
        ring.setXixue(base.getFloat("xixue") * profile.xixue());
        ring.setMingzhong(base.getFloat("mingzhong") * profile.mingzhong());
        ring.setShanbi(base.getFloat("shanbi") * profile.shanbi());
        ring.setWuchuan(base.getFloat("wuchuan") * profile.wuchuan());
        ring.setShengminghuifu(base.getFloat("shengminghuifu") * profile.shengminghuifu());
    }

    /**
     * 加权「战力」，只用于平衡对账（不是游戏内数值）。
     *
     * <p>权重按输出/生存的实际价值估：1 攻 ≈ 2.2 防 ≈ 8 血，比率型属性按它们跨一个阈值
     * 能换到的收益折算。调系数时看这个总值是否接近，别只看单项。</p>
     */
    public static float power(MobAttributeCapability ring) {
        if (ring == null) {
            return 0f;
        }
        return ring.getGongji() * 1.0f
                + ring.getFangyu() * 2.2f
                + ring.getMaxshengming() * 0.125f
                + ring.getBaojilv() * 3.0f
                + ring.getBaojishanghai() * 0.8f
                + ring.getKangbao() * 1.2f
                + ring.getXixue() * 4.0f
                + ring.getMingzhong() * 1.0f
                + ring.getShanbi() * 1.0f
                + ring.getWuchuan() * 1.5f
                + ring.getShengminghuifu() * 1.0f;
    }

    /** 把一个环的 11 项属性原样存进 tag。 */
    private static CompoundTag snapshot(MobAttributeCapability ring) {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("gongji", ring.getGongji());
        tag.putFloat("fangyu", ring.getFangyu());
        tag.putFloat("maxshengming", ring.getMaxshengming());
        tag.putFloat("shengming", ring.getShengming());
        tag.putFloat("baojilv", ring.getBaojilv());
        tag.putFloat("baojishanghai", ring.getBaojishanghai());
        tag.putFloat("kangbao", ring.getKangbao());
        tag.putFloat("xixue", ring.getXixue());
        tag.putFloat("mingzhong", ring.getMingzhong());
        tag.putFloat("shanbi", ring.getShanbi());
        tag.putFloat("wuchuan", ring.getWuchuan());
        tag.putFloat("shengminghuifu", ring.getShengminghuifu());
        return tag;
    }
}

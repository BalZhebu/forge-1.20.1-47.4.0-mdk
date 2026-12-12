package com.TovidY.kunluncontinent.render.skill;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.render.skill.effect.ArcEffect;
import com.TovidY.kunluncontinent.render.skill.effect.Bahuang8ThunderEffect;
import com.TovidY.kunluncontinent.render.skill.effect.Bahuang9FieldEffect;
import com.TovidY.kunluncontinent.render.skill.effect.BeamEffect;
import com.TovidY.kunluncontinent.render.skill.effect.BeamPreset;
import com.TovidY.kunluncontinent.render.skill.effect.BurstEffect;
import com.TovidY.kunluncontinent.render.skill.effect.FallEffect;
import com.TovidY.kunluncontinent.render.skill.effect.QishaGlyphSigilEffect;
import com.TovidY.kunluncontinent.render.skill.effect.QishaSwordFallEffect;
import com.TovidY.kunluncontinent.render.skill.effect.SigilEffect;
import com.TovidY.kunluncontinent.render.skill.effect.SigilPreset;
import com.TovidY.kunluncontinent.render.skill.effect.ShockwaveEffect;
import com.TovidY.kunluncontinent.render.skill.effect.SpearEffect;
import com.TovidY.kunluncontinent.render.skill.effect.VineSpikeEffect;
import com.TovidY.kunluncontinent.render.skill.effect.VineTendrilEffect;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 技能场域特效的<b>样式注册表</b> —— 服务端只发一个数字 id，客户端在这里换成具体特效。
 *
 * <h3>怎么接一个新技能</h3>
 * <ol>
 *   <li>在 {@code render/skill/effect/} 下写一个 {@link SkillEffect} 子类；</li>
 *   <li>在下面加一个 id 常量，并在 {@link #bootstrap()} 里注册它的工厂；</li>
 *   <li>服务端技能里的 {@code executeEffect} 发 {@code S2CSkillFieldPacket} 时带上这个 id。</li>
 * </ol>
 * <p>发数字而不是字符串：包更小，也不会因为拼错字符串变成"静默不显示"。</p>
 */
@OnlyIn(Dist.CLIENT)
public final class SkillEffects {

    /** 由「发包方」调用的构造器。 */
    @FunctionalInterface
    public interface Factory {
        SkillEffect create(int ownerEntityId, Vec3 origin, float radius, long startTick, int durationTicks);
    }

    private static final Map<Integer, Factory> FACTORIES = new LinkedHashMap<>();
    private static boolean bootstrapped = false;


    private SkillEffects() {
    }

    public static void register(int id, Factory factory) {
        FACTORIES.put(id, factory);
    }

    /**
     * 建一个特效。
     *
     * @return 不认识这个 id 时返回 {@code null}（客户端比服务端旧的情况，静默忽略即可）
     */
    @Nullable
    public static SkillEffect create(int id, int ownerEntityId, Vec3 origin, float radius,
                                     long startTick, int durationTicks) {
        ensureBootstrap();
        Factory factory = FACTORIES.get(id);
        if (factory == null) {
            // 未注册的样式 id 原来会被彻底静默吃掉 —— 表现和"着色器加载失败"一模一样。
            // 这条每次都会打（真出问题时不刷屏才怪），方便第一时间定位。
            KlMain.LOGGER.error("[昆仑] 技能特效样式 id 未注册，已忽略：style={}（客户端 ID 表比服务端旧？）", id);
            return null;
        }
        return factory.create(ownerEntityId, origin, radius, startTick, durationTicks);
    }

    private static void ensureBootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        register(SkillEffectStyles.BAHUANG9_FIELD, Bahuang9FieldEffect::new);
        register(SkillEffectStyles.BAHUANG8_BOLT, Bahuang8ThunderEffect::new);

        // ---- 地面符文阵：同一个 SigilEffect，靠预设区分外观 ----
        register(SkillEffectStyles.SIGIL_HANYUE, sigil(SigilPreset.HANYUE));
        register(SkillEffectStyles.SIGIL_BUZHOU, sigil(SigilPreset.BUZHOU));
        register(SkillEffectStyles.SIGIL_LIETIAN, sigil(SigilPreset.LIETIAN));
        register(SkillEffectStyles.SIGIL_POJIE, sigil(SigilPreset.POJIE));

        // ---- 带状能量体：同一个 BeamEffect，靠预设区分外观 ----
        register(SkillEffectStyles.BEAM_STONE_PILLAR, beam(BeamPreset.STONE_PILLAR));
        register(SkillEffectStyles.BEAM_BUZHOU_PILLAR, beam(BeamPreset.BUZHOU_PILLAR));
        register(SkillEffectStyles.BEAM_POJIE_PILLAR, beam(BeamPreset.POJIE_PILLAR));

        // ---- 破魂枪：同样用 BeamEffect，但换专用 fragment shader ----
        register(SkillEffectStyles.POHUN8_RIFT,
                beam(BeamPreset.VOID_RIFT, BeamEffect.SHADER_RIFT));
        register(SkillEffectStyles.POHUN9_BLADE,
                beam(BeamPreset.DEATH_RAY, BeamEffect.SHADER_BLADE));

        // ---- 扩散光波 ----
        register(SkillEffectStyles.SHOCK_BUZHOU, ShockwaveEffect::new);

        // ---- 贴在生物身上的屏幕对齐特效：同一个 BurstEffect，靠 Style 区分外观 ----
        register(SkillEffectStyles.BURST_LIETIAN, burst(BurstEffect.LIETIAN_BURST));
        register(SkillEffectStyles.VORTEX_POJIE, burst(BurstEffect.POJIE_VORTEX));
        register(SkillEffectStyles.VORTEX_POJIE_LIGHT, burst(BurstEffect.POJIE_LIGHT));

        // =====================================================================
        //  天使系 1~9：全部复用上面几条 fsh，只多注册几个预设组合
        // =====================================================================
        register(SkillEffectStyles.SLASH_ANGEL, ArcEffect::new);
        register(SkillEffectStyles.BURST_ANGEL_WINGS, burst(BurstEffect.ANGEL_WINGS));
        register(SkillEffectStyles.SIGIL_ANGEL_HEAL, sigil(SigilPreset.ANGEL_HEAL));
        register(SkillEffectStyles.BEAM_JUDGMENT_SPEAR,
                beam(BeamPreset.JUDGMENT_LANCE, BeamEffect.SHADER_SPEAR));
        register(SkillEffectStyles.SIGIL_ANGEL_BLESS, sigil(SigilPreset.ANGEL_BLESS));
        register(SkillEffectStyles.BEAM_ANGEL_PILLAR, beam(BeamPreset.ANGEL_PILLAR));
        register(SkillEffectStyles.SIGIL_ANGEL_CHAIN, sigil(SigilPreset.ANGEL_CHAIN));
        register(SkillEffectStyles.SIGIL_ANGEL_ZHENSHEN, sigil(SigilPreset.ANGEL_ZHENSHEN));
        register(SkillEffectStyles.SIGIL_ANGEL_JUDGMENT, sigil(SigilPreset.ANGEL_JUDGMENT));
        register(SkillEffectStyles.BEAM_JUDGMENT_COLUMN, beam(BeamPreset.JUDGMENT_COLUMN));
        register(SkillEffectStyles.SHOCK_ANGEL, ShockwaveEffect::new);
        register(SkillEffectStyles.FALL_ANGEL_SWORD, FallEffect::new);
        register(SkillEffectStyles.BURST_ANGEL_HIT, burst(BurstEffect.ANGEL_HIT));

        // =====================================================================
        //  四大武魂 1~7：破魂枪（虚空紫金）
        // =====================================================================
        register(SkillEffectStyles.SHOCK_POHUN, ShockwaveEffect::new);
        register(SkillEffectStyles.SIGIL_POHUN_SUMMON, sigil(SigilPreset.POHUN_SUMMON));
        register(SkillEffectStyles.SIGIL_POHUN_FIELD, sigil(SigilPreset.POHUN_FIELD));
        register(SkillEffectStyles.BEAM_POHUN_RAY, beam(BeamPreset.POHUN_RAY));
        register(SkillEffectStyles.BEAM_POHUN_PILLAR, beam(BeamPreset.POHUN_PILLAR));
        register(SkillEffectStyles.BURST_POHUN, burst(BurstEffect.POHUN_BURST));
        // ---- 八荒戟（熔岩金）----
        register(SkillEffectStyles.SHOCK_BAHUANG, ShockwaveEffect::new);
        register(SkillEffectStyles.SIGIL_BAHUANG_SUMMON, sigil(SigilPreset.BAHUANG_SUMMON));
        register(SkillEffectStyles.SIGIL_BAHUANG_FIELD, sigil(SigilPreset.BAHUANG_FIELD));
        register(SkillEffectStyles.BEAM_BAHUANG_RAY, beam(BeamPreset.BAHUANG_RAY));
        register(SkillEffectStyles.BEAM_BAHUANG_PILLAR, beam(BeamPreset.BAHUANG_PILLAR));
        register(SkillEffectStyles.BURST_BAHUANG, burst(BurstEffect.BAHUANG_BURST));
        register(SkillEffectStyles.SLASH_BAHUANG,
                (owner, origin, radius, startTick, duration) ->
                        new ArcEffect(owner, origin, radius, startTick, duration,
                                0xFFD75C, 0x8A4B00));
        // ---- 磐石巨猿（大地黄）----
        register(SkillEffectStyles.SHOCK_JUYUAN, ShockwaveEffect::new);
        register(SkillEffectStyles.SIGIL_JUYUAN_SUMMON, sigil(SigilPreset.JUYUAN_SUMMON));
        register(SkillEffectStyles.SIGIL_JUYUAN_FIELD, sigil(SigilPreset.JUYUAN_FIELD));
        register(SkillEffectStyles.BEAM_JUYUAN_RAY, beam(BeamPreset.JUYUAN_RAY));
        register(SkillEffectStyles.BURST_JUYUAN, burst(BurstEffect.JUYUAN_BURST));
        // ---- 裂金虎（金白）----
        register(SkillEffectStyles.SHOCK_TIGER, ShockwaveEffect::new);
        register(SkillEffectStyles.BEAM_TIGER_RAY, beam(BeamPreset.TIGER_RAY));

        // =====================================================================
        //  七杀剑 1~9：复用 sigil / beam / burst / shock，只加自己的预设
        // =====================================================================
        register(SkillEffectStyles.SIGIL_QISHA_SUMMON, sigil(SigilPreset.QISHA_SUMMON));
        register(SkillEffectStyles.SIGIL_QISHA_FIELD, sigil(SigilPreset.QISHA_FIELD));
        register(SkillEffectStyles.SIGIL_QISHA_ZHENSHEN, sigil(SigilPreset.QISHA_ZHENSHEN));
        register(SkillEffectStyles.BEAM_QISHA_RAY, beam(BeamPreset.QISHA_RAY));
        register(SkillEffectStyles.BEAM_QISHA_PILLAR, beam(BeamPreset.QISHA_PILLAR));
        register(SkillEffectStyles.BURST_QISHA, burst(BurstEffect.QISHA_BURST));
        register(SkillEffectStyles.BURST_QISHA_MARK, burst(BurstEffect.QISHA_MARK));
        register(SkillEffectStyles.SHOCK_QISHA, ShockwaveEffect::new);
        // 血刃斩：红色剑波（复用天使的 ArcEffect，只换配色）
        register(SkillEffectStyles.SIGIL_QISHA_GLYPH, QishaGlyphSigilEffect::new);
        register(SkillEffectStyles.SIGIL_QISHA_PENTA,
                (owner, origin, radius, startTick, duration) ->
                        new QishaGlyphSigilEffect(owner, origin, radius, startTick, duration,
                                QishaGlyphSigilEffect.Shape.PENTA));
        register(SkillEffectStyles.SIGIL_QISHA_OCTA,
                (owner, origin, radius, startTick, duration) ->
                        new QishaGlyphSigilEffect(owner, origin, radius, startTick, duration,
                                QishaGlyphSigilEffect.Shape.OCTA));
        register(SkillEffectStyles.SIGIL_QISHA_TRI,
                (owner, origin, radius, startTick, duration) ->
                        new QishaGlyphSigilEffect(owner, origin, radius, startTick, duration,
                                QishaGlyphSigilEffect.Shape.TRIANGLE));
        register(SkillEffectStyles.FALL_QISHA_SWORD, QishaSwordFallEffect::new);
        // =====================================================================
        //  深海祭坛：召唤深渊领主的分层法阵 + 光柱 + 冲击环
        // =====================================================================
        register(SkillEffectStyles.SIGIL_DEEPSEA_ALTAR, sigil(SigilPreset.DEEPSEA_ALTAR));
        register(SkillEffectStyles.SIGIL_DEEPSEA_INNER, sigil(SigilPreset.DEEPSEA_INNER));
        register(SkillEffectStyles.SIGIL_DEEPSEA_RUNE, sigil(SigilPreset.DEEPSEA_RUNE));
        register(SkillEffectStyles.SIGIL_DEEPSEA_PENTA, sigil(SigilPreset.DEEPSEA_PENTA));
        register(SkillEffectStyles.SIGIL_DEEPSEA_HEXA, sigil(SigilPreset.DEEPSEA_HEXA));
        register(SkillEffectStyles.SIGIL_DEEPSEA_SEAL, sigil(SigilPreset.DEEPSEA_SEAL));

        // 汇灵台召唤雪帝的冰蓝爆点（三层法阵复用上面那套深海预设）
        register(SkillEffectStyles.BURST_ICE_SUMMON, burst(BurstEffect.ICE_SUMMON_BURST));
        register(SkillEffectStyles.BEAM_DEEPSEA_PILLAR, beam(BeamPreset.DEEPSEA_PILLAR));
        register(SkillEffectStyles.BEAM_DEEPSEA_HEAVEN, beam(BeamPreset.DEEPSEA_HEAVEN));
        register(SkillEffectStyles.SLASH_QISHA,
                (ownerEntityId, origin, radius, startTick, durationTicks) ->
                        new ArcEffect(ownerEntityId, origin, radius, startTick, durationTicks,
                                0xFF4A5A, 0x8B0016));

        // =====================================================================
        //  蓝银皇 1~9：复用 sigil / beam / burst / shock / arc，只加自己的蓝银绿预设
        // =====================================================================
        register(SkillEffectStyles.SIGIL_LANYIN_VINE, sigil(SigilPreset.LANYIN_VINE));
        register(SkillEffectStyles.SIGIL_LANYIN_WEB, sigil(SigilPreset.LANYIN_WEB));
        register(SkillEffectStyles.SIGIL_LANYIN_SPIKE, sigil(SigilPreset.LANYIN_SPIKE));
        register(SkillEffectStyles.SIGIL_LANYIN_ZHENSHEN, sigil(SigilPreset.LANYIN_ZHENSHEN));
        register(SkillEffectStyles.SIGIL_LANYIN_MIRROR, sigil(SigilPreset.LANYIN_MIRROR));
        register(SkillEffectStyles.SIGIL_LANYIN_DRAGON, sigil(SigilPreset.LANYIN_DRAGON));

        // 神位定轨仪式：脚底吸收法阵（Absorb = 1，冲击环向内收）
        register(SkillEffectStyles.SIGIL_DESTINY_ABSORB,
                (owner, origin, radius, startTick, durationTicks) ->
                        new SigilEffect(owner, origin, radius, startTick, durationTicks,
                                SigilPreset.DESTINY_ABSORB, true));
        register(SkillEffectStyles.BEAM_LANYIN_SPEAR, beam(BeamPreset.LANYIN_SPEAR));
        register(SkillEffectStyles.BEAM_LANYIN_PILLAR, beam(BeamPreset.LANYIN_PILLAR));
        register(SkillEffectStyles.BEAM_LANYIN_HEAVEN, beam(BeamPreset.LANYIN_HEAVEN));
        register(SkillEffectStyles.BURST_LANYIN, burst(BurstEffect.LANYIN_BURST));
        register(SkillEffectStyles.BURST_LANYIN_PARASITE, burst(BurstEffect.LANYIN_PARASITE));
        register(SkillEffectStyles.BURST_LANYIN_MIRROR_BREAK, burst(BurstEffect.LANYIN_MIRROR_BREAK));
        register(SkillEffectStyles.SHOCK_LANYIN, ShockwaveEffect::new);
        // 三维几何类（POSITION_COLOR 直接拼枝条 / 长枪，平面 fsh 画不出来）
        register(SkillEffectStyles.VINE_TENDRIL, VineTendrilEffect::new);
        register(SkillEffectStyles.VINE_SPIKE, VineSpikeEffect::new);
        register(SkillEffectStyles.SPEAR_LANYIN, SpearEffect::new);
        // 穿刺：绿色藤蔓横扫（复用天使的 ArcEffect，只换配色）
        register(SkillEffectStyles.SLASH_LANYIN,
                (ownerEntityId, origin, radius, startTick, durationTicks) ->
                        new ArcEffect(ownerEntityId, origin, radius, startTick, durationTicks,
                                0x8CFFC4, 0x0A3524));
    }

    /**
     * 用闭包把「预设」绑进工厂。
     *
     * <p>{@link Factory#create} 的签名里没有额外参数 —— 与其为了传风格去改网络协议或
     * 改工厂签名，不如注册多个 id、各自闭包捕获自己的预设。
     * 代价只是多几个 id 常量，换来的是一处都不用动。</p>
     */
    private static Factory sigil(SigilPreset preset) {
        return (ownerEntityId, origin, radius, startTick, durationTicks) ->
                new SigilEffect(ownerEntityId, origin, radius, startTick, durationTicks, preset);
    }

    private static Factory burst(BurstEffect.Style style) {
        return (ownerEntityId, origin, radius, startTick, durationTicks) ->
                new BurstEffect(ownerEntityId, origin, radius, startTick, durationTicks, style);
    }

    private static Factory beam(BeamPreset preset) {
        return (ownerEntityId, origin, radius, startTick, durationTicks) ->
                new BeamEffect(ownerEntityId, origin, radius, startTick, durationTicks, preset);
    }

    private static Factory beam(BeamPreset preset, String shaderName) {
        return (ownerEntityId, origin, radius, startTick, durationTicks) ->
                new BeamEffect(ownerEntityId, origin, radius, startTick, durationTicks, preset, shaderName);
    }
}

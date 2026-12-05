package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 蓝银皇系魂技的「强弱比」判定 —— 缠绕 / 蛛网束缚的禁锢时长都走这里。
 *
 * <h3>规则（用户钦定）</h3>
 * <ul>
 *   <li>目标是<b>玩家</b>（含真人玩家）：比<b>等级</b>（模组自己的 {@code dengji}，不是原版经验级），
 *       等级高者胜；</li>
 *   <li>目标是<b>实体 NPC</b>（{@link PlayerNpcEntity}）：一样比等级（NPC 的 soulCapability 等级）；</li>
 *   <li>目标是<b>带年限的生物</b>：比<b>年限</b>；没有年限能力的原版生物视为最弱；</li>
 *   <li>施法者是玩家 → 用玩家等级当己方战力；NPC 施法（FakePlayer 能力为空）→
 *       战力记 0，等价于「对玩家只锁基础时长往下」，NPC 的控制不至 overpower。</li>
 * </ul>
 *
 * <h3>时长映射（对数插值，与天使 {@code TianshiPower} 同一手感）</h3>
 * <pre>
 *   目标更弱：ratio = 己方/目标 ∈ (1, WEAK_RATIO]，越弱越长 → base → max
 *   目标更强：ratio = 目标/己方 ∈ (1, STRONG_RATIO]，越强越短 → base → min
 * </pre>
 */
public final class LanyinPower {

    /** 目标比己方弱多少倍时给到最长禁锢。 */
    private static final float WEAK_RATIO = 8.0f;
    /** 目标比己方强多少倍时缩到最短禁锢。 */
    private static final float STRONG_RATIO = 5.0f;

    private LanyinPower() {
    }

    /**
     * 实体的「战力值」：玩家 / NPC 用等级，带年限生物用年限，原版生物 0。
     */
    public static float score(Entity entity) {
        if (entity == null) {
            return 0.0f;
        }
        if (entity instanceof PlayerNpcEntity npc) {
            return npc.getSoulCapability() != null ? npc.getSoulCapability().getDengji() : 0.0f;
        }
        if (entity instanceof Player player) {
            Float dengji = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(cap -> (float) cap.getDengji()).orElse(0.0f);
            return dengji;
        }
        if (entity instanceof LivingEntity living) {
            Float nianxian = living.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(cap -> (float) cap.getNianxian()).orElse(0.0f);
            return nianxian;
        }
        return 0.0f;
    }

    /**
     * 禁锢时长（tick）。
     *
     * @param baseSeconds 基础时长（缠绕 5 / 蛛网 15）
     * @param minSeconds  目标比自己强时的最短时长（缠绕 0.5 / 蛛网 1）
     * @param maxSeconds  目标比自己弱时的最长时长（缠绕 20 / 蛛网 45）
     */
    public static int bindTicks(Player caster, LivingEntity target,
                                float baseSeconds, float minSeconds, float maxSeconds) {
        float mine = score(caster);
        float theirs = score(target);

        // 双方都取不到战力（FakePlayer vs 原版生物）→ 基础时长
        if (mine <= 0.0f && theirs <= 0.0f) {
            return Math.round(baseSeconds * 20.0f);
        }
        mine = Math.max(mine, 1.0f);
        float seconds;
        if (theirs <= mine) {
            // 目标更弱（含相等 → 就是基础时长）：越弱越长
            float t = theirs <= 0.0f
                    ? 1.0f
                    : (float) (Math.log(mine / theirs) / Math.log(WEAK_RATIO));
            t = Math.max(0.0f, Math.min(1.0f, t));
            seconds = baseSeconds + (maxSeconds - baseSeconds) * t;
        } else {
            // 目标更强：越强越短
            float t = (float) (Math.log(theirs / mine) / Math.log(STRONG_RATIO));
            t = Math.max(0.0f, Math.min(1.0f, t));
            seconds = baseSeconds + (minSeconds - baseSeconds) * t;
        }
        return Math.round(seconds * 20.0f);
    }
}

package com.TovidY.kunluncontinent.godclass.egg;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

import javax.annotation.Nullable;

/**
 * 彩蛋神位（自创神位）的核心规则。
 *
 * <h3>两条路</h3>
 * <ul>
 *   <li>{@link #CHOICE_FIND} 寻找其他神位：走原有九考，<b>永久不再参与彩蛋</b>；</li>
 *   <li>{@link #CHOICE_SELF} 我独自成神：<b>禁止一切正常神位获取</b>，只能靠下面两条路之一封神。</li>
 * </ul>
 *
 * <h3>自创神位的两条达成路径（任一即可）</h3>
 * <ol>
 *   <li><b>信仰之力</b>：击杀敌对生物累积，按生物年限给（千万年 10 万 / 百万年 5 万 / 十万年 2000 …），
 *       满 {@link #FAITH_TARGET}（1000 万）封神；</li>
 *   <li><b>经验</b>：选路时按当时的 {@code maxjingyan × 10000} 存下一个固定目标，
 *       之后 {@code jingyan} 达到它就封神（99 级不会因经验溢出升级，所以这个值能一直涨）。</li>
 * </ol>
 *
 * <h3>名字</h3>
 * <p>自创神位没有预设名，封神时要玩家自己取（≤10 字符），存在
 * {@link PlayerAttributeCapability#getCustomGodName()} 里，神位 id 统一用 {@link #CUSTOM_GOD_ID}。</p>
 */
public final class EggGodPath {

    /** 未选择。 */
    public static final int CHOICE_NONE = 0;
    /** 去找现成的神位（正常九考）。 */
    public static final int CHOICE_FIND = 1;
    /** 我独自成神。 */
    public static final int CHOICE_SELF = 2;

    /** 信仰之力封神线。 */
    public static final float FAITH_TARGET = 10_0000_000f;

    /** 自创神位的统一 id（显示名走玩家自定义字段）。 */
    public static final String CUSTOM_GOD_ID = "custom";

    /** 神位名长度上限（按字符数，不是字节）。 */
    public static final int NAME_MAX_LENGTH = 10;

    private EggGodPath() {
    }

    @Nullable
    public static PlayerAttributeCapability cap(ServerPlayer player) {
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).orElse(null);
    }

    /** 是否已经走过这条路（选过任何一项都算）。 */
    public static boolean hasChosen(PlayerAttributeCapability cap) {
        return cap != null && cap.getEggGodChoice() != CHOICE_NONE;
    }

    /** 是否在自创神位这条路上（且还没封神）。 */
    public static boolean isSelfMade(PlayerAttributeCapability cap) {
        return cap != null && cap.getEggGodChoice() == CHOICE_SELF;
    }

    /**
     * 按生物年限换算信仰之力。
     *
     * <p>梯度以用户给的锚点为准：千万年 10 万、百万年 5 万、十万年 2000，往下继续递减。
     * 折算下来「100 只千万年魂兽」或「5000 只十万年魂兽」封神 —— 走高端怪是捷径，
     * 刷低端怪也能堆，但要多得多。</p>
     */
    public static float faithReward(long nianxian) {
        if (nianxian >= 10000000L) {
            return 10000f;
        }
        if (nianxian >= 1000000L) {
            return 5000f;
        }
        if (nianxian >= 100000L) {
            return 1000f;
        }
        if (nianxian >= 10000L) {
            return 300f;
        }
        if (nianxian >= 1_000L) {
            return 50f;
        }
        if (nianxian >= 100L) {
            return 10f;
        }
        // 普通敌对生物（没有年限概念）
        return 2f;
    }

    /** 击杀敌对生物时调用（服务端）。只对走了自创路且未封神的玩家生效。 */
    public static void onEnemyKilled(ServerPlayer player, LivingEntity victim) {
        if (!isHostile(victim)) {
            return;
        }
        PlayerAttributeCapability cap = cap(player);
        if (!isSelfMade(cap) || cap.isGod()) {
            return;
        }

        // 邪魂师是「精英敌对 NPC」，给固定值而不是按年限换算
        if (victim instanceof com.TovidY.kunluncontinent.entity.playernpc.EvilSoulMasterEntity) {
            cap.addFaithPower(FAITH_EVIL_SOUL_MASTER);
            checkAscend(player, cap);
            return;
        }

        long nianxian = victim.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                .map(MobAttributeCapability::getNianxian)
                .orElse(0L);

        cap.addFaithPower(faithReward(nianxian));
        checkAscend(player, cap);
    }

    /**
     * 玩家当前神位的<b>显示名</b>。
     *
     * <p>自创神位的 id 统一是 {@link #CUSTOM_GOD_ID}，显示时要用玩家取的名字，
     * 不能直接 {@code GodRegistry.GODS.get("custom")}（那里没有这一项）。
     * 没封神返回空串。</p>
     */
    public static String displayName(PlayerAttributeCapability cap) {
        if (cap == null || cap.getGodName() == null || cap.getGodName().isEmpty()) {
            return "";
        }
        if (CUSTOM_GOD_ID.equals(cap.getGodName())) {
            String name = cap.getCustomGodName();
            return name == null || name.isEmpty() ? "自创神位" : name;
        }
        var info = com.TovidY.kunluncontinent.godclass.GodRegistry.GODS.get(cap.getGodName());
        return info != null ? info.name : cap.getGodName();
    }

    /** 击杀邪魂师固定获得的信仰之力（不走年限换算）。 */
    public static final float FAITH_EVIL_SOUL_MASTER = 1_000f;

    /**
     * 这个生物算不算「敌对」。
     *
     * <p>⚠️ 不能只看 {@code instanceof Enemy}：邪魂师（{@code EvilSoulMasterEntity}）继承自
     * {@code PlayerNpcEntity}（PathfinderMob），并不是原版的 Enemy ——
     * 只判 Enemy 会让击杀邪魂师落进「和平生物」分支，扣 100 信仰（实测就是这个现象）。</p>
     */
    public static boolean isHostile(LivingEntity victim) {
        return victim instanceof Enemy
                || victim instanceof com.TovidY.kunluncontinent.entity.playernpc.EvilSoulMasterEntity;
    }

    /** 击杀和平生物的信仰惩罚。 */
    public static final float PENALTY_PEACEFUL = 100f;
    /** 击杀村民的信仰惩罚。 */
    public static final float PENALTY_VILLAGER = 5_000f;
    /** 死亡扣掉的经验。 */
    public static final float PENALTY_DEATH_EXP = 10_000f;

    /**
     * 击杀<b>和平生物</b>的惩罚（只有走自创路且未封神才生效）。
     *
     * <p>村民单独按 5000 算 —— 村民是 {@code AbstractVillager}，属于"和平生物"但因为会交易、
     * 会被玩家当资源，所以罚得更重。</p>
     *
     * <p>⚠️ 信仰可以被扣成负数（用户明确要求"可无限扣"），不加下限；
     * 但封神判定只看 {@code >= FAITH_TARGET}，负数只是更难攒回来。</p>
     */
    public static void onPeacefulKilled(ServerPlayer player, LivingEntity victim) {
        PlayerAttributeCapability cap = cap(player);
        if (!isSelfMade(cap) || cap.isGod()) {
            return;
        }

        boolean villager = victim instanceof net.minecraft.world.entity.npc.AbstractVillager;
        float penalty = villager ? PENALTY_VILLAGER : PENALTY_PEACEFUL;
        cap.addFaithPower(-penalty);

        player.displayClientMessage(Component.literal(
                "§c信仰之力 -" + (int) penalty + " §7（" + cap.getFaithPower() + "）"), true);
    }

    /** 玩家死亡：扣 10000 经验，不够清零。只对走自创路且未封神的玩家生效。 */
    public static void onPlayerDeath(ServerPlayer player) {
        PlayerAttributeCapability cap = cap(player);
        if (!isSelfMade(cap) || cap.isGod()) {
            return;
        }
        float before = cap.getJingyan();
        if (before <= 0f) {
            return;
        }
        cap.setJingyan(Math.max(0f, before - PENALTY_DEATH_EXP));
        player.displayClientMessage(Component.literal(
                "§c经验 -" + (int) Math.min(PENALTY_DEATH_EXP, before)), true);
    }

    /** 把「选路那一刻的 maxjingyan × 1000」记下来作为经验目标。 */
    public static void lockTargetExp(PlayerAttributeCapability cap) {
        cap.setEggGodTargetExp(cap.getMaxjingyan() * 1_000f);
    }

    /**
     * 检查是否达成封神条件（信仰满 / 经验达标）。
     *
     * <p>两条路各自独立，谁先到算谁 —— 玩家不需要放弃另一条。</p>
     */
    public static void checkAscend(ServerPlayer player, PlayerAttributeCapability cap) {
        if (cap == null || cap.isGod() || cap.getEggGodChoice() != CHOICE_SELF) {
            return;
        }

        boolean faithDone = cap.getFaithPower() >= FAITH_TARGET;
        boolean expDone = cap.getEggGodTargetExp() > 0f
                && cap.getJingyan() >= cap.getEggGodTargetExp();

        if (!faithDone && !expDone) {
            return;
        }

        // 达标 → 弹取名界面（真正封神在玩家提交名字后进行，见 C2SEggGodAction）
        com.TovidY.kunluncontinent.network.client.S2COpenEggGodScreen.sendTo(player);
    }

    /**
     * 自创神位的「成神动画」。
     *
     * <p>正常封神走 {@code GodInfo#finalizeAscension}（private），那里面除了动画还夹着
     * 阶段奖励和 {@code upgradeAll}（额外 +5 万年）—— 自创神位不能再吃一遍，所以这里
     * 只复刻视觉与公告部分，奖励由 {@link #boostAllRings} 单独负责。</p>
     */
    private static void celebrateAscension(ServerPlayer player, PlayerAttributeCapability cap) {
        String godName = displayName(cap);

        var level = player.serverLevel();
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,
                player.getX(), player.getY() + 1, player.getZ(), 5, 0, 0, 0, 1.0);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLASH,
                player.getX(), player.getY() + 1, player.getZ(), 50, 0, 0, 0, 1.0);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                net.minecraft.sounds.SoundSource.PLAYERS, 2.0f, 0.5f);

        Component chat = Component.literal("§b§l" + player.getScoreboardName()
                + " §f历经磨难，自创 §6§l" + godName + " §f尊位！");
        Component title = Component.literal("§6§l" + godName + " §b§l自创完成");
        Component subtitle = Component.literal("§f恭喜玩家 §e" + player.getScoreboardName()
                + " §f开创属于自己的神位");

        if (player.server != null) {
            player.server.getPlayerList().broadcastSystemMessage(chat, false);
            for (ServerPlayer all : player.server.getPlayerList().getPlayers()) {
                all.connection.send(new net.minecraft.network.protocol.game
                        .ClientboundSetTitlesAnimationPacket(10, 70, 20));
                all.connection.send(new net.minecraft.network.protocol.game
                        .ClientboundSetTitleTextPacket(title));
                all.connection.send(new net.minecraft.network.protocol.game
                        .ClientboundSetSubtitleTextPacket(subtitle));
            }
        }

        com.TovidY.kunluncontinent.network.NetworkHandler.sendToClient(
                new com.TovidY.kunluncontinent.network.client.PacketChangeCamera(0), player);

        // 等级 +1（99 → 100），已经 100 就不再往上涨
        cap.setDengji(Math.min(100, (int) cap.getDengji() + 1));
        com.TovidY.kunluncontinent.advancement.AchievementAPI.onGodAscended(player);    }

    /**
     * 把所有武魂的所有魂环年限 +8 万。
     *
     * <p>⚠️ 不能直接 {@code setNianxian()}：那会按新年限<b>重新随机</b>生成属性，
     * 把玩家原有的词条手感全冲掉。这里照 {@code HunhuanNianxianUpgrader} 的做法，
     * 用新旧年限的基线比值<b>等比缩放</b>，再用 {@code setNianxianWithoutRecalc} 写年限。</p>
     */
    private static void boostAllRings(PlayerAttributeCapability cap) {
        var map = cap.getMonsterCapabilityLists();
        if (map == null) {
            return;
        }
        for (var rings : map.values()) {
            if (rings == null) {
                continue;
            }
            for (MobAttributeCapability ring : rings) {
                long oldNianxian = ring.getNianxian();
                if (oldNianxian <= 0) {
                    continue;
                }
                long newNianxian = oldNianxian + 80_000L;

                var from = com.TovidY.kunluncontinent.capability.hunhuanattributes
                        .HunhuanNianxianUpgrader.baselineOf(oldNianxian);
                var to = com.TovidY.kunluncontinent.capability.hunhuanattributes
                        .HunhuanNianxianUpgrader.baselineOf(newNianxian);

                float fromBase = from.wugongBase();
                float toBase = to.wugongBase();
                float k = (fromBase <= 0f) ? 1f : (toBase / fromBase);

                ring.setWugong(ring.getGongjiWithoutTemp() * k);
                ring.setWufang(ring.getFangyu() * k);
                ring.setMaxshengming(ring.getMaxshengming() * k);
                ring.setShengming(ring.getMaxshengming());
                ring.setBaojilv(ring.getBaojilv() * k);
                ring.setBaojishanghai(ring.getBaojishanghai() * k);
                ring.setKangbao(ring.getKangbao() * k);
                ring.setXixue(ring.getXixue() * k);
                ring.setMingzhong(ring.getMingzhong() * k);
                ring.setShanbi(ring.getShanbi() * k);
                ring.setWuchuan(ring.getWuchuan() * k);
                ring.setNianxianWithoutRecalc(newNianxian);
            }
        }
    }

    /**
     * 真正封神（自创）。
     *
     * <p>⚠️ 这里目前用占位名，等取名界面接上后由玩家输入替换。</p>
     */
    public static void ascendNow(ServerPlayer player, PlayerAttributeCapability cap, boolean byFaith) {
        if (cap.isGod()) {
            return;
        }

        cap.setGodName(CUSTOM_GOD_ID);
        cap.setCurrentStage(9);
        cap.setGod(true);

        // 奖励一：神赐魂环（和正常封神同序 —— 先发环，再一起吃下面的年限提升）
        com.TovidY.kunluncontinent.godclass.GodBlessingRing.grant(player);

        // 奖励二：所有魂环年限 +8 万
        boostAllRings(cap);

        // 奖励三：成神动画 + 等级 +1（99 → 100）
        celebrateAscension(player, cap);

        // 奖励四：神格成长 —— 「升级所需最大经验」一次性 ×3（幂等，只生效一次）
        com.TovidY.kunluncontinent.capability.playerattributes.PlayerUpgradeSystem
                .applyGodAscensionExpBoost(player, cap);

        String why = byFaith ? "信仰之力已满" : "经验已至极限";
        player.sendSystemMessage(Component.literal(
                "§6§l" + why + " —— 你完成了史无前例的创造神位！"));
        player.sendSystemMessage(Component.literal(
                "§e你的神位名为：§f" + (cap.getCustomGodName().isEmpty() ? "（待取名）" : cap.getCustomGodName())));
    }
}

package com.TovidY.kunluncontinent.capability.playerattributes;

import com.TovidY.kunluncontinent.advancement.AchievementAPI;
import com.TovidY.kunluncontinent.advancement.ModTriggers;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.godclass.GodRank;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.ChatFormatting;
import org.jetbrains.annotations.NotNull;

//天赋系统

public class PlayerUpgradeSystem {

    private static final Random random = new Random();

    // ==================================================================================
    //  转生 → 觉醒资质加成
    // ==================================================================================

    /**
     * 每转生一次，资质判定的随机值<b>向下偏移</b>多少点。
     *
     * <p>资质是拿一个 {@code 0~99} 的随机数 {@code r} 去对档位（{@code <10} 天才、
     * {@code <40} 卓越、{@code <90} 优秀、其余废物）。把 {@code r} 往下减，等价于
     * <b>整条概率分布往高资质那端平移</b>：天才概率直接 +{@value #ZHUANSHENG_TALENT_SHIFT_PER} 个百分点/次，
     * 优秀概率同步减少，废物在第一次转生后就彻底出不来。</p>
     *
     * <p>想更猛就调大这个数，想温柔就调小。</p>
     */
    public static final int ZHUANSHENG_TALENT_SHIFT_PER = 16;

    /**
     * 偏移量上限。
     *
     * <p>取 {@value #ZHUANSHENG_TALENT_SHIFT_CAP}：正好在<b>第 5 次转生</b>撞到上限
     * （5 × 16 = 80 → 天才 90%），之后不再增长，稳定「90% 天才 / 10% 卓越」——
     * 留 10% 的手气成分，避免转生到后期变成"必定天才"这种毫无波动的结果。</p>
     */
    public static final int ZHUANSHENG_TALENT_SHIFT_CAP = 80;

    // ==================================================================================
    //  成神后的成长
    // ==================================================================================

    /** 成神等级阈值：>= 这个等级开始吃「神格成长倍率」。 */
    public static final int GOD_LEVEL_THRESHOLD = 100;

    /**
     * <b>封神那一刻一次性</b>把「升级所需最大经验」乘以的倍率。
     *
     * <p>只乘这一次（幂等标记 {@code GodExpBoostApplied}），之后升级继续走正常流程 ——
     * 目的是把成神后的经验上限直接抬高一截，而不是让每级都翻三倍。</p>
     */
    public static final float GOD_ASCENSION_EXP_MULTIPLIER = 3.0f;

    /**
     * 成神后<b>每级属性成长</b>的倍率（在原来那套系数上加一点点，不是换一套）。
     *
     * <p>{@code 1.2} = 比凡躯时期每级多 20%。想让成神后更肥就调这里。</p>
     */
    public static final float GOD_LEVEL_GROWTH_MULTIPLIER = 1.42f;

    /**
     * 转生次数 → 资质判定偏移量。
     *
     * @param zhuanshengCount 玩家累计转生次数（{@code PlayerAttributeCapability#getZhuanshengshu()}）
     * @return {@code 0 ~ ZHUANSHENG_TALENT_SHIFT_CAP}
     */
    public static int talentShiftOf(int zhuanshengCount) {
        if (zhuanshengCount <= 0) {
            return 0;
        }
        return Math.min(ZHUANSHENG_TALENT_SHIFT_CAP, zhuanshengCount * ZHUANSHENG_TALENT_SHIFT_PER);
    }

    public static void checkAndProcessUpgrade(ServerPlayer player, PlayerAttributeCapability capability) {
        if (capability.getJingyan() >= capability.getMaxjingyan()) {
            performUpgrade(player, capability);
        }
    }

    static void performUpgrade(ServerPlayer player, PlayerAttributeCapability capability) {
        int currentLevel = capability.getDengji();

        if (currentLevel == 0) {
            processAwakening(player, capability);
            return;
        }

        if (!isTupoDengji(player, capability)) {
            return;
        }

        int nextLevel = currentLevel + 1;

        if (attemptUpgrade(capability)) {
            processSuccessfulUpgrade(player,capability, nextLevel);
            player.sendSystemMessage(Component.literal("§a突破成功！晋升至 " + nextLevel + " 级！"));
            SynsAPI.synsPlayerAttribute(player);
        } else {
            processUpgradeFailure(player, capability);
        }

        SynsAPI.synsPlayerAttribute(player);
    }

    static boolean isTupoDengji(ServerPlayer player, @NotNull PlayerAttributeCapability cap) {
        int level = cap.getDengji();
        if (level >= 199) {
            player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("已经满级")));
            return false;
        }
        // 七宝琉璃塔死锁：只要拥有这个武魂（无论开没开 / 有几个武魂），等级锁死在
        // QibaoliuliWuhun.LEVEL_LOCK（79）级 —— 解除入口 QibaoliuliWuhun.unlockLevelLock。
        // ⚠️ 不限制 level < 99：越级违规状态（先用别武魂升到 80+ 再吃七宝精华）的玩家
        //    后续升级必须一律禁止；解锁后 isLevelLockUnlocked = true 自动放行。
        if (QibaoliuliWuhun.hasWuhun(cap) && level >= QibaoliuliWuhun.LEVEL_LOCK
                && !QibaoliuliWuhun.isLevelLockUnlocked(player)) {
            player.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("无法突破，请突破七宝琉璃塔的限制")
                            .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)));
            return false;
        }
        if (level == 99) {
            // 99 级经验溢出会反复触发这里，提示会很吵。
            // 两个静默条件：① 配置位「满级提示」(21) 关掉；② 已经选了「我独自成神」——
            // 那条路本来就是靠攒经验/信仰，不需要再被催「请封神」。
            boolean hintOn = cap.isConfigOpen(21)
                    && cap.getEggGodChoice()
                            != com.TovidY.kunluncontinent.godclass.egg.EggGodPath.CHOICE_SELF;
            if (hintOn) {
                player.connection.send(new ClientboundSetTitleTextPacket(
                        Component.literal("已经满级，请封神后再突破")
                                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
            }
            return false;
        }
        if (level >= 100 && level < 199) {
            int rings = getMaxRings(cap);
            // 突破目标是 level+1，按「神祇称谓段」算所需的环数：
            // 神官 10、三级神祇 11、二级神祇 12、一级神祇 13、神王 14、至高神王 15。
            // 段内自由升级，只在段末要环 —— 例如 109 级凑够 11 枚才能升 110（三级神祇）。
            int required = GodRank.requiredRingsForLevel(level + 1);
            if (required < 0) {
                required = level / 10;
            }
            if (rings < required) {
                player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("不能突破")));
                return false;
            }
            return true;
        }
        int rings = getMaxRings(cap);
        if (level >= rings * 10 + 10) {
            player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("需要吸收魂环").withStyle(ChatFormatting.RED)));
            return false;
        }
        return true;
    }

    private static void sendDeityAnnouncement(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            Component message = Component.literal("§l§f【全服通告】§6风云变幻，天地共鸣！§b玩家 §e" + player.getName().getString() + " §b通过自身不懈努力，修为已臻§6§l 99级 §b极限之境！")
                    .append("\n§d§l>>> §f万众瞩目之下，我们期待他能成功夺取神位，破茧成神，成就永恒传奇！");

            server.getPlayerList().broadcastSystemMessage(message, false);

            player.playNotifySound(SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    /**
     * 辅助方法：获取当前已吸收的魂环数量
     * 请根据你的 Capability 实际字段修改此处的获取逻辑
     */
    private static int getMaxRings(PlayerAttributeCapability cap) {
        int max = 0;
        Map<String, List<MobAttributeCapability>> map = cap.getMonsterCapabilityLists();
        if (map == null || map.isEmpty()) return 0;
        for (List<MobAttributeCapability> list : map.values()) {
            if (list != null && list.size() > max) max = list.size();
        }
        return max;
    }

    private static void processAwakening(ServerPlayer player, PlayerAttributeCapability capability) {
        int talentLevel;
        float bonusHP = 0, bonusAtk = 0, bonusDef = 0;
        String talentName;
        ChatFormatting color;

        String forced = capability.getForcedTalent();
        int r;
        /** 本次觉醒吃了多少「转生加成」（只用于播提示，0 表示没转生过）。 */
        int talentShift = 0;

        if (forced != null && !forced.isEmpty()) {
            switch (forced) {
                case "tiancai" -> r = 5;
                case "zhuoyue" -> r = 25;
                case "youxiu"  -> r = 50;
                case "feiwu"   -> r = 95;
                default -> r = random.nextInt(100);
            }

            capability.setForcedTalent("");
        } else {
            r = random.nextInt(100);

            // ==================== 转生加成 ====================
            // 转生 = 重修一世，资质判定整体上移：每转生一次随机值 -16，
            // 于是「天才」概率 +16%/次，第 5 次转生就有 90%，卓越/优秀被挤掉，
            // 废物资质第一次转生后就不再出现。细则见 talentShiftOf。
            talentShift = talentShiftOf(capability.getZhuanshengshu());
            if (talentShift > 0) {
                r = Math.max(0, r - talentShift);
            }
        }

        // ⚠️ 先觉醒武魂，才能决定资质走哪一档：
        //    · 双生武魂（一次觉醒出两个，含吃了两枚精华的情况）→ 必天才
        //    · 天使武魂 → 必天才
        //    · 其余单武魂 → 按上面的强制值 / 随机值
        //    资质值决定起始等级 1 + 9 = 10 级。
        List<String> awakened = PlayerHunhuanAPI.awakenAtRitual(player, capability);
        boolean duo = awakened.size() >= 2;
        boolean isTianshi = awakened.contains(Wuhunname.tianshi);
        if (duo || isTianshi) {
            r = 0;
        }

        if (r < 10) {
            talentLevel = 9;
            talentName = "天才资质";
            color = ChatFormatting.GOLD;
            bonusHP = 100.0f;
            bonusAtk = 20.0f;
            bonusDef = 10.0f;
            sendGlobalAnnouncement(player);
        } else if (r < 40) {
            talentLevel = random.nextInt(2) + 7;
            talentName = "卓越资质";
            color = ChatFormatting.DARK_AQUA;
            bonusHP = 40.0f;
            bonusAtk = 8.0f;
            bonusDef = 4.0f;
        } else if (r < 90) {
            talentLevel = random.nextInt(3) + 4;
            talentName = "优秀资质";
            color = ChatFormatting.GREEN;
            bonusHP = 20.0f;
            bonusAtk = 4.0f;
            bonusDef = 2.0f;
        } else {
            talentLevel = random.nextInt(4);
            talentName = "废物资质";
            color = ChatFormatting.GRAY;
        }
        int finalLevel = 1 + talentLevel;
        applyGrowthAndBonus(capability, finalLevel, bonusHP, bonusAtk, bonusDef);

        // 先天资质额外最大精神力：一次性发放，不提示（用户明确不要提示）
        float talentJingshenBonus = talentMaxJingshenliBonus(talentLevel);
        if (talentJingshenBonus > 0.0f) {
            capability.setMaxjingshenli(capability.getMaxjingshenli() + talentJingshenBonus);
            capability.setJingshenli(capability.getJingshenli() + talentJingshenBonus);
        }

        AttributePoints.grantOnLevelUp(player, capability, finalLevel);
        ModTriggers.LEVEL_TRIGGER.trigger(player, finalLevel);

        capability.setXiantianTalent(talentLevel);

        player.sendSystemMessage(Component.literal("你的资质为：").append(Component.literal(talentName).withStyle(color))
                .append(" §f(先天等级: +" + talentLevel + ")"));
        syncAttributesToClient(player, capability);

        boolean triple = awakened.size() >= 3;
        if (!isTianshi) {
            if (triple) {
                player.sendSystemMessage(Component.literal(
                        "§d§l【三生武魂】§f三魂同生，" + String.join("§f、§d", awakened)
                                + " §f一息同醒 —— 万古难遇的资质，锁定为 §6天才资质§f！"));
            } else if (duo) {
                player.sendSystemMessage(Component.literal(
                        "§d§l【双生武魂】§f你天生双魂，" + String.join("§f、§d", awakened)
                                + " §f同时苏醒 —— 资质锁定为 §6天才资质§f！"));
            }
        }

        if (duo) {
            AchievementAPI.onAwakenDuo(player);
        }
        if (triple) {
            AchievementAPI.onAwakenTriple(player);
        }
        TianshiWuhun.maybeGrantTrial(player, capability);
    }
    private static void sendGlobalAnnouncement(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            Component message = Component.literal("§l§f【全服通知】§b恭喜玩家 §e" + player.getName().getString() + " §b觉醒了")
                    .append(Component.literal("天才资质").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                    .append("§b，真乃旷世奇才！让我们为他欢呼，期待他登顶巅峰！");

            server.getPlayerList().broadcastSystemMessage(message, false);
        }
    }

    private static void applyGrowthAndBonus(PlayerAttributeCapability capability, int targetLevel, float bHP, float bAtk, float bDef) {
        capability.setDengji(targetLevel);
        capability.setJingyan(0.0f);
        // ⚠️ 天赋等级也必须走「突破」的同一套公式逐级结算。
        //    旧代码这里用的是 i*0.5f 一类的小系数，导致天赋 +9 级反而比废物 +2 级少一大截
        //    （天才觉醒即 10 级，9 级的成长全被旧公式吞掉）。
        for (int i = 1; i <= targetLevel; i++) {
            applyPerLevelGrowth(capability, i);
        }
        capability.setMaxshengming(capability.getMaxshengming() + bHP);
        capability.setGongji(capability.getGongji() + bAtk);
        capability.setFangyu(capability.getFangyu() + bDef);
        capability.setShengming(capability.getMaxshengming());
        // 觉醒后按满精神力起步（旧代码是靠循环里加当前值凑满，现在统一由这里兜底）
        capability.setJingshenli(capability.getMaxjingshenli());
    }

    /**
     * 每一级的固定成长 —— <b>觉醒时的天赋等级批量升级</b>、后续突破、神位补级共用这一条公式。
     *
     * <p>抽出来的原因：以前觉醒、突破、神位补级各写一份系数，改了一处忘另一处就会出现
     * 「天赋越高属性越少」这种对不上的结果。</p>
     *
     * <p><b>成神之后（等级 ≥ {@link #GOD_LEVEL_THRESHOLD}）</b>：属性成长 = 原来那套 ×
     * {@link #GOD_LEVEL_GROWTH_MULTIPLIER}（不是换新公式）；「升级所需最大经验」仍按正常速度涨
     * —— 经验上限只在封神那一刻被 {@link #applyGodAscensionExpBoost} 一次性拉高。</p>
     *
     * @param level 本次结算的等级（突破时是 {@code newLevel}，觉醒批量时是 1..targetLevel）
     */
    public static void applyPerLevelGrowth(PlayerAttributeCapability capability, int level) {
        // 成神后：同一套系数乘一个小倍率（1.0 = 凡躯时期原样）
        float growth = level >= GOD_LEVEL_THRESHOLD ? GOD_LEVEL_GROWTH_MULTIPLIER : 1.0f;

        capability.setMaxshengming(capability.getMaxshengming() + (level * 1.4f) * 0.7f * growth);
        capability.setFangyu(capability.getFangyu() + (level * 0.3f) * 0.7f * growth);
        capability.setGongji(capability.getGongji() + (level * 0.5f) * 0.65f * growth);
        capability.setMaxjingshenli(capability.getMaxjingshenli() + (level * 2f) * 1.2f * growth);
        // 升级所需最大经验：始终按正常速度涨（封神那次的一次性 ×3 在 applyGodAscensionExpBoost 里）
        capability.setMaxjingyan(capability.getMaxjingyan() + (level * 1.4f) * 1.3f);

        capability.setShengming(capability.getShengming() + 1f);
        capability.setWuchuan(capability.getWuchuan() + 1f);
        capability.setShanbi(capability.getShanbi() + 1f);
        capability.setMingzhong(capability.getMingzhong() + 1f);
        capability.setKangbao(capability.getKangbao() + 1f);
    }

    /**
     * <b>封神收尾时调用</b>：把「升级所需最大经验」一次性 ×{@link #GOD_ASCENSION_EXP_MULTIPLIER}。
     *
     * <p>幂等：{@code GodExpBoostApplied} 为 true 时直接跳过，所以飞升动画被 debug 命令 /
     * 重复触发跑第二遍也不会再乘一次。标记落 NBT，转生重置，重修再封神可再拿。</p>
     *
     * <p>调用点：{@code GodInfo#finalizeAscension}（正常九考）、
     * {@code EggGodPath#ascendNow}（自创神位）。</p>
     */
    public static void applyGodAscensionExpBoost(ServerPlayer player, PlayerAttributeCapability capability) {
        if (capability == null || capability.isGodExpBoostApplied()) {
            return;
        }
        capability.setMaxjingyan(capability.getMaxjingyan() * GOD_ASCENSION_EXP_MULTIPLIER);
        capability.setGodExpBoostApplied(true);

        if (player != null) {
            SynsAPI.synsPlayerAttribute(player);
        }
    }

    /**
     * 先天资质等级 → <b>额外最大精神力</b>（获得资质时一次性发放，不提示）。
     *
     * <p>等级越高给得越多，用来体现天赋差距：天才(9) +200 … 废物(0) +0。</p>
     */
    public static float talentMaxJingshenliBonus(int talentLevel) {
        return switch (talentLevel) {
            case 9 -> 200.0f;
            case 8 -> 150.0f;
            case 7 -> 130.0f;
            case 6 -> 100.0f;
            case 5 -> 70.0f;
            case 4 -> 30.0f;
            case 3 -> 15.0f;
            case 2 -> 10.0f;
            case 1 -> 5.0f;
            default -> 0.0f;
        };
    }

    private static boolean attemptUpgrade(PlayerAttributeCapability capability) {
        int level = capability.getDengji();
        float baseRate = capability.getTupochenggonglv();
        float levelPenalty = level * 0.5f;
        float finalRate = Math.max(5.0f, baseRate - levelPenalty);
        return (random.nextFloat() * 100.0f) <= finalRate;
    }

    private static void processUpgradeFailure(ServerPlayer player, PlayerAttributeCapability capability) {
        capability.setTupochenggonglv(capability.getTupochenggonglv() + 1.0f);
        float realRate = getFinalSuccessRate(capability);
        float penalty = capability.getMaxjingyan() * 0.8f;
        capability.setJingyan(Math.max(0, capability.getJingyan() - penalty));
        player.sendSystemMessage(Component.literal("§c突破失败！心境磨砺，突破成功率：+1%"));
        SynsAPI.synsPlayerAttribute(player);
    }

    public static float getFinalSuccessRate(PlayerAttributeCapability cap) {
        int level = cap.getDengji();
        float extraRate = cap.getTupochenggonglv();
        float baseRate = 100.0f - (level * 0.5f);
        float finalRate = baseRate + extraRate;
        return Math.max(5.0f, Math.min(95.0f, finalRate));
    }

    public static void processSuccessfulUpgrade(ServerPlayer player, PlayerAttributeCapability capability, int newLevel) {
        capability.setDengji(newLevel);
        capability.setJingyan(0.0f);

        applyPerLevelGrowth(capability, newLevel);

        if (newLevel == 99) {
            sendDeityAnnouncement(player);
        }

        if (newLevel == 75) {
            checkGodGlimpseEntry(player, capability, newLevel);
        }

        AttributePoints.grantOnLevelUp(player, capability, newLevel);

        WuhunPermanent.clearSettledFlag(capability);
        WuhunPermanent.grantPermanentByLevel(player, capability);

        ModTriggers.LEVEL_TRIGGER.trigger(player, newLevel);

        // 天使武魂：到 70 级自动开天使神神考（内部幂等，已开过/已封神直接跳过）
        TianshiWuhun.maybeGrantTrial(player, capability);
    }

    /**
     * <b>不走突破判定</b>，直接连升 {@code levels} 级（天使武魂的奖励等级用）。
     *
     * <p>逐级调 {@link #processSuccessfulUpgrade} 而不是一次算总账，是为了让每一级该给的
     * 属性、属性点、成就触发器、武魂永久加成全部照常结算 —— 等价于玩家自己点了 10 次突破成功。</p>
     *
     * @param levels 想升几级；到 199 封顶自动停
     */
    public static void grantLevelsDirectly(ServerPlayer player, PlayerAttributeCapability capability, int levels) {
        for (int i = 0; i < levels && capability.getDengji() < 199; i++) {
            processSuccessfulUpgrade(player, capability, capability.getDengji() + 1);
        }
        SynsAPI.synsPlayerAttribute(player);
    }

    private static void checkGodGlimpseEntry(ServerPlayer player, PlayerAttributeCapability capability, int level) {
        if (level > 75 && capability.getXiantianTalent() >= 7) {
            if (!capability.hasActiveTask()) {
                player.sendSystemMessage(Component.literal("你感觉到虚空中有视线投射而来...通过某种行为来引起祂们的注意吧！"));
            }
        }
    }

    private static void syncAttributesToClient(ServerPlayer player, PlayerAttributeCapability capability) {
        CompoundTag nbtData = capability.serializeNBT();
        com.TovidY.kunluncontinent.network.server.SPacketPlayerAttribute packet =
                new com.TovidY.kunluncontinent.network.server.SPacketPlayerAttribute(player.getId(), nbtData);
        com.TovidY.kunluncontinent.network.NetworkHandler.INSTANCE.send(
                PacketDistributor.PLAYER.with(() -> player),
                packet
        );
    }

    public static void triggerUpgradeCheck(ServerPlayer player) {
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(capability -> {
            checkAndProcessUpgrade(player, capability);
        });
    }
}
package com.TovidY.kunluncontinent.capability.playerattributes;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 七宝琉璃塔 —— 第一个<b>纯辅助武魂</b>的特殊规则，唯一落点。
 *
 * <h3>一、吸环成长（和其他武魂完全不同）</h3>
 * <ul>
 *   <li>吸环到七宝琉璃塔时，{@code HunhuanWeakener} 的正常削弱结果<b>再打一大折</b>
 *       （保留 {@link #RING_STAT_KEEP_RATIO}）—— 所以战斗属性远低于其他武魂；</li>
 *   <li>被削掉的那部分，按一定比例折算成<b>最大精神力</b>返还（攻/防/生命三通道，
 *       见 {@link #JINGLI_PER_LOST_WUGONG} 等常数）。</li>
 * </ul>
 * <p>只在「这枚环归属的武魂」是七宝琉璃塔时生效 —— 环是加给当前开启武魂的，
 * 给其他武魂吸环既不削弱、也不加精神力。</p>
 *
 * <h3>二、等级死锁</h3>
 * <p>拥有七宝琉璃塔的玩家（不管武魂开没开、有几个武魂）等级锁死 79 级，
 * 拦截点在 {@code PlayerUpgradeSystem#isTupoDengji}。后续的特殊解除措施
 * （还没定）将来加在这里/那里。</p>
 *
 * <h3>数值调节</h3>
 * <p>削多狠、返多少全在下面三个常数，实测不平了直接改。</p>
 */
public final class QibaoliuliWuhun {

    /** 等级死锁线：拥有七宝琉璃塔的玩家无法突破到 80 级。 */
    public static final int LEVEL_LOCK = 79;

    /** 越级违规状态下，七宝琉璃塔武魂最多能吸收的魂环数。 */
    public static final int MAX_RINGS_WHILE_LOCKED = 7;

    /** persistentData：79 级限制是否已被解除（解锁机制还没定，见 {@link #unlockLevelLock}）。 */
    private static final String NBT_UNLOCKED = "KL_QibaoLv79Unlocked";

    /** 七宝琉璃塔吸环最终保留的比例（相对普通削弱结果）。0.20 = 只留 20%。 */
    public static final float RING_STAT_KEEP_RATIO = 0.20f;

    /** 削掉的物攻 → 最大精神力 的折算比例。 */
    public static final float JINGLI_PER_LOST_WUGONG = 0.08f;
    /** 削掉的防御 → 最大精神力 的折算比例。 */
    public static final float JINGLI_PER_LOST_WUFANG = 0.20f;
    /** 削掉的最大生命 → 最大精神力 的折算比例（生命数值太大，权重压低）。 */
    public static final float JINGLI_PER_LOST_HP = 0.0008f;

    private QibaoliuliWuhun() {
    }

    /** 玩家是否拥有七宝琉璃塔（不看开没开）。 */
    public static boolean hasWuhun(PlayerAttributeCapability cap) {
        return cap != null && cap.getWuhunListsname() != null
                && cap.getWuhunListsname().contains(Wuhunname.qibaoliulita);
    }

    /** 当前开启的武魂是否是七宝琉璃塔。 */
    public static boolean isActiveWuhun(PlayerAttributeCapability cap) {
        return cap != null && Wuhunname.qibaoliulita.equals(cap.getWuhunName());
    }

    // ==================================================================================
    //  越级违规状态（先靠别的武魂升到 80+ 再吃七宝精华）
    // ==================================================================================

    /** 79 级限制是否已被解除（解锁机制的落点）。 */
    public static boolean isLevelLockUnlocked(Player player) {
        return player != null && player.getPersistentData().getBoolean(NBT_UNLOCKED);
    }

    /**
     * 玩家是否处于<b>越级违规状态</b>：拥有七宝琉璃塔、等级已经超过 {@link #LEVEL_LOCK}、
     * 且 79 级限制还没被解除。
     *
     * <p>典型来源：先用别的武魂升到 80 级以上，再吃七宝琉璃塔武魂精华绕过死锁。
     * 处于这个状态时：</p>
     * <ul>
     *   <li>禁止升级（{@code PlayerUpgradeSystem#isTupoDengji}）；</li>
     *   <li>禁止完成神考（{@code PlayerAttributeCapability#checkTaskCompletion}）；</li>
     *   <li>七宝琉璃塔武魂最多吸 {@link #MAX_RINGS_WHILE_LOCKED} 个魂环
     *       （{@code PlayerHunhuanAPI#isXishouHunhuan}）。</li>
     * </ul>
     * <p>调用 {@link #unlockLevelLock(ServerPlayer)} 后以上限制全部失效。</p>
     */
    public static boolean isOverLevelLock(Player player, PlayerAttributeCapability cap) {
        if (player == null || cap == null) {
            return false;
        }
        return hasWuhun(cap) && cap.getDengji() > LEVEL_LOCK && !isLevelLockUnlocked(player);
    }

    /**
     * 【预留】解除七宝琉璃塔的 79 级限制。
     *
     * <p><b>解锁条件还没定</b> —— 将来定了之后，在对应触发点（物品 / 任务 / 神位等）
     * 调用本方法即可，不需要再改其它拦截点：解锁后「越级违规状态」判定自动变 false，
     * 升级 / 神考 / 魂环上限三处限制一起放开。</p>
     */
    public static void unlockLevelLock(ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (isLevelLockUnlocked(player)) {
            return;
        }
        player.getPersistentData().putBoolean(NBT_UNLOCKED, true);
        player.displayClientMessage(Component.literal("§d§l七宝琉璃塔的等级限制已解除！"), true);
    }

    /**
     * 吸环到七宝琉璃塔时的特殊结算：<b>就地</b>把普通削弱结果再打 {@link #RING_STAT_KEEP_RATIO} 折，
     * 并返回这次折掉的部分折算出的最大精神力。
     *
     * @param weakenedCap 已过 {@code HunhuanWeakener.weaken} + {@code WuhunAttributeProfile} 的环属性，
     *                    本方法直接在它上面乘算（调用方之后 add 进环列表）
     * @return 应返还的最大精神力（≥ 0）
     */
    public static float applySupportWeaken(MobAttributeCapability weakenedCap) {
        if (weakenedCap == null) {
            return 0f;
        }
        float keep = RING_STAT_KEEP_RATIO;
        float lostGong = weakenedCap.getGongji() * (1f - keep);
        float lostFang = weakenedCap.getFangyu() * (1f - keep);
        float lostHp = weakenedCap.getMaxshengming() * (1f - keep);

        weakenedCap.setWugong(weakenedCap.getGongji() * keep);
        weakenedCap.setWufang(weakenedCap.getFangyu() * keep);
        weakenedCap.setMaxshengming(weakenedCap.getMaxshengming() * keep);
        weakenedCap.setBaojilv(weakenedCap.getBaojilv() * keep);
        weakenedCap.setBaojishanghai(weakenedCap.getBaojishanghai() * keep);
        weakenedCap.setKangbao(weakenedCap.getKangbao() * keep);
        weakenedCap.setXixue(weakenedCap.getXixue() * keep);
        weakenedCap.setMingzhong(weakenedCap.getMingzhong() * keep);
        weakenedCap.setShanbi(weakenedCap.getShanbi() * keep);
        weakenedCap.setWuchuan(weakenedCap.getWuchuan() * keep);

        return lostGong * JINGLI_PER_LOST_WUGONG
                + lostFang * JINGLI_PER_LOST_WUFANG
                + lostHp * JINGLI_PER_LOST_HP;
    }

    /**
     * 吸环后把折算出的精神力发给玩家（上限 + 当前一起加，与天赋发放同口径）。
     */
    public static void grantJingliGain(ServerPlayer player, PlayerAttributeCapability cap, float gain) {
        if (gain <= 0f) {
            return;
        }
        cap.setMaxjingshenli(cap.getMaxjingshenli() + gain);
        cap.setJingshenli(cap.getJingshenli() + gain);
    }
}

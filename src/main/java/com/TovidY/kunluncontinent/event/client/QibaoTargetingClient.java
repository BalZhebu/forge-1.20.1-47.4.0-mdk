package com.TovidY.kunluncontinent.event.client;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSupport;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseBuffSkill;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.CPacketQibaoBuffTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * 七宝琉璃塔「临时增幅」的客户端选人（长按 V）。
 *
 * <h3>流程</h3>
 * <ul>
 *   <li>长按 V：若当前选中槽位是七宝 1~6 魂技（{@link BaseBuffSkill}）→ 进入选人模式；</li>
 *   <li>准心指着<b>非敌对</b>实体：屏幕右侧出现名称 + 3 秒进度条（{@link QibaoTargetHud}）；</li>
 *   <li>指满 {@link #DWELL_TICKS} 与一个人 → 发 {@link CPacketQibaoBuffTarget} 给服务端结算
 *       （扣精神力、上 30 秒增幅）；<b>不用松手</b>，可以继续指下一个；</li>
 *   <li>同一个目标只在指满时发一次（换目标再换回来才会重新计时）。</li>
 * </ul>
 *
 * <p>服务端在 {@code QibaoSupport.applyTemporary} 里复核一切。</p>
 */
public final class QibaoTargetingClient {

    /** 需要指满的时间：3 秒 = 60 tick。 */
    public static final int DWELL_TICKS = 60;
    /** V 按住多久才算「长按」：1.5 秒 = 30 tick（不够就是短按 → 正常开关技能）。 */
    public static final int HOLD_TICKS = 30;

    private static boolean aiming = false;
    /** 已按住但还没到长按阈值（< 1.5 秒松手 = 短按）。 */
    private static boolean holding = false;
    private static int holdTicks = 0;
    @Nullable
    private static LivingEntity target = null;
    private static int dwellTicks = 0;
    /** 已经发过包的目标 id（同一个目标不重复发）。 */
    private static int doneTargetId = -1;

    private QibaoTargetingClient() {
    }

    public static boolean isAiming() {
        return aiming;
    }

    /** 是否处于「按住 V 但还没到 1.5 秒」的待判状态。 */
    public static boolean isHolding() {
        return holding;
    }

    @Nullable
    public static LivingEntity getTarget() {
        return target;
    }

    /** 0~1 的进度（HUD 用）。 */
    public static float getProgress() {
        return Math.min(1.0F, dwellTicks / (float) DWELL_TICKS);
    }

    /** 该目标是否不吃增幅（敌对）—— HUD 用于显示红色提示。 */
    public static boolean targetIsHostile() {
        return target instanceof Enemy;
    }

    /**
     * V 按下且当前选中槽位是七宝增益：开始计时（<b>不立刻进入选人</b>）。
     * 松手时若还没满 {@link #HOLD_TICKS}，调用方按短按走普通释放。
     */
    public static void beginHold() {
        holding = true;
        holdTicks = 0;
    }

    /** 按住期间每 tick 调一次：满 {@link #HOLD_TICKS} 才进入选人模式。 */
    public static void tickHold() {
        if (!holding) {
            return;
        }
        holdTicks++;
        if (holdTicks >= HOLD_TICKS) {
            holding = false;
            aiming = true;
            target = null;
            dwellTicks = 0;
            doneTargetId = -1;
        }
    }

    /** 短按松手：结束待判状态（调用方负责发普通释放包）。 */
    public static void endHold() {
        holding = false;
        holdTicks = 0;
    }

    /** 选人中每 tick：拾取目标、累计进度、指满发一次包。 */
    public static void clientTick(Minecraft mc) {
        if (!aiming) {
            return;
        }
        LivingEntity newTarget = pickTarget(mc);
        if (newTarget != target) {
            target = newTarget;
            dwellTicks = 0;
            if (newTarget == null || newTarget.getId() != doneTargetId) {
                doneTargetId = -1;
            }
        }
        if (target == null || targetIsHostile()) {
            return;
        }
        if (target.getId() == doneTargetId) {
            return;   // 已经施放过，等换目标
        }
        dwellTicks++;
        if (dwellTicks >= DWELL_TICKS) {
            doneTargetId = target.getId();
            dwellTicks = DWELL_TICKS;
            NetworkHandler.INSTANCE.sendToServer(new CPacketQibaoBuffTarget(target.getId()));
        }
    }

    /** V 松开 / 打开界面：退出选人模式（不发释放包）。 */
    public static void endAiming() {
        aiming = false;
        holding = false;
        holdTicks = 0;
        target = null;
        dwellTicks = 0;
        doneTargetId = -1;
    }

    public static void cancelIfInvalid(Minecraft mc) {
        if ((aiming || holding) && (mc.player == null || mc.level == null || mc.screen != null)) {
            endAiming();
        }
    }

    // ==================================================================================

    /** 当前选中槽位是否是七宝 1~6 增益（KeyMappingInit 用）。 */
    public static boolean isQibaoBuffSelected(LocalPlayer player) {
        PlayerAttributeCapability cap = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).orElse(null);
        if (cap == null || !Wuhunname.qibaoliulita.equals(cap.getWuhunName())) {
            return false;
        }
        int slot = cap.getSelectedSkillSlot();
        return QibaoSupport.buffSkillAt(cap, slot) != null;
    }

    /** 准心拾取（20 格内、命中框放宽）。 */
    @Nullable
    private static LivingEntity pickTarget(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            return null;
        }
        double range = QibaoSupport.TEMP_RANGE;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(range));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);

        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : level.getEntities(player, searchBox,
                e -> e instanceof LivingEntity living
                        && living != player
                        && living.isAlive()
                        && !living.isSpectator()
                        && player.distanceTo(living) <= range)) {
            double distance = player.distanceTo(e);
            AABB hitbox = e.getBoundingBox().inflate(Math.max(0.6, distance * 0.04));
            var hit = hitbox.clip(eye, end);
            if (hit.isPresent()) {
                double d = eye.distanceToSqr(hit.get());
                if (d < bestDist) {
                    bestDist = d;
                    best = (LivingEntity) e;
                }
            }
        }
        return best;
    }
}

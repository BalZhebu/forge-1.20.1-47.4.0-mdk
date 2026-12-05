package com.TovidY.kunluncontinent.event.client;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.lang.reflect.Method;

/**
 * 单体魂技「锁定释放」的客户端瞄准状态。
 *
 * <h3>交互流程</h3>
 * <ul>
 *   <li><b>长按 V</b>：进入瞄准模式，每刻按准心在 {@link BaseSkillItem#TARGETING_RANGE}（7 格）内
 *       拾取一个生物 —— 命中框放宽 0.6 格，<b>不需要贴脸</b>；被选中的生物挂上原版
 *       发光边框（纯客户端视觉标志，不同步服务端）。
 *       松开 V 才发 {@link CPacketReleaseSkill}（带目标 ID），服务端校验后释放；</li>
 *   <li><b>点按 V</b>：进入不到一整 tick 的瞄准（或亚 tick 内按下即松开），
 *       此时走 {@link #quickPickTargetId(Minecraft)} 立即拾取准心目标一并发包 ——
 *       同样是「选中准心所指的生物释放」。</li>
 * </ul>
 *
 * <h3>🚨 发光边框为什么走反射 {@code setSharedFlag(6, ...)}，不能用 {@code setGlowingTag}</h3>
 * <p>1.20.1 的 {@code Entity#setGlowingTag} 实现是
 * {@code hasGlowingTag = tag; setSharedFlag(6, isCurrentlyGlowing());}，而
 * {@code isCurrentlyGlowing()} 在<b>客户端</b>分支读的是共享标志位 6 —— 调用那一刻还是 false，
 * 于是客户端 {@code setGlowingTag(true)} 实际写入的是 {@code setSharedFlag(6, false)}，
 * <b>永远点不亮</b>（该方法的设计路径是服务端 NBT）。必须反射直接翻标志位 6，
 * {@code isCurrentlyGlowing()}（客户端读 flag 6）才返回 true，原版描边渲染才走 outline 通道。</p>
 *
 * <p>⚠️ {@code setSharedFlag} 是 protected，且生产环境（SRG 映射）下方法名叫 {@code m_20115_}，
 * 两个名字都试。服务端实体数据同步包会整字节覆盖标志位 → 每刻重刷兜底。</p>
 *
 * <h3>为什么客户端要自己镜像「当前选中槽位」</h3>
 * <p>选中槽位（{@code selectedSkillIndexMap}）刻意不进 NBT，服务端没有任何 S2C 同步。
 * 客户端判断「当前选中的魂技是不是单体」靠的是客户端 capability 里的同名表 ——
 * 所以所有会改选中槽位的客户端入口（R 短按轮换、快捷键直发、轮盘点击）
 * 必须同步调用 {@link #mirrorCycleSelection(Minecraft)} / {@link #mirrorDirectSelection(Minecraft, int)}
 * / {@link #mirrorWheelSelection(Minecraft, int)}，让客户端表与服务端保持一致。</p>
 *
 * <p>⚠️ 服务端会用与客户端相同的距离 + 0.5 容差复验目标，客户端传什么都无法越权命中。</p>
 */
public final class SkillTargetingClient {

    /** 是否处于「长按瞄准中」。 */
    private static boolean aiming = false;

    /** 当前被发光边框标亮的生物（客户端实例）。 */
    @Nullable
    private static LivingEntity highlighted = null;

    /** {@code Entity#setSharedFlag(int, boolean)} 的反射句柄（protected + 生产环境 SRG 名）。 */
    @Nullable
    private static Method setSharedFlagMethod = null;

    private SkillTargetingClient() {
    }

    public static boolean isAiming() {
        return aiming;
    }

    // ==================================================================================
    //  V 键流程（由 KeyMappingInit 在 ClientTickEvent.END 里驱动）
    // ==================================================================================

    /**
     * V 按下：若「当前选中槽位的魂技」是单体魂技，进入瞄准模式（返回 true，
     * 调用方就不要立即发包释放了）；否则返回 false，走原来的立即释放路径。
     */
    public static boolean tryBeginAiming(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null) {
            return false;
        }
        if (!isSelectedSkillSingleTarget(player)) {
            return false;
        }
        aiming = true;
        return true;
    }

    /** 瞄准中每刻：按准心拾取目标并维护发光边框。 */
    public static void clientTick(Minecraft mc) {
        if (!aiming) {
            return;
        }
        updateHighlight(pickTarget(mc));
    }

    /**
     * V 松开：结算锁定释放 —— 发 {@link CPacketReleaseSkill}（带目标 ID）并清掉发光边框。
     */
    public static void endAiming(Minecraft mc) {
        int targetId = -1;
        if (highlighted != null && highlighted.isAlive()) {
            targetId = highlighted.getId();
        }
        cancelAiming();
        if (mc.player != null) {
            NetworkHandler.INSTANCE.sendToServer(new CPacketReleaseSkill(targetId));
        }
    }

    /**
     * 瞄准过程中打开了界面 / 退出世界 → 静默取消（不发释放包）。
     */
    public static void cancelIfInvalid(Minecraft mc) {
        if (aiming && (mc.player == null || mc.level == null || mc.screen != null)) {
            cancelAiming();
        }
    }

    /** 强制复位瞄准状态（离开世界等场景）。 */
    public static void resetAiming() {
        cancelAiming();
    }

    private static void cancelAiming() {
        aiming = false;
        if (highlighted != null) {
            setGlowFlag(highlighted, false);
            highlighted = null;
        }
    }

    /**
     * 点按 V 的亚 tick 兜底：来不及进入瞄准就松开时，立刻拾取一次准心目标。
     *
     * <p>非单体魂技恒返回 {@code -1}（服务端当没锁目标处理，行为与旧版完全一致）。</p>
     */
    public static int quickPickTargetId(Minecraft mc) {
        if (mc.player == null || mc.level == null || !isSelectedSkillSingleTarget(mc.player)) {
            return -1;
        }
        LivingEntity target = pickTarget(mc);
        return target != null ? target.getId() : -1;
    }

    // ==================================================================================
    //  选中槽位镜像（见类注释）
    // ==================================================================================

    /** R 短按轮换：客户端本地把选中槽位 +1（模 9），与服务端 CPacketCycleSkill 行为一致。 */
    public static void mirrorCycleSelection(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap ->
                cap.setSelectedSkillSlot((cap.getSelectedSkillSlot() + 1) % 9));
    }

    /** 快捷键直发槽位：客户端本地记下该槽位。 */
    public static void mirrorDirectSelection(Minecraft mc, int slot) {
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap ->
                cap.setSelectedSkillSlot(slot));
    }

    /** 轮盘点击槽位：客户端本地记下该槽位。 */
    public static void mirrorWheelSelection(Minecraft mc, int slot) {
        mirrorDirectSelection(mc, slot);
    }

    // ==================================================================================
    //  内部实现
    // ==================================================================================

    private static boolean isSelectedSkillSingleTarget(LocalPlayer player) {
        return selectedSingleTargetSkill(player) != null;
    }

    /**
     * 当前选中槽位的单体魂技（非单体 / 空槽 / 武魂未开 → null）。
     *
     * <p>⚠️ 不能用 {@code LazyOptional.map(...)}：武魂没开时 {@code getWuhunName()}
     * 返回 {@code null}，而 {@code map} 的 lambda 里返回 null 会直接
     * {@code Objects.requireNonNull} 崩（已踩，2026-11-28 崩溃报告）。</p>
     */
    @Nullable
    private static BaseSkillItem selectedSingleTargetSkill(LocalPlayer player) {
        var lazy = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY);
        if (!lazy.isPresent()) {
            return null;
        }
        PlayerAttributeCapability cap = lazy.orElse(null);
        if (cap == null) {
            return null;
        }
        String wuhun = cap.getWuhunName();
        if (wuhun == null) {
            return null;
        }
        BaseSkillItem[] skills = cap.getWuhunSkillsMap().get(wuhun);
        if (skills == null) {
            return null;
        }
        int slot = cap.getSelectedSkillSlot();
        if (slot < 0 || slot >= skills.length || skills[slot] == null) {
            return null;
        }
        BaseSkillItem skill = skills[slot];
        return skill.isSingleTarget() ? skill : null;
    }

    /**
     * 准心拾取：从眼睛沿视线打一条「当前单体技锁定距离」长的射线，
     * 与放宽的实体命中框求交，取最近的一个活体。
     *
     * <p>命中框放宽量随距离增大（近距离 0.6 格，远距离按距离的 4%）——
     * 不需要贴脸，超远距离单体技（霸皇枪 100 格）也能容忍准心略有偏差。</p>
     */
    @Nullable
    private static LivingEntity pickTarget(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            return null;
        }
        BaseSkillItem skill = selectedSingleTargetSkill(player);
        if (skill == null) {
            return null;
        }
        float range = skill.getTargetingRange();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(range));
        AABB searchBox = player.getBoundingBox()
                .expandTowards(look.scale(range))
                .inflate(1.0);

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

    private static void updateHighlight(@Nullable LivingEntity newTarget) {
        if (newTarget == highlighted) {
            // 每刻重刷一遍：防服务端实体数据同步包把标志位 6 冲掉
            if (highlighted != null) {
                setGlowFlag(highlighted, true);
            }
            return;
        }
        if (highlighted != null) {
            setGlowFlag(highlighted, false);
        }
        highlighted = newTarget;
        if (highlighted != null) {
            setGlowFlag(highlighted, true);
        }
    }

    // ==================================================================================
    //  发光标志位（反射 setSharedFlag(6, ...)，见类注释）
    // ==================================================================================

    private static void setGlowFlag(Entity entity, boolean glow) {
        try {
            if (setSharedFlagMethod == null) {
                setSharedFlagMethod = resolveSetSharedFlag();
                if (setSharedFlagMethod == null) {
                    return;
                }
            }
            setSharedFlagMethod.invoke(entity, 6, glow);
        } catch (Throwable ignored) {
            // 反射失败保持沉默：发光只是视觉辅助，不影响技能结算
        }
    }

    @Nullable
    private static Method resolveSetSharedFlag() {
        // dev 环境是 mojmap 名；生产环境（SRG）叫 m_20115_
        for (String name : new String[]{"setSharedFlag", "m_20115_"}) {
            try {
                Method m = Entity.class.getDeclaredMethod(name, int.class, boolean.class);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}

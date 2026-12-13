package com.TovidY.kunluncontinent.render;

import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.server.S2CSkillNotifyPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.PacketDistributor;

/**
 * 伤害数字指示器的<b>双端安全入口</b> —— 服务端代码一律调这里，不要直接调
 * {@link DamageIndicatorRenderer}。
 *
 * <h3>为什么不许直接调（2026-12-13 专用服崩溃的根因）</h3>
 * <p>{@code DamageIndicatorRenderer} 是 {@code Dist.CLIENT} 类，import 了
 * {@code net.minecraft.client.renderer.MultiBufferSource} 等客户端专属类。
 * 服务端战斗事件（{@code LivingHurtEvent}）直接调用它时，JVM 执行到
 * {@code invokestatic} 才会解析目标类 → 专用服务器上没有客户端类 →
 * {@code NoClassDefFoundError} 崩服（玩家攻击怪物必崩）。</p>
 *
 * <h3>双端分发</h3>
 * <ul>
 *   <li><b>客户端进程（单机 / 客户端线程）</b>：直接塞静态列表 ——
 *       单机的 {@code LivingHurtEvent} 也是在服务端线程触发的，同 JVM 共享列表、
 *       客户端每帧渲染，这是原设计的口径；</li>
 *   <li><b>专用服务器</b>：改发 {@link S2CSkillNotifyPacket} 广播给 64 格内玩家
 *       （和 {@code TowerSkillNotifier} 同一条通道）——
 *       修复了「伤害显示模式 2（世界坐标数字）在多人服务器上完全看不到」的问题。</li>
 * </ul>
 *
 * <h3>守卫为什么有效（guarded reference 模式）</h3>
 * <p>{@code DamageIndicatorRenderer} 的引用在 {@code if} 分支内 —— 专用服务器进程
 * 永远不执行这条 {@code invokestatic}，JVM 就永远不会解析这个类。判定用
 * {@code FMLEnvironment.dist} 而不是 {@code level.isClientSide}：后者在单机的
 * 服务端线程上也是 {@code false}，会把单机的数字也杀掉。</p>
 */
public final class DamageIndicators {

    /** 专用服广播半径（格），与 {@code TowerSkillNotifier} 一致。 */
    private static final double BROADCAST_RANGE = 64.0D;

    private DamageIndicators() {
    }

    /**
     * 显示一条世界坐标数字（伤害 / 治疗 / 反伤 / 闪避等）。
     *
     * @param level 当前战斗所在维度（用于专用服的广播）
     * @param text  显示文本（如 "1,234" / "+56" / "反伤 78"）
     * @param color ARGB 颜色
     * @param pos   世界坐标（数字出现的位置）
     */
    public static void add(Level level, String text, int color, Vec3 pos) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            // 专用服务器：广播给 64 格内玩家，让每个客户端自己渲染
            if (level == null || level.isClientSide() || level.players().isEmpty()) {
                return;
            }
            NetworkHandler.INSTANCE.send(
                    PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(
                            pos.x, pos.y, pos.z, BROADCAST_RANGE, level.dimension())),
                    new S2CSkillNotifyPacket(text, color, pos));
            return;
        }
        DamageIndicatorRenderer.addIndicator(text, color, pos);
    }
}

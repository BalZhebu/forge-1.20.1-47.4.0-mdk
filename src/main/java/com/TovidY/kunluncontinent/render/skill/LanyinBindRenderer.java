package com.TovidY.kunluncontinent.render.skill;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.potion.ModEffects;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 蓝银皇三种「挂在实体身上」的持续特效（真正的三维几何，非平面法阵）：
 *
 * <ul>
 *   <li>{@code LANYIN_VINE_BIND}（一魂技缠绕）：<b>绿色枝条螺旋缠住目标</b> ——
 *       三股主藤绕身体两圈、带小分叉刺；</li>
 *   <li>{@code LANYIN_WEB_BIND}（三魂技蛛网）：<b>绿色蛛网包裹目标</b> ——
 *       三圈网环 + 八股绕身网线，把整个人罩在网笼里；</li>
 *   <li>{@code MIRROR_SHIELD}（八魂技邪魔镜）：<b>镜面穹顶护盾</b> ——
 *       经纬线织成的半透明球壳，缓慢起伏呼吸。</li>
 * </ul>
 *
 * <h3>为什么用「标记 MobEffect + 客户端扫描」而不是发包</h3>
 * <p>三个效果都要<b>跟着实体动、持续存在、随状态消失</b>。MobEffect 天然具备这些语义
 * （服务端挂上就同步、时长到就消失、换维度自动重建），客户端每帧扫一遍
 * {@code entitiesForRendering()} 即可 —— 和 {@code JinguChainRenderer} 同一套做法。</p>
 *
 * <p>⚠️ 上面「服务端挂上就同步」只对<b>玩家自己</b>成立：原版<b>不下发生物身上的 MobEffect</b>
 * （见 {@code S2CBindTargetsPacket}）。所以三个标记在客户端还要查服务端每 10 tick 推来的
 * {@link BindTargets} id 快照 —— 否则绿藤 / 蛛网 / 护盾挂在生物身上永远不显示。</p>
 *
 * <p>⚠️ 顶点坐标口径：世界坐标 - 相机坐标；ModelViewMat 必须手动设成相机矩阵
 * （见 {@link SkillEffectRenderer} 类注释第 2 条，这里照抄了那套 push/set/apply）。</p>
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LanyinBindRenderer {

    /** 超过这个距离不画（省顶点）。 */
    private static final double MAX_DISTANCE = 64.0D;

    private static final int VINE_CORE = 0x8CFFC4;
    private static final int VINE_DARK = 0x0F5B3C;
    private static final int WEB_CORE = 0xA8FFD0;
    private static final int SHIELD_CORE = 0x7CE8FF;
    private static final int SHIELD_DARK = 0x0B3A4A;

    private LanyinBindRenderer() {
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        float pt = event.getPartialTick();
        long time = level.getGameTime();
        float seconds = (time + pt) / 20.0F;

        boolean any = false;
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity le && hasAnyMarker(le, time)
                    && le.distanceToSqr(cam) <= MAX_DISTANCE * MAX_DISTANCE) {
                any = true;
                break;
            }
        }
        if (!any) {
            return;
        }

        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.last().pose().set(event.getPoseStack().last().pose());
        RenderSystem.applyModelViewMatrix();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        try {
            BufferBuilder buf = Tesselator.getInstance().getBuilder();
            buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (Entity e : level.entitiesForRendering()) {
                if (!(e instanceof LivingEntity living) || !hasAnyMarker(living, time)) {
                    continue;
                }
                if (living.distanceToSqr(cam) > MAX_DISTANCE * MAX_DISTANCE) {
                    continue;
                }
                double ex = Mth.lerp(pt, living.xOld, living.getX());
                double ey = Mth.lerp(pt, living.yOld, living.getY());
                double ez = Mth.lerp(pt, living.zOld, living.getZ());
                float w = living.getBbWidth();
                float h = living.getBbHeight();

                if (hasMarker(living, ModEffects.LANYIN_VINE_BIND.get(), BindTargets.Kind.VINE, time)) {
                    appendVines(buf, cam, ex, ey, ez, w, h, seconds);
                }
                if (hasMarker(living, ModEffects.LANYIN_WEB_BIND.get(), BindTargets.Kind.WEB, time)) {
                    appendWeb(buf, cam, ex, ey, ez, w, h, seconds);
                }
                if (hasMarker(living, ModEffects.MIRROR_SHIELD.get(), BindTargets.Kind.SHIELD, time)) {
                    appendShield(buf, cam, ex, ey, ez, w, h, seconds);
                }
            }
            BufferUploader.drawWithShader(buf.end());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    /**
     * 三种标记任一存在就画（用于「整帧有没有活干」的短路判断）。
     *
     * <p>⚠️ {@code hasEffect} 对<b>生物</b>恒为 false（原版不下发它们的 MobEffect），
     * 所以还要看服务端推来的 {@link BindTargets} 快照。</p>
     */
    private static boolean hasAnyMarker(LivingEntity entity, long gameTime) {
        return hasMarker(entity, ModEffects.LANYIN_VINE_BIND.get(), BindTargets.Kind.VINE, gameTime)
                || hasMarker(entity, ModEffects.LANYIN_WEB_BIND.get(), BindTargets.Kind.WEB, gameTime)
                || hasMarker(entity, ModEffects.MIRROR_SHIELD.get(), BindTargets.Kind.SHIELD, gameTime);
    }

    /** 单个标记：本地效果（玩家自己）或服务端快照（生物）。 */
    private static boolean hasMarker(LivingEntity entity, MobEffect effect,
                                     BindTargets.Kind kind, long gameTime) {
        return entity.hasEffect(effect) || BindTargets.contains(kind, entity.getId(), gameTime);
    }

    // ==================================================================================
    //  一魂技：绿色枝条螺旋缠绕
    // ==================================================================================

    private static void appendVines(BufferBuilder buf, Vec3 cam,
                                    double cx, double cy, double cz,
                                    float width, float height, float time) {
        double baseRadius = width * 0.62 + 0.12;
        float alpha = 0.92F;
        int strands = 3;
        int segments = 11;
        double turns = 1.9;

        for (int s = 0; s < strands; s++) {
            double phase = s * (Math.PI * 2.0 / strands) + time * 0.35;
            // 每股藤从脚到肩，慢慢往上爬
            double yFrom = 0.10 + 0.02 * s;
            double yTo = 0.95 - 0.02 * s;
            Vec3 prev = null;
            for (int i = 0; i <= segments; i++) {
                double t = (double) i / segments;
                double angle = phase + t * Math.PI * 2.0 * turns;
                double radius = baseRadius * (1.0 + 0.10 * Math.sin(t * 9 + phase));
                double y = cy + height * (yFrom + (yTo - yFrom) * t);
                Vec3 point = LanyinGeometry.helixPoint(cx, cy, cz, y - cy, radius, angle);
                if (prev != null) {
                    float r = 0.085F;
                    LanyinGeometry.limb(buf, cam, prev, point, r, r * 0.94F, VINE_CORE, alpha);
                    LanyinGeometry.limb(buf, cam, prev, point, r * 0.50F, r * 0.45F, VINE_DARK, alpha * 0.9F);
                    // 每隔一段甩一根小枝刺，枝条感的关键
                    if (i % 3 == 0) {
                        Vec3 out = new Vec3(Math.cos(angle), 0, Math.sin(angle)).scale(0.16)
                                .add(0, 0.12, 0);
                        LanyinGeometry.limb(buf, cam, point, point.add(out), 0.026F, 0.006F, VINE_CORE, alpha * 0.9F);
                    }
                }
                prev = point;
            }
        }
    }

    // ==================================================================================
    //  三魂技：绿色蛛网包裹
    // ==================================================================================

    private static void appendWeb(BufferBuilder buf, Vec3 cam,
                                  double cx, double cy, double cz,
                                  float width, float height, float time) {
        double radius = width * 0.66 + 0.14;
        float alpha = 0.88F;
        double[] heights = {0.22, 0.52, 0.82};

        // 三圈网环
        for (double yRatio : heights) {
            double y = cy + height * yRatio;
            int points = 12;
            Vec3 prev = null;
            Vec3 first = null;
            for (int i = 0; i <= points; i++) {
                double angle = Math.PI * 2.0 * i / points + time * 0.06;
                Vec3 point = LanyinGeometry.helixPoint(cx, cy, cz, y - cy, radius, angle);
                if (prev != null) {
                    LanyinGeometry.limb(buf, cam, prev, point, 0.034F, 0.034F, WEB_CORE, alpha);
                } else {
                    first = point;
                }
                prev = point;
            }
            if (first != null) {
                LanyinGeometry.limb(buf, cam, prev, first, 0.034F, 0.034F, WEB_CORE, alpha);
            }
        }

        // 八股绕身网线（从下环绕到上环，微微螺旋 → 网笼感）
        int strands = 8;
        for (int s = 0; s < strands; s++) {
            double angle0 = Math.PI * 2.0 * s / strands;
            Vec3 prev = null;
            for (int i = 0; i <= 6; i++) {
                double t = (double) i / 6;
                double y = cy + height * (0.18 + 0.68 * t);
                double angle = angle0 + t * 0.9 + time * 0.05;
                Vec3 point = LanyinGeometry.helixPoint(cx, cy, cz, y - cy, radius * 1.01, angle);
                if (prev != null) {
                    LanyinGeometry.limb(buf, cam, prev, point, 0.026F, 0.026F, WEB_CORE, alpha * 0.9F);
                }
                prev = point;
            }
        }
    }

    // ==================================================================================
    //  八魂技：镜面穹顶护盾
    // ==================================================================================

    private static void appendShield(BufferBuilder buf, Vec3 cam,
                                     double cx, double cy, double cz,
                                     float width, float height, float time) {
        double radius = Math.max(0.95, width * 0.95 + 0.55);
        double centerY = cy + height * 0.5;
        float pulse = 0.34F + 0.10F * Mth.sin(time * 2.6F);
        float alpha = pulse;

        // 经纬球壳：六条经线 + 四条纬线
        int meridians = 6;
        int latRings = 4;
        int sagittal = 10;

        for (int m = 0; m < meridians; m++) {
            double phi = Math.PI * 2.0 * m / meridians;
            Vec3 prev = null;
            for (int i = 0; i <= sagittal; i++) {
                double theta = Math.PI * i / sagittal;
                Vec3 point = new Vec3(
                        cx + Math.sin(theta) * Math.cos(phi) * radius,
                        centerY + Math.cos(theta) * radius,
                        cz + Math.sin(theta) * Math.sin(phi) * radius);
                if (prev != null) {
                    LanyinGeometry.limb(buf, cam, prev, point, 0.020F, 0.020F, SHIELD_CORE, alpha);
                    LanyinGeometry.limb(buf, cam, prev, point, 0.008F, 0.008F, SHIELD_DARK, alpha * 0.8F);
                }
                prev = point;
            }
        }

        for (int l = 1; l <= latRings; l++) {
            double theta = Math.PI * l / (latRings + 1);
            double ringRadius = Math.sin(theta) * radius;
            double y = centerY + Math.cos(theta) * radius;
            int points = 16;
            Vec3 prev = null;
            Vec3 first = null;
            for (int i = 0; i <= points; i++) {
                double phi = Math.PI * 2.0 * i / points + time * 0.12;
                Vec3 point = new Vec3(
                        cx + Math.cos(phi) * ringRadius, y, cz + Math.sin(phi) * ringRadius);
                if (prev != null) {
                    LanyinGeometry.limb(buf, cam, prev, point, 0.016F, 0.016F, SHIELD_CORE, alpha * 0.9F);
                } else {
                    first = point;
                }
                prev = point;
            }
            if (first != null) {
                LanyinGeometry.limb(buf, cam, prev, first, 0.016F, 0.016F, SHIELD_CORE, alpha * 0.9F);
            }
        }
    }
}

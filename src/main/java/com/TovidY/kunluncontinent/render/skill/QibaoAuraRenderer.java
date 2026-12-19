package com.TovidY.kunluncontinent.render.skill;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * 七宝琉璃塔的<b>增幅光环</b>（着色器版）：脚下贴地的<b>蓝色光环</b>，一个增幅一道。
 *
 * <h3>画在谁身上</h3>
 * <ul>
 *   <li><b>本地玩家</b>：读自己 capability 的 {@code qibaoAuraRings}（只同步给本人）；</li>
 *   <li><b>其他人 / 生物</b>：读 {@link QibaoAuraTargets} —— 服务端
 *       {@code QibaoAuraSync} 每 10 tick 推「实体 → 道数」快照，30 tick 过期。
 *       这样被增幅的目标也有环（之前只有施法者自己有，是 capability 只同步给 owner 导致的）。</li>
 * </ul>
 *
 * <h3>几何 / 着色器</h3>
 * <p>每道环就是一个水平四边形；{@code qibao_ring.vsh} 把顶点色 RG 当成局部 UV
 * （{@code ringUV ∈ [-1,1]²}），{@code qibao_ring.fsh} 在里面按半径裁出环带、
 * 按角度切出旋转符文段。全部目标塞进同一个 buffer、一次 draw。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QibaoAuraRenderer {

    private static final String SHADER_NAME = "qibao_ring";

    /** 最大环数（6 个增益开关 + 真身）。 */
    private static final int MAX_RINGS = 7;

    /** 本地玩家：最内层环半径（格）。 */
    private static final float INNER_RADIUS = 0.62F;
    /** 本地玩家：相邻两道环的半径差（格）。 */
    private static final float RADIUS_STEP = 0.17F;
    /** 其他人/生物：半径按碰撞箱算（半宽 + 余量），每道再往外扩。 */
    private static final float MOB_RADIUS_MARGIN = 0.16F;
    private static final float MOB_RADIUS_STEP = 0.15F;
    private static final float MOB_MIN_RADIUS = 0.45F;

    /** 各环相对脚底的高度（格）。 */
    private static final float BASE_LIFT = 0.03F;
    private static final float LIFT_STEP = 0.006F;
    /** 第 0 道环的角速度（弧度/秒），之后每道略快、方向交替。 */
    private static final float BASE_SPIN = 0.55F;
    private static final float SPIN_STEP = 0.1F;
    /** 最内层环的透明度，往外每道略淡。 */
    private static final float BASE_ALPHA = 0.85F;
    private static final float ALPHA_STEP = 0.035F;
    private static final float MIN_ALPHA = 0.55F;

    /**
     * fsh 的主环画在 ringUV 半径 0.82 处，四边形半边长 = 1 时对应 ringUV 半径 1。
     * 所以想让世界半径 = R，四边形半边长取 {@code R / 0.82}。
     */
    private static final float UV_RING_RADIUS = 0.82F;

    /** 与 {@code QibaoAuraSync} 保持一致。 */
    private static final double RANGE = 64.0D;

    private QibaoAuraRenderer() {
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || player.isSpectator()) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        float pt = event.getPartialTick();
        long gameTime = level.getGameTime();
        float time = (gameTime + pt) / 20.0F;

        // 本地玩家的道数：capability（自己施法时的开关状态）与服务端快照（被别人增幅时）取大
        int selfRings = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .resolve()
                .map(PlayerAttributeCapability::getQibaoAuraRings)
                .orElse(0);
        selfRings = Math.max(selfRings, QibaoAuraTargets.ringsOf(player.getId(), gameTime));
        selfRings = Math.min(selfRings, MAX_RINGS);

        List<LivingEntity> others = new ArrayList<>();
        double rangeSq = RANGE * RANGE;
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity living) || living == player) {
                continue;
            }
            if (living.distanceToSqr(cam) > rangeSq) {
                continue;
            }
            if (QibaoAuraTargets.ringsOf(living.getId(), gameTime) > 0) {
                others.add(living);
            }
        }

        if (selfRings <= 0 && others.isEmpty()) {
            return;
        }

        ShaderInstance shader = SkillShaders.get(SkillEffectRenderer.shader(SHADER_NAME));
        if (shader == null) {
            return;
        }

        // ---- uniform（只有全局的，颜色/图案全在 fsh）----
        SkillEffect.setUniform(shader, "Time", time);
        SkillEffect.setUniform(shader, "Intensity", 1.0F);

        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.last().pose().set(event.getPoseStack().last().pose());
        RenderSystem.applyModelViewMatrix();

        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        try {
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            if (selfRings > 0) {
                float px = (float) Mth.lerp(pt, player.xOld, player.getX());
                float py = (float) Mth.lerp(pt, player.yOld, player.getY());
                float pz = (float) Mth.lerp(pt, player.zOld, player.getZ());
                // 隐身时淡一点，避免和贴地层穿插太刺眼
                float alpha = player.isInvisible() ? 0.25F : 1.0F;
                appendRings(buffer, px, py, pz, cam, time, selfRings, INNER_RADIUS, RADIUS_STEP, alpha);
            }

            for (LivingEntity target : others) {
                int rings = Math.min(QibaoAuraTargets.ringsOf(target.getId(), gameTime), MAX_RINGS);
                if (rings <= 0) {
                    continue;
                }
                float tx = (float) Mth.lerp(pt, target.xOld, target.getX());
                float ty = (float) Mth.lerp(pt, target.yOld, target.getY());
                float tz = (float) Mth.lerp(pt, target.zOld, target.getZ());
                float inner = Math.max(MOB_MIN_RADIUS, target.getBbWidth() * 0.5F + MOB_RADIUS_MARGIN);
                float alpha = target.isInvisible() ? 0.3F : 0.9F;
                appendRings(buffer, tx, ty, tz, cam, time, rings, inner, MOB_RADIUS_STEP, alpha);
            }

            BufferUploader.drawWithShader(buffer.end());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    /** 给一个目标塞进 {@code rings} 道同心光环。 */
    private static void appendRings(BufferBuilder buffer, float px, float py, float pz, Vec3 cam,
                                    float time, int rings, float innerRadius, float radiusStep, float alphaScale) {
        for (int i = 0; i < rings; i++) {
            float radius = innerRadius + i * radiusStep;
            float cy = py + BASE_LIFT + i * LIFT_STEP;
            float half = radius / UV_RING_RADIUS;
            // 方向交替、速度递增 → 相邻两道环反向旋转，层次清楚
            float spin = time * (BASE_SPIN + i * SPIN_STEP) * ((i & 1) == 0 ? 1.0F : -1.0F);
            float alpha = Math.max(MIN_ALPHA, BASE_ALPHA - i * ALPHA_STEP) * alphaScale;
            // 变体号：第几道环 → fsh 里拉开符文段数与色相
            float tint = MAX_RINGS <= 1 ? 0.0F : (float) i / (MAX_RINGS - 1);

            float cos = Mth.cos(spin);
            float sin = Mth.sin(spin);

            // 四个角：局部 (u,v) ∈ [-1,1]²，旋转后乘半边出世界偏移；
            // 顶点色 RG = 局部 UV（0~1）、B = 变体号、A = 透明度 —— 见 qibao_ring.vsh
            addCorner(buffer, px, cy, pz, cam, cos, sin, half, -1.0F, -1.0F, tint, alpha);
            addCorner(buffer, px, cy, pz, cam, cos, sin, half, -1.0F, 1.0F, tint, alpha);
            addCorner(buffer, px, cy, pz, cam, cos, sin, half, 1.0F, 1.0F, tint, alpha);
            addCorner(buffer, px, cy, pz, cam, cos, sin, half, 1.0F, -1.0F, tint, alpha);
        }
    }

    /**
     * 一个角：(u,v) ∈ [-1,1]²，绕 Y 旋转 spin 后乘半边长，再减相机坐标。
     *
     * <p>顶点色 = {@code ((u+1)/2, (v+1)/2, tint, alpha)} —— RG 是局部 UV、
     * B 是这道环的变体号，见 {@code qibao_ring.vsh}。</p>
     */
    private static void addCorner(BufferBuilder buffer, float cx, float cy, float cz, Vec3 cam,
                                  float cos, float sin, float half, float u, float v,
                                  float tint, float alpha) {
        float lx = (u * cos - v * sin) * half;
        float lz = (u * sin + v * cos) * half;

        buffer.vertex(cx + lx - (float) cam.x, cy - (float) cam.y, cz + lz - (float) cam.z)
                .color((u + 1.0F) * 0.5F, (v + 1.0F) * 0.5F, tint, alpha)
                .endVertex();
    }
}

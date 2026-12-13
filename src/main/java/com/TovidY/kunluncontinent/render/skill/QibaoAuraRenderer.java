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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 七宝琉璃塔的<b>增益法阵</b>（着色器版）：玩家脚下贴地的两层<b>蓝色光环</b>。
 *
 * <h3>为什么是贴地法阵而不是光罩</h3>
 * <p>上一版画的是包住身体的圆柱面 —— 第一/第三人称都<b>挡视野</b>，已被否。
 * 现在改成平铺在脚下的光环（贴地，不占视线高度），
 * 两层反向旋转 + 断续符文段，既明显又不碍事。</p>
 *
 * <h3>几何 / 着色器</h3>
 * <p>每层就是一个水平四边形；{@code skill_ring.vsh} 把顶点色 RG 当成局部 UV
 * （{@code ringUV ∈ [-1,1]²}），{@code qibao_ring.fsh} 在里面按半径裁出环带、
 * 按角度切出旋转的符文段。两层塞进同一个 buffer、一次 draw。</p>
 *
 * <h3>状态</h3>
 * <p>capability 的 {@code qibaoAuraActive}（服务端 {@code QibaoAura} 维护，
 * 只在变化时同步）—— 和天使之翼一样<b>只画本地玩家</b>。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QibaoAuraRenderer {

    private static final String SHADER_NAME = "qibao_ring";

    /** 最大环数（6 个增益开关 + 真身）。 */
    private static final int MAX_RINGS = 7;

    /** 最内层环的世界半径（格）；每多一个增幅往外扩一道。 */
    private static final float INNER_RADIUS = 0.62F;
    /** 相邻两道环的半径差（格）。 */
    private static final float RADIUS_STEP = 0.17F;
    /** 各环相对脚底的高度（格）：都贴着地面，改的高度差只为防自己和自己z-fight。 */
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
        int rings = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .resolve()
                .map(PlayerAttributeCapability::getQibaoAuraRings)
                .orElse(0);
        if (rings <= 0) {
            return;
        }
        rings = Math.min(rings, MAX_RINGS);

        ShaderInstance shader = SkillShaders.get(SkillEffectRenderer.shader(SHADER_NAME));
        if (shader == null) {
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        float pt = event.getPartialTick();
        float time = (level.getGameTime() + pt) / 20.0F;

        // 位置帧间插值（走动时光环不抖）
        float px = (float) Mth.lerp(pt, player.xOld, player.getX());
        float py = (float) Mth.lerp(pt, player.yOld, player.getY());
        float pz = (float) Mth.lerp(pt, player.zOld, player.getZ());
        // 隐身时淡一点，避免和贴地层穿插太刺眼
        float globalAlpha = player.isInvisible() ? 0.25F : 1.0F;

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

            for (int i = 0; i < rings; i++) {
                // 内层小、外层大：每多一个增幅，就在外面多一圈
                float radius = INNER_RADIUS + i * RADIUS_STEP;
                float cy = py + BASE_LIFT + i * LIFT_STEP;
                float half = radius / UV_RING_RADIUS;
                // 方向交替、速度递增 → 相邻两道环反向旋转，层次清楚
                float spin = time * (BASE_SPIN + i * SPIN_STEP) * ((i & 1) == 0 ? 1.0F : -1.0F);
                float alpha = Math.max(MIN_ALPHA, BASE_ALPHA - i * ALPHA_STEP) * globalAlpha;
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

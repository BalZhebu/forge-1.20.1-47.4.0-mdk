package com.TovidY.kunluncontinent.render.skill.effect;

import com.TovidY.kunluncontinent.render.skill.LanyinGeometry;
import com.TovidY.kunluncontinent.render.skill.SkillEffect;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 蓝银皇五魂技「蓝银霸皇枪」：<b>一把真正用几何画出来的长枪飞向目标</b>。
 *
 * <h3>枪身结构（全部 POSITION_COLOR）</h3>
 * <ul>
 *   <li>枪杆：2.6 格长、直径 0.10 的三棱柱；</li>
 *   <li>枪头：0.55 格长的锥形四棱，最宽处 0.26；</li>
 *   <li>护环：枪头根部一圈小棱；</li>
 *   <li>红缨：枪尾两片渐变飘带。</li>
 * </ul>
 *
 * <p>飞行阶段：枪尖从施法者眼睛出发，沿直线在 0~{@value #FLY_PHASE} 的进度内飞到目标胸口，
 * 到位后微微前顶、停留，然后整把枪淡出。飞行途中枪身有轻微绕前轴的滚转。</p>
 */
@OnlyIn(Dist.CLIENT)
public class SpearEffect extends SkillEffect {

    private static final float FLY_PHASE = 0.55F;
    private static final int SHAFT = 0xCFEFFF;
    private static final int BLADE = 0x7CE8FF;
    private static final int TASSEL = 0xFF9EC4;

    public SpearEffect(int ownerEntityId, Vec3 target, float targetWidth,
                       long startTick, int durationTicks) {
        super(ownerEntityId, target, targetWidth, startTick, durationTicks);
    }

    @Override
    public void render(Vec3 cameraPos, long gameTime, float partialTick) {
        Entity owner = ownerEntity();
        if (owner == null) {
            return;
        }
        Vec3 start = new Vec3(
                Mth.lerp(partialTick, owner.xOld, owner.getX()),
                Mth.lerp(partialTick, owner.yOld, owner.getY()) + owner.getEyeHeight() - 0.2,
                Mth.lerp(partialTick, owner.zOld, owner.getZ()));
        Vec3 end = fallbackOrigin();
        Vec3 path = end.subtract(start);
        if (path.lengthSqr() < 1.0E-4) {
            return;
        }
        Vec3 dir = path.normalize();

        float progress = progress(gameTime, partialTick);
        float fly = Mth.clamp(progress / FLY_PHASE, 0.0F, 1.0F);
        // 飞行中略微过冲一点，然后回正（"钉进"目标的手感）
        double along = path.length() * fly + (fly > 0.98F ? 0.0 : 0.0);
        float fade = fly >= 1.0F
                ? Mth.clamp(1.0F - (progress - FLY_PHASE) / (1.0F - FLY_PHASE), 0.0F, 1.0F)
                : 1.0F;

        Vec3 tip = start.add(dir.scale(along));
        Vec3 side = LanyinGeometry.safePerp(dir);
        Vec3 up = dir.cross(side).normalize();

        // 飞行途中绕枪轴缓慢滚转
        double roll = (gameTime + partialTick) * 0.35;
        Vec3 rolled = side.scale(Math.cos(roll)).add(up.scale(Math.sin(roll)));
        Vec3 rolledUp = dir.cross(rolled).normalize();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        try {
            BufferBuilder buf = Tesselator.getInstance().getBuilder();
            buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            // ---- 枪头：从护环到枪尖的锥形四棱 ----
            Vec3 bladeBase = tip.subtract(dir.scale(0.55));
            LanyinGeometry.limb(buf, cameraPos, bladeBase, tip, 0.13F, 0.006F, BLADE, fade);

            // ---- 护环：枪头根部一个小棱环 ----
            Vec3 guardCenter = bladeBase.add(dir.scale(0.03));
            for (int i = 0; i < 4; i++) {
                double a0 = Math.PI * 2 * i / 4;
                Vec3 g0 = guardCenter.add(rolled.scale(Math.cos(a0) * 0.17))
                        .add(rolledUp.scale(Math.sin(a0) * 0.17));
                Vec3 g1 = g0.add(dir.scale(0.10));
                LanyinGeometry.limb(buf, cameraPos, g0, g1, 0.030F, 0.018F, SHAFT, fade);
            }

            // ---- 枪杆：2.6 格长，尾部略细 ----
            Vec3 shaftTail = bladeBase.subtract(dir.scale(2.6));
            LanyinGeometry.limb(buf, cameraPos, shaftTail, bladeBase, 0.042F, 0.055F, SHAFT, fade);
            // 杆上缠绳：三道短环
            for (int i = 0; i < 3; i++) {
                Vec3 c = shaftTail.add(dir.scale(0.55 + i * 0.5));
                Vec3 c2 = c.add(dir.scale(0.07));
                LanyinGeometry.limb(buf, cameraPos, c, c2, 0.062F, 0.062F, BLADE, fade * 0.8F);
            }

            // ---- 红缨：枪尾两片渐变飘带 ----
            Vec3 tasselEnd = shaftTail.subtract(dir.scale(0.42));
            LanyinGeometry.quadGradient(buf, cameraPos,
                    shaftTail.add(rolled.scale(0.045)), shaftTail.subtract(rolled.scale(0.045)),
                    tasselEnd.subtract(rolled.scale(0.16)), tasselEnd.add(rolled.scale(0.16)),
                    TASSEL, 0x5A0B22, fade * 0.9F);
            LanyinGeometry.quadGradient(buf, cameraPos,
                    shaftTail.add(rolledUp.scale(0.045)), shaftTail.subtract(rolledUp.scale(0.045)),
                    tasselEnd.subtract(rolledUp.scale(0.16)), tasselEnd.add(rolledUp.scale(0.16)),
                    TASSEL, 0x5A0B22, fade * 0.75F);

            BufferUploader.drawWithShader(buf.end());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}

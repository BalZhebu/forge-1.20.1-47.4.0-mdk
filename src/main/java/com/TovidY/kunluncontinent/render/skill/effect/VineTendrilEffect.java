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
 * 蓝银皇二魂技「穿刺」：<b>绿色枝条从施法者身上甩出、扎进目标体内</b>。
 *
 * <p>三条带刺的藤蔓同时生长：从施法者眼睛出发，沿微微抖动的曲线插进目标胸口，
 * 到达后短暂停留、尖端炸开一圈小枝，然后整条枝条快速枯萎消失。</p>
 *
 * <h3>参数约定</h3>
 * <ul>
 *   <li>{@code ownerEntityId} = 施法者（起点）；</li>
 *   <li>{@code origin} = 目标身上（终点，发包时取目标胸口坐标）；</li>
 *   <li>{@code radius} = 目标碰撞宽度（用于尖端张开程度）。</li>
 * </ul>
 */
@OnlyIn(Dist.CLIENT)
public class VineTendrilEffect extends SkillEffect {

    private static final int STRANDS = 3;
    private static final int SEGMENTS = 10;
    private static final int CORE = 0x8CFFC4;
    private static final int EDGE = 0x0F5B3C;
    /** 从 0 长到满的长度占比（其余时间停留 + 枯萎）。 */
    private static final float GROW_PHASE = 0.45F;

    public VineTendrilEffect(int ownerEntityId, Vec3 target, float targetWidth,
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
                Mth.lerp(partialTick, owner.yOld, owner.getY()) + owner.getEyeHeight() - 0.15,
                Mth.lerp(partialTick, owner.zOld, owner.getZ()));
        Vec3 end = fallbackOrigin();
        double distance = start.distanceTo(end);
        if (distance < 0.3) {
            return;
        }

        float progress = progress(gameTime, partialTick);
        float grow = Mth.clamp(progress / GROW_PHASE, 0.0F, 1.0F);
        float fade = progress < GROW_PHASE
                ? 1.0F
                : Mth.clamp(1.0F - (progress - GROW_PHASE) / (1.0F - GROW_PHASE), 0.0F, 1.0F);

        Vec3 dir = end.subtract(start).normalize();
        Vec3 side = LanyinGeometry.safePerp(dir);
        Vec3 up = dir.cross(side).normalize();
        float spread = Math.max(0.35F, radius());

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        try {
            BufferBuilder buf = Tesselator.getInstance().getBuilder();
            buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (int s = 0; s < STRANDS; s++) {
                appendStrand(buf, cameraPos, start, end, dir, side, up,
                        s, spread, grow, fade, gameTime + partialTick);
            }
            BufferUploader.drawWithShader(buf.end());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    private void appendStrand(BufferBuilder buf, Vec3 cam, Vec3 start, Vec3 end,
                              Vec3 dir, Vec3 side, Vec3 up, int index,
                              float spread, float grow, float fade, float time) {
        double total = start.distanceTo(end) * grow;
        float phase = time * 0.35F + index * 2.1F;
        double r = spread * (0.35 + 0.25 * index);

        Vec3 prev = start;
        for (int i = 1; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            double along = total * t;
            // 三段正弦做「藤蔓自己扭」的摆动
            double wobble = Math.sin(t * 7.0 + phase) * 0.16 * (1.0 - t * 0.55)
                    + Math.sin(t * 15.0 - phase * 1.7) * 0.05;
            Vec3 point = start
                    .add(dir.scale(along))
                    .add(side.scale(wobble))
                    .add(up.scale(wobble * 0.6 + r * (t - 0.5) * 0.4));

            float radiusA = 0.075F * (1.0F - (float) t * 0.55F);
            LanyinGeometry.limb(buf, cam, prev, point, radiusA, radiusA * 0.82F, CORE, fade);
            // 内芯：一条更暗更细的边，让枝条有厚度感
            LanyinGeometry.limb(buf, cam, prev, point, radiusA * 0.45F, radiusA * 0.36F, EDGE, fade * 0.8F);

            // 中段分枝：每两条主干在小枝位置甩出一根短刺
            if (i % 3 == 0 && t < 0.85) {
                Vec3 twigDir = side.scale(Math.sin(phase + i)).add(up.scale(Math.cos(phase + i * 1.3))).normalize();
                Vec3 tip = point.add(twigDir.scale(0.22 + 0.1 * Math.sin(t * 9)));
                LanyinGeometry.limb(buf, cam, point, tip, 0.035F, 0.008F, CORE, fade * 0.9F);
            }
            prev = point;
        }

        // 尖端：扎进体内的花苞（四个小三角面）
        if (grow >= 1.0F) {
            Vec3 tip = end;
            Vec3 a = tip.add(side.scale(0.12)).add(up.scale(0.10));
            Vec3 b = tip.add(side.scale(-0.12)).add(up.scale(0.10));
            Vec3 c = tip.add(up.scale(-0.14));
            LanyinGeometry.quad(buf, cam, tip, a, b, c, CORE, fade * 0.85F);
        }
    }
}

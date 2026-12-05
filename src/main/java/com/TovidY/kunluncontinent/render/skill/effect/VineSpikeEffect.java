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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 蓝银皇四魂技「蓝银突刺阵」：<b>从目标脚下钻出的藤蔓向上突刺</b>。
 *
 * <p>六根锥形藤蔓破土而出，越长越高、越往上越细并向外张开，尖端带一点回勾；
 * 升起后短暂挺立再快速枯萎。一个目标发包一个本特效（origin = 目标脚底）。</p>
 */
@OnlyIn(Dist.CLIENT)
public class VineSpikeEffect extends SkillEffect {

    private static final int SPIKES = 6;
    private static final int SEGMENTS = 6;
    private static final int CORE = 0x9FFFB0;
    private static final int EDGE = 0x0B3D2E;
    private static final float GROW_PHASE = 0.35F;

    public VineSpikeEffect(int ownerEntityId, Vec3 origin, float radius,
                           long startTick, int durationTicks) {
        super(ownerEntityId, origin, radius, startTick, durationTicks);
    }

    @Override
    public void render(Vec3 cameraPos, long gameTime, float partialTick) {
        float progress = progress(gameTime, partialTick);
        float grow = Mth.clamp(progress / GROW_PHASE, 0.0F, 1.0F);
        float fade = progress < GROW_PHASE
                ? 1.0F
                : Mth.clamp(1.0F - (progress - GROW_PHASE) / (1.0F - GROW_PHASE), 0.0F, 1.0F);
        if (fade <= 0.01F) {
            return;
        }

        Vec3 base = fallbackOrigin();
        float scale = Math.max(0.8F, radius());

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        try {
            BufferBuilder buf = Tesselator.getInstance().getBuilder();
            buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            float time = gameTime + partialTick;

            for (int i = 0; i < SPIKES; i++) {
                double angle = Math.PI * 2.0 * i / SPIKES + time * 0.002;
                float height = (1.5F + 0.55F * (i % 3)) * scale * grow;
                double radial = 0.22 * scale;
                float sway = (float) Math.sin(time * 0.25 + i) * 0.09F;

                Vec3 prev = new Vec3(
                        base.x + Math.cos(angle) * radial,
                        base.y,
                        base.z + Math.sin(angle) * radial);

                for (int k = 1; k <= SEGMENTS; k++) {
                    float t = (float) k / SEGMENTS;
                    double lean = 0.28 * t * t * scale;
                    Vec3 point = new Vec3(
                            prev.x + Math.cos(angle) * (lean * 0.35),
                            base.y + height * t,
                            prev.z + Math.sin(angle) * (lean * 0.35));
                    // 顶部朝外倾 + 缓慢摆动，才像"活的藤蔓"
                    Vec3 swayed = point.add(
                            new Vec3(Math.cos(angle) * sway * t, 0, Math.sin(angle) * sway * t));
                    float radiusA = 0.10F * scale * (1.0F - t * 0.75F);
                    LanyinGeometry.limb(buf, cameraPos, prev, swayed,
                            Math.max(0.012F, radiusA), Math.max(0.008F, radiusA * 0.55F), CORE, fade);
                    LanyinGeometry.limb(buf, cameraPos, prev, swayed,
                            Math.max(0.006F, radiusA * 0.4F), 0.004F, EDGE, fade * 0.75F);

                    // 侧枝小刺
                    if (k == 3 || k == 5) {
                        Vec3 twig = new Vec3(
                                Math.cos(angle + 1.2) * 0.16, 0.10, Math.sin(angle + 1.2) * 0.16);
                        LanyinGeometry.limb(buf, cameraPos, swayed, swayed.add(twig),
                                0.03F, 0.006F, CORE, fade * 0.9F);
                    }
                    prev = swayed;
                }
            }
            BufferUploader.drawWithShader(buf.end());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}

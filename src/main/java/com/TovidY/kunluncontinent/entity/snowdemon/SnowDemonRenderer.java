package com.TovidY.kunluncontinent.entity.snowdemon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 雪魔渲染器（GeckoLib）。
 *
 * <p>换掉原来的 {@code MobRenderer + HierarchicalModel}：模型 / 动画全部交给
 * {@link SnowDemonGeoModel}，这里负责两件事 —— 阴影大小、以及<b>按年限放大</b>。</p>
 *
 * <h3>为什么缩放写在 {@code preRender} 而不是 {@code scale()}</h3>
 * <p>{@code GeoEntityRenderer} 继承的是 {@code EntityRenderer}，<b>没有</b>
 * {@code LivingEntityRenderer#scale} 这个空实现钩子；GeckoLib 给的可覆写点是
 * {@code preRender}，它在「已经平移到实体坐标、转到模型朝向」之后、真正画模型之前调用，
 * 所以缩放绕的是<b>脚底原点</b>，放大后仍然站在地上。</p>
 *
 * <p>命中箱由 {@code SnowDemonEntity#getDimensions} 用<b>同一个</b>倍率放大，
 * 不会出现「看着很大、打不着」。</p>
 */
public class SnowDemonRenderer extends GeoEntityRenderer<SnowDemonEntity> {

    /** 阴影半径（按 1 倍体型、模型约 2.9 格高算；放大的个体阴影会略小一点，可忽略）。 */
    private static final float SHADOW_RADIUS = 0.8F;

    public SnowDemonRenderer(EntityRendererProvider.Context context) {
        super(context, new SnowDemonGeoModel());
        this.shadowRadius = SHADOW_RADIUS;
    }

    @Override
    public void preRender(PoseStack poseStack, SnowDemonEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        float scale = animatable.getDemonScale();
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    /**
     * 补回「身上的魂环」。
     *
     * <p>{@code RenderLivingEvent.Post} 只在 {@code LivingEntityRenderer} 里触发，
     * GeckoLib 的渲染器不会发 —— 换成 GeckoLib 后雪魔的魂环就没了。
     * 这里在 {@code super.render(...)} 之后手动画一次：那个时点的 PoseStack
     * 和 {@code RenderLivingEvent.Post} 是同一套空间（脚底原点、1 单位 = 1 格），
     * 所以直接复用 {@code PWRenderLivingEvent.renderHunhuan}，和普通生物长得一模一样。</p>
     */
    @Override
    public void render(SnowDemonEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pushPose();
        try {
            com.TovidY.kunluncontinent.event.client.PWRenderLivingEvent
                    .renderHunhuanForGeoEntity(entity, partialTick, poseStack);
        } finally {
            poseStack.popPose();
        }
    }
}

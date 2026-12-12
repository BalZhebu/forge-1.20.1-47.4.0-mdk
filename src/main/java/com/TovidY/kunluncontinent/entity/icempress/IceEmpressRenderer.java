package com.TovidY.kunluncontinent.entity.icempress;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 雪帝渲染器（GeckoLib）。
 *
 * <p>换掉原来的 {@code MobRenderer + HierarchicalModel}：模型 / 贴图 / 动画全部交给
 * {@link IceEmpressGeoModel}，这里只负责三件事 —— <b>整体缩放</b>、阴影大小、
 * 以及<b>补回魂环</b>。</p>
 *
 * <h3>缩放</h3>
 * <p>新模型（{@code mob_148tpw}）实测 <b>2.31 宽 × 3.01 高 × 1.16 深</b>格，直接 1 倍画只有玩家 1.7 倍高，
 * 比原来的雪帝小太多。按 {@link #MODEL_SCALE} = 1.7 放大后约 <b>3.9 宽 × 5.1 高</b>，
 * 正好接近旧模型的 5.2 格观感。命中箱（{@code EntityInit} 的 {@code sized(3.0F, 5.1F)}）
 * 与之配套：略窄于裙摆外沿，绝不会「上半身是空气墙」。</p>
 *
 * <p>缩放写在 {@code preRender} 而不是 {@code scale()}：{@code GeoEntityRenderer} 继承的是
 * {@code EntityRenderer}，<b>没有</b> {@code LivingEntityRenderer#scale} 这个空实现钩子。
 * {@code preRender} 在「已平移到实体坐标」之后调用，缩放绕的是<b>脚底原点</b>，放大后照样站在地上。
 * 模型最低点是右手的冰剑剑尖（-0.16 格，设计上就插进地里一点），所以<b>不做</b>上抬补偿。</p>
 */
public class IceEmpressRenderer extends GeoEntityRenderer<IceEmpressEntity> {

    /** 模型放大倍数（基准模型 3.01 格高 → 约 5.1 格）。 */
    public static final float MODEL_SCALE = 1.7F;

    /** 阴影半径：跟着放大后的体型走（约 3.9 格宽）。 */
    private static final float SHADOW_RADIUS = 1.4F;

    public IceEmpressRenderer(EntityRendererProvider.Context context) {
        super(context, new IceEmpressGeoModel());
        this.shadowRadius = SHADOW_RADIUS;
    }

    @Override
    public void preRender(PoseStack poseStack, IceEmpressEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    /**
     * 补回「身上的魂环」。
     *
     * <p>{@code RenderLivingEvent.Post} 只在 {@code LivingEntityRenderer} 里触发，
     * GeckoLib 的渲染器不会发 —— 换模型后雪帝的魂环会整块消失（雪魔已经踩过一次）。
     * 这里在 {@code super.render(...)} 之后手动画一次：那个时点的 PoseStack 和
     * {@code RenderLivingEvent.Post} 是同一套空间（脚底原点、1 单位 = 1 格），
     * 所以直接复用 {@code PWRenderLivingEvent.renderHunhuanForGeoEntity}。</p>
     */
    @Override
    public void render(IceEmpressEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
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

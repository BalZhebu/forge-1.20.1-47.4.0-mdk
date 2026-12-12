package com.TovidY.kunluncontinent.entity.icempress;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.entity.snowdemon.IceBallModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 大冰球渲染器 —— 复用雪魔冰球的 3D 模型（{@link IceBallModel}），放大 {@link #SCALE} 倍。
 *
 * <h3>为什么还要那两行 translate</h3>
 * <p>模型方块在模型空间里的中心是 {@code (0, 1.25, -0.0625)}（见 {@code IceBallRenderer} 的说明）。
 * 这里先 {@code scale} 再 {@code translate}，平移量会跟着缩放一起放大，
 * 效果就是「绕实体原点放大、且球心仍然在实体原点」。</p>
 */
public class FrostCometRenderer extends EntityRenderer<FrostCometEntity> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(KlMain.MOD_ID, "textures/entity/ice_ball.png");

    /** 比雪魔那颗大一圈（视觉直径约 3.2 格）。 */
    private static final float SCALE = 2.6F;

    /** 模型方块中心在模型空间的偏移（格）。 */
    private static final float CENTER_Y = 1.25F;
    private static final float CENTER_Z = -0.0625F;

    private final IceBallModel<FrostCometEntity> model;

    public FrostCometRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new IceBallModel<>(context.bakeLayer(IceBallModel.LAYER_LOCATION));
        this.shadowRadius = 0.6F;
    }

    @Override
    public ResourceLocation getTextureLocation(FrostCometEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(FrostCometEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0F, -CENTER_Y, -CENTER_Z);

        VertexConsumer vertexConsumer = buffer.getBuffer(this.model.renderType(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}

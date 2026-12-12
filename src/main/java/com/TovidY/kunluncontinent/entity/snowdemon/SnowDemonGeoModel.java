package com.TovidY.kunluncontinent.entity.snowdemon;

import com.TovidY.kunluncontinent.KlMain;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 雪魔的 GeckoLib 模型（Blockbench 基岩版导出，<b>不要</b>再从 .bbmodel 转一遍）。
 *
 * <pre>
 *   assets/kunluncontinent/geo/mob_1r2ng.geo.json               geometry.mob_1r2ng（20 骨骼 / 77 方块）
 *   assets/kunluncontinent/animations/mob_1r2ng.animation.json   idle(3.2s 循环) / walk(1.6s 循环) / attack(1.55s 单次)
 *   assets/kunluncontinent/textures/entity/mob_1r2ng.png         128×128
 * </pre>
 *
 * <p>贴图 / 模型 / 动画三个路径都是 <b>资源包根目录下的相对路径</b>（GeckoLib 自己拼 {@code assets/<ns>/} 前缀），
 * 传成全路径反而找不到文件。</p>
 */
public class SnowDemonGeoModel extends GeoModel<SnowDemonEntity> {

    private static final ResourceLocation MODEL =
            new ResourceLocation(KlMain.MOD_ID, "geo/mob_1r2ng.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(KlMain.MOD_ID, "textures/entity/mob_1r2ng.png");
    private static final ResourceLocation ANIMATIONS =
            new ResourceLocation(KlMain.MOD_ID, "animations/mob_1r2ng.animation.json");

    @Override
    public ResourceLocation getModelResource(SnowDemonEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SnowDemonEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(SnowDemonEntity animatable) {
        return ANIMATIONS;
    }
}

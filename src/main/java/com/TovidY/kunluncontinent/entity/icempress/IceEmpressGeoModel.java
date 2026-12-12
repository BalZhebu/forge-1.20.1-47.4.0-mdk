package com.TovidY.kunluncontinent.entity.icempress;

import com.TovidY.kunluncontinent.KlMain;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 雪帝的 GeckoLib 模型（Blockbench 基岩版导出，<b>不要</b>再从 .bbmodel 转一遍）。
 *
 * <pre>
 *   assets/kunluncontinent/geo/mob_148tpw.geo.json               geometry.mob_148tpw（52 骨骼 / 213 方块，贴图 256×256）
 *   assets/kunluncontinent/animations/mob_148tpw.animation.json   idle(3.4s 循环) / walk(1.36s 循环)
 *                                                                 / attack(1.42s) / skill(2.25s) / phase_two(1.85s)
 *   assets/kunluncontinent/textures/entity/mob_148tpw.png         256×256
 * </pre>
 *
 * <p>贴图 / 模型 / 动画三个路径都是 <b>资源包根目录下的相对路径</b>（GeckoLib 自己拼
 * {@code assets/<ns>/} 前缀），传成全路径反而找不到文件 —— 和雪魔（{@code SnowDemonGeoModel}）同一套约定。</p>
 */
public class IceEmpressGeoModel extends GeoModel<IceEmpressEntity> {

    private static final ResourceLocation MODEL =
            new ResourceLocation(KlMain.MOD_ID, "geo/mob_148tpw.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(KlMain.MOD_ID, "textures/entity/mob_148tpw.png");
    private static final ResourceLocation ANIMATIONS =
            new ResourceLocation(KlMain.MOD_ID, "animations/mob_148tpw.animation.json");

    @Override
    public ResourceLocation getModelResource(IceEmpressEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(IceEmpressEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(IceEmpressEntity animatable) {
        return ANIMATIONS;
    }
}

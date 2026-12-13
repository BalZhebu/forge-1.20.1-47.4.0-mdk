package com.TovidY.kunluncontinent.entity.playernpc;

import com.TovidY.kunluncontinent.KlMain;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * NPC 玩家模型渲染器。
 *
 * <p>泛型是 {@code <T extends PlayerNpcEntity>} 而不是直接写死 {@code PlayerNpcEntity}：
 * 敌对分支 {@link EvilSoulMasterEntity} 也复用这个渲染器，同一个类要能注册给
 * 两个 EntityType（Forge 的 {@code EntityRenderers.register} 要求泛型精确匹配）。</p>
 */
public class PlayerNpcRenderer<T extends PlayerNpcEntity> extends MobRenderer<T, PlayerModel<T>> {

    /** 邪魂师专用皮肤（按类型分支，不读普通皮肤表；以后加皮肤就换按 skinIndex 轮换）。 */
    private static final ResourceLocation EVIL_SKIN =
            new ResourceLocation(KlMain.MOD_ID, "textures/entity/evil_npc/jiasder.png");

    public PlayerNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        // 🚨 先按实体类型分支再查皮肤表 —— 邪魂师的 SkinIndex 固定 0，
        //    走普通表会错拿「暮雨」的皮肤
        if (entity instanceof EvilSoulMasterEntity) {
            return EVIL_SKIN;
        }
        int index = entity.getSkinIndex();
        return new ResourceLocation(KlMain.MOD_ID, "textures/entity/player_npc/skin_" + index + ".png");
    }
}

package com.TovidY.kunluncontinent.entity;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.entity.Icecrysta.CustomModel;
import com.TovidY.kunluncontinent.entity.Icecrysta.IceCrystalEntity;
import com.TovidY.kunluncontinent.entity.Icecrysta.IceCrystalRenderer;
import com.TovidY.kunluncontinent.entity.Icecrysta.IceShardEntity;
import com.TovidY.kunluncontinent.entity.demon.DemonWhaleEntity;
import com.TovidY.kunluncontinent.entity.demon.DemonWhaleModel;
import com.TovidY.kunluncontinent.entity.demon.DemonWhaleRenderer;
import com.TovidY.kunluncontinent.entity.eyetrans.EyeTransformationEntity;
import com.TovidY.kunluncontinent.entity.hunhe.HunheEntity;
import com.TovidY.kunluncontinent.entity.hunhe.HunheRender;
import com.TovidY.kunluncontinent.entity.hunhuan.HunhuanEntity;
import com.TovidY.kunluncontinent.entity.icempress.IceEmpressEntity;
import com.TovidY.kunluncontinent.entity.icempress.IceEmpressRenderer;
import com.TovidY.kunluncontinent.entity.hunhuan.HunhuanRender;
import com.TovidY.kunluncontinent.entity.lonebamboo.LoneBambooEntity;
import com.TovidY.kunluncontinent.entity.lonebamboo.LoneBambooModel;
import com.TovidY.kunluncontinent.entity.lonebamboo.LoneBambooRenderer;
import com.TovidY.kunluncontinent.entity.playernpc.EvilSoulMasterEntity;
import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity;
import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcRenderer;
import com.TovidY.kunluncontinent.entity.snowdemon.IceBallEntity;
import com.TovidY.kunluncontinent.entity.snowdemon.IceBallModel;
import com.TovidY.kunluncontinent.entity.snowdemon.IceBallRenderer;
import com.TovidY.kunluncontinent.entity.snowdemon.SnowDemonEntity;
import com.TovidY.kunluncontinent.entity.snowdemon.SnowDemonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

//实体注册代码

public class EntityInit {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, KlMain.MOD_ID);

    public static final RegistryObject<EntityType<HunhuanEntity>> HUNHUAN =
            ENTITY_TYPES.register("hunhuan", () -> EntityType.Builder.of(HunhuanEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .setTrackingRange(64)
                    .setShouldReceiveVelocityUpdates(true)
                    .build("hunhuan"));

    public static final RegistryObject<EntityType<HunheEntity>> HUNHE =
            ENTITY_TYPES.register("hunhe", () -> EntityType.Builder.of(HunheEntity::new, MobCategory.MISC)
                    .updateInterval(Integer.MAX_VALUE)
                    .sized(1.0f, 1.0f).build("hunhe"));

    public static final RegistryObject<EntityType<IceCrystalEntity>> ICE_CRYSTAL = ENTITY_TYPES.register("ice_crystal",
            () -> EntityType.Builder.of(IceCrystalEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.2F)
                    .build("ice_crystal"));

    public static final RegistryObject<EntityType<IceShardEntity>> ICE_SHARD = ENTITY_TYPES.register("ice_shard",
            () -> EntityType.Builder.<IceShardEntity>of(IceShardEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("ice_shard"));

    public static final RegistryObject<EntityType<PlayerNpcEntity>> PLAYER_NPC =
            ENTITY_TYPES.register("player_npc", () -> EntityType.Builder.of(PlayerNpcEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("player_npc"));

    /**
     * 邪魂师：{@link PlayerNpcEntity} 的敌对分支（主动攻击玩家 / 不可对话 / 不可结盟）。
     *
     * <p>用 {@link MobCategory#MONSTER}（敌对生物的生成节奏与上限），渲染复用
     * {@code PlayerNpcRenderer}（泛型 {@code <T extends PlayerNpcEntity>}，两个实体类型共用）。</p>
     */
    public static final RegistryObject<EntityType<EvilSoulMasterEntity>> EVIL_SOUL_MASTER =
            ENTITY_TYPES.register("evil_soul_master", () -> EntityType.Builder.of(EvilSoulMasterEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("evil_soul_master"));

    public static final RegistryObject<EntityType<EyeTransformationEntity>> EYE_TRANSFORMATION_ENTITY =
            ENTITY_TYPES.register("eye_transformation_entity",
                    () -> EntityType.Builder.<EyeTransformationEntity>of(EyeTransformationEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .build("eye_transformation_entity"));

    public static final RegistryObject<EntityType<SnowDemonEntity>> SNOW_DEMON = ENTITY_TYPES.register("snow_demon",
            () -> EntityType.Builder.of(SnowDemonEntity::new, MobCategory.MONSTER)
                    // 尺寸跟着 GeckoLib 模型走：geo/mob_1r2ng 的方块绝对范围实测
                    // 宽 2.75 / 高 2.88 / 深 1.93 格（origin 是<b>模型绝对坐标</b>，
                    // 不要再加骨骼 pivot —— 之前就是这么算错的，箱子比模型大一圈，
                    // 头顶和四周留出一整块空白）。
                    // 这里给模型外沿留 0.02~0.05 的余量，手感上正好贴住身体。
                    .sized(2.8F, 2.9F)
                    .build("snow_demon"));

    /**
     * 雪魔的远程攻击弹射物「冰球」。
     *
     * <p>{@code MobCategory.MISC} + 小碰撞箱；{@code setShouldReceiveVelocityUpdates(true)}
     * 是必须的，否则客户端拿不到速度、冰球会一顿一顿地飘。</p>
     */
    public static final RegistryObject<EntityType<IceBallEntity>> ICE_BALL = ENTITY_TYPES.register("ice_ball",
            () -> EntityType.Builder.<IceBallEntity>of(IceBallEntity::new, MobCategory.MISC)
                    .sized(0.55F, 0.55F)
                    .clientTrackingRange(6)
                    .updateInterval(10)
                    .setShouldReceiveVelocityUpdates(true)
                    .build("ice_ball"));

    /**
     * 雪帝二阶段的大冰球（{@link com.TovidY.kunluncontinent.entity.icempress.FrostCometEntity}）。
     * <p>比雪魔的小冰球大一圈、飞得更快，命中后冻结 3 秒 + 一次范围爆炸。</p>
     */
    public static final RegistryObject<EntityType<com.TovidY.kunluncontinent.entity.icempress.FrostCometEntity>> FROST_COMET =
            ENTITY_TYPES.register("frost_comet",
                    () -> EntityType.Builder.<com.TovidY.kunluncontinent.entity.icempress.FrostCometEntity>of(
                                    com.TovidY.kunluncontinent.entity.icempress.FrostCometEntity::new, MobCategory.MISC)
                            .sized(1.6F, 1.6F)
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .setShouldReceiveVelocityUpdates(true)
                            .build("frost_comet"));

    public static final RegistryObject<EntityType<DemonWhaleEntity>> DEMON_WHALE =
            ENTITY_TYPES.register("demon_whale", () -> EntityType.Builder.of(DemonWhaleEntity::new, MobCategory.MONSTER)
                    .sized(8.0F, 6.5F)
                    .build("demon_whale"));

    public static final RegistryObject<EntityType<LoneBambooEntity>> LONE_BAMBOO =
            ENTITY_TYPES.register("lone_bamboo", () -> EntityType.Builder.of(LoneBambooEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.9F)
                    .clientTrackingRange(10)
                    .build("lone_bamboo"));

    /** 雪帝：敌对生物，不自然生成（只靠刷怪蛋 / 指令）。 */
    public static final RegistryObject<EntityType<IceEmpressEntity>> ICE_EMPRESS =
            ENTITY_TYPES.register("ice_empress", () -> EntityType.Builder.of(IceEmpressEntity::new, MobCategory.MONSTER)
                    // 尺寸跟着 GeckoLib 模型走：新模型（geo/mob_148tpw）实测
                    // 2.31 宽 / 3.01 高 / 1.16 深，渲染器统一放大 1.7 倍 ≈ 3.9 × 5.1。
                    // 命中箱取 3.0 × 5.1：略窄于裙摆外沿，既不会「打空气掉血」，
                    // 也不会像旧模型那样出现「上半身是空气墙」。
                    .sized(3.0F, 5.1F)
                    .clientTrackingRange(10)
                    .build("ice_empress"));

    @Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(CustomModel.LAYER_LOCATION, CustomModel::createBodyLayer);
            // 雪魔、雪帝都已改用 GeckoLib 模型（SnowDemonGeoModel / IceEmpressGeoModel），不再需要原版 layer 定义
            event.registerLayerDefinition(IceBallModel.LAYER_LOCATION, IceBallModel::createBodyLayer);
            event.registerLayerDefinition(DemonWhaleModel.LAYER_LOCATION, DemonWhaleModel::createBodyLayer);
            event.registerLayerDefinition(LoneBambooModel.LAYER_LOCATION, LoneBambooModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            EntityRenderers.register(EntityInit.HUNHUAN.get(), HunhuanRender::new);
            EntityRenderers.register(EntityInit.HUNHE.get(), HunheRender::new);
            EntityRenderers.register(EntityInit.ICE_CRYSTAL.get(), IceCrystalRenderer::new);
            EntityRenderers.register(EntityInit.ICE_SHARD.get(), ThrownItemRenderer::new);
            EntityRenderers.register(EntityInit.SNOW_DEMON.get(), SnowDemonRenderer::new);
            EntityRenderers.register(EntityInit.ICE_BALL.get(), IceBallRenderer::new);
            EntityRenderers.register(EntityInit.FROST_COMET.get(),
                    com.TovidY.kunluncontinent.entity.icempress.FrostCometRenderer::new);

            EntityRenderers.register(EntityInit.DEMON_WHALE.get(), DemonWhaleRenderer::new);

            EntityRenderers.register(EntityInit.LONE_BAMBOO.get(), LoneBambooRenderer::new);

            EntityRenderers.register(EntityInit.ICE_EMPRESS.get(),
                    com.TovidY.kunluncontinent.entity.icempress.IceEmpressRenderer::new);

            EntityRenderers.register(EntityInit.PLAYER_NPC.get(), PlayerNpcRenderer::new);
            EntityRenderers.register(EntityInit.EVIL_SOUL_MASTER.get(), PlayerNpcRenderer::new);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(EntityInit.EYE_TRANSFORMATION_ENTITY.get(),
                    context -> new ThrownItemRenderer<>(context, 1.0F, true));
        }
    }

    @Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEventBusEvents {
        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(EntityInit.ICE_CRYSTAL.get(), IceCrystalEntity.createAttributes().build());
            event.put(EntityInit.SNOW_DEMON.get(), SnowDemonEntity.createAttributes().build());
            event.put(EntityInit.DEMON_WHALE.get(), DemonWhaleEntity.createAttributes().build());

            event.put(EntityInit.LONE_BAMBOO.get(), LoneBambooEntity.createAttributes().build());

            event.put(EntityInit.ICE_EMPRESS.get(),
                    com.TovidY.kunluncontinent.entity.icempress.IceEmpressEntity.createAttributes().build());

            event.put(EntityInit.PLAYER_NPC.get(), PlayerNpcEntity.createAttributes().build());
            event.put(EntityInit.EVIL_SOUL_MASTER.get(), PlayerNpcEntity.createAttributes().build());
        }
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

}

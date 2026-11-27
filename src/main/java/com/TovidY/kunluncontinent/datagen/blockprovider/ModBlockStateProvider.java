package com.TovidY.kunluncontinent.datagen.blockprovider;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.block.ModBlocks;
import com.TovidY.kunluncontinent.block.klblock.SpiritGatheringStoneBlock;
import com.TovidY.kunluncontinent.block.portal.polarice.PolarIcePortalBlock;
import com.TovidY.kunluncontinent.block.portal.polarice.ThunderRealmPortalBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.VariantBlockStateBuilder;
import net.minecraftforge.common.data.ExistingFileHelper;
//方块模型生成例如blockstates文件之类的
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output,KlMain.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        //蕴灵矿
        simpleBlockWithItem(ModBlocks.ONE_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.ONE_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.TWO_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.TWO_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.THREE_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.THREE_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.FOUR_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.FOUR_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.FIVE_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.FIVE_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.SIX_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.SIX_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.SEVEN_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.SEVEN_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.EIGHT_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.EIGHT_SPIRIT_STONE_ORE.get()));
        simpleBlockWithItem(ModBlocks.NINE_SPIRIT_STONE_ORE.get(), cubeAll(ModBlocks.NINE_SPIRIT_STONE_ORE.get()));
        //矿石方块
        simpleBlockWithItem(ModBlocks.GRAY_IRON_ORE.get(), cubeAll(ModBlocks.GRAY_IRON_ORE.get()));
        simpleBlockWithItem(ModBlocks.CLOUD_PATTERNED_BRONZE_ORE.get(), cubeAll(ModBlocks.CLOUD_PATTERNED_BRONZE_ORE.get()));
        simpleBlockWithItem(ModBlocks.RED_FIRE_ORE.get(), cubeAll(ModBlocks.RED_FIRE_ORE.get()));
        simpleBlockWithItem(ModBlocks.SUNKEN_SILVER_ORE.get(), cubeAll(ModBlocks.SUNKEN_SILVER_ORE.get()));
        simpleBlockWithItem(ModBlocks.COLD_HEARTED_STEEL_ORE.get(), cubeAll(ModBlocks.COLD_HEARTED_STEEL_ORE.get()));
        //矿石块
        simpleBlockWithItem(ModBlocks.GRAY_BLOCK.get(), cubeAll(ModBlocks.GRAY_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.CLOUD_PATTERNED_BRONZE_BLOCK.get(), cubeAll(ModBlocks.CLOUD_PATTERNED_BRONZE_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.RED_FIRE_BLOCK.get(), cubeAll(ModBlocks.RED_FIRE_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.SUNKEN_SILVER_BLOCK.get(), cubeAll(ModBlocks.SUNKEN_SILVER_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.COLD_HEARTED_STEEL_BLOCK.get(), cubeAll(ModBlocks.COLD_HEARTED_STEEL_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.RINSEI_BLOCK.get(), cubeAll(ModBlocks.RINSEI_BLOCK.get()));
        //宝石矿
        simpleBlockWithItem(ModBlocks.RUBY_ORE.get(), cubeAll(ModBlocks.RUBY_ORE.get()));
        simpleBlockWithItem(ModBlocks.AMETHYST_ORE.get(), cubeAll(ModBlocks.AMETHYST_ORE.get()));
        simpleBlockWithItem(ModBlocks.SAPPHIRE_ORE.get(), cubeAll(ModBlocks.SAPPHIRE_ORE.get()));
        simpleBlockWithItem(ModBlocks.STARLIGHT_STONE_ORE.get(), cubeAll(ModBlocks.STARLIGHT_STONE_ORE.get()));
        //丹渣块
        simpleBlockWithItem(ModBlocks.DROSS_BLOCK.get(), cubeAll(ModBlocks.DROSS_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.FEIQI_SPIRIT_STONE_BLOCK.get(), cubeAll(ModBlocks.FEIQI_SPIRIT_STONE_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.EXTREME_COLD_STONE.get(), cubeAll(ModBlocks.EXTREME_COLD_STONE.get()));
        simpleBlockWithItem(ModBlocks.EXTREME_COLD_COBBLESTONE.get(), cubeAll(ModBlocks.EXTREME_COLD_COBBLESTONE.get()));
        //银行方块：正面（放置时朝向玩家的那一面）用 bank_block.png，其余五面 bank_block1.png
        //  用原版 block/orientable_with_bottom 模型：front = 北面（靠 blockstate 的 y 旋转对准 facing）、
        //  side = 东/南/西、top / bottom 各一张。这里四个非正面槽位全部显式写成 bank_block1，
        //  不走 orientable 的「bottom 继承 top」默认值 —— 以后单独改顶面才不会连带改底面。
        //  ⚠️ Forge 没有 horizontalBlockWithItem，item model 要自己 withExistingParent
        {
            ResourceLocation bankFront = modLoc("block/bank_block");
            ResourceLocation bankOther = modLoc("block/bank_block1");
            ModelFile bankModel = models().orientableWithBottom("bank_block",
                    bankOther,   // side（东 / 南 / 西）
                    bankFront,   // front（北面 = 正面）
                    bankOther,   // bottom
                    bankOther);  // top
            horizontalBlock(ModBlocks.BANK_BLOCK.get(), bankModel);
            itemModels().withExistingParent("bank_block", modLoc("block/bank_block"));
        }
        //传送门方块
        simpleBlockWithItem(ModBlocks.POLAR_ICE_PORTAL_BLOCK.get(), cubeAll(ModBlocks.POLAR_ICE_PORTAL_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.THUNDER_REALM_PORTAL_BLOCK.get(), cubeAll(ModBlocks.THUNDER_REALM_PORTAL_BLOCK.get()));
        //魂土
        simpleBlockWithItem(ModBlocks.SOUL_SOIL.get(), cubeAll(ModBlocks.SOUL_SOIL.get()));
        //草药
        makeCrop((CropBlock) ModBlocks.RED_SPIDER_LILY_BLOCK.get(), "red_spider_lily");
        makeCrop((CropBlock) ModBlocks.GUYUANCAO_BLOCK.get(), "guyuancao");
        makeCrop((CropBlock) ModBlocks.FANQICAO_BLOCK.get(), "fanqicao");

        ModelFile logModel = models().withExistingParent("divine_realm_log", "block/cube_column")
                .texture("end", modLoc("block/divine_realm_log_top"))
                .texture("side", modLoc("block/divine_realm_log"));
        simpleBlockWithItem(ModBlocks.DIVINE_REALM_LOG.get(), logModel);
        simpleBlockWithItem(ModBlocks.DIVINE_REALM_PLANKS.get(), cubeAll(ModBlocks.DIVINE_REALM_PLANKS.get()));

        ModelFile leavesModel = models().cubeAll("divine_realm_leaves",
                modLoc("block/divine_realm_leaves")).renderType("cutout");
        var leavesBuilder = getVariantBuilder(ModBlocks.DIVINE_REALM_LEAVES.get());
        for (int dist = 1; dist <= 7; dist++) {
            for (boolean persistent : new boolean[]{false, true}) {
                for (boolean waterlogged : new boolean[]{false, true}) {
                    leavesBuilder.partialState()
                            .with(BlockStateProperties.DISTANCE, dist)
                            .with(BlockStateProperties.PERSISTENT, persistent)
                            .with(BlockStateProperties.WATERLOGGED, waterlogged)
                            .modelForState().modelFile(leavesModel).addModel();
                }
            }
        }

        ModelFile saplingModel = models().cross("divine_realm_sapling",
                modLoc("block/divine_realm_sapling")).renderType("cutout");
        getVariantBuilder(ModBlocks.DIVINE_REALM_SAPLING.get())
                .partialState().with(BlockStateProperties.STAGE, 0)
                .modelForState().modelFile(saplingModel).addModel()
                .partialState().with(BlockStateProperties.STAGE, 1)
                .modelForState().modelFile(saplingModel).addModel();

        ModelFile grassModel = models().cross("divine_realm_grass",
                modLoc("block/divine_realm_grass")).renderType("cutout");
        simpleBlockWithItem(ModBlocks.DIVINE_REALM_GRASS.get(), grassModel);

        //传送门
        Block portalBlock = ModBlocks.POLAR_ICE_PORTAL.get();
        ModelFile portalModel = models().withExistingParent("polar_ice_portal", "block/block")
                .element()
                .from(0f, 0f, 6.01f)
                .to(16f, 16f, 9.99f)
                .face(Direction.NORTH).texture("#portal").end()
                .face(Direction.SOUTH).texture("#portal").end()
                .end()
                .texture("portal", modLoc("block/polar_ice_portal"))
                .texture("particle", modLoc("block/polar_ice_portal"));
        getVariantBuilder(portalBlock).forAllStates(state -> {
            Direction.Axis axis = state.getValue(PolarIcePortalBlock.AXIS);
            return ConfiguredModel.builder()
                    .modelFile(portalModel)
                    .rotationY(axis == Direction.Axis.X ? 0 : 90) // Z轴时旋转90度
                    .build();
        });

        Block thunderportalBlock = ModBlocks.THUNDER_REALM_PORTAL.get();
        ModelFile thunderportalModel = models().withExistingParent("thunder_realm_portal", "block/block")
                .element()
                .from(0f, 0f, 6.01f)
                .to(16f, 16f, 9.99f)
                .face(Direction.NORTH).texture("#portal").end()
                .face(Direction.SOUTH).texture("#portal").end()
                .end()
                .texture("portal", modLoc("block/thunder_realm_portal"))
                .texture("particle", modLoc("block/thunder_realm_portal"));
        getVariantBuilder(thunderportalBlock).forAllStates(state -> {
            Direction.Axis axis = state.getValue(ThunderRealmPortalBlock.AXIS);
            return ConfiguredModel.builder()
                    .modelFile(thunderportalModel)
                    .rotationY(axis == Direction.Axis.X ? 0 : 90) // Z轴时旋转90度
                    .build();
        });
//
//        // 自定义 3D 模型方块
//        // 我们只生成 blockstate
//        Block liandanlu1 = ModBlocks.LIANDANLU1.get();
//        // 生成 blockstate
//        simpleBlock(liandanlu1, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu1")));
        //生成item
        itemModels().withExistingParent("liandanlu1",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu1"));
//
//        Block liandanlu2 = ModBlocks.LIANDANLU2.get();
//        simpleBlock(liandanlu2, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu2")));
        itemModels().withExistingParent("liandanlu2",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu2"));
//
//        Block liandanlu3 = ModBlocks.LIANDANLU3.get();
//        simpleBlock(liandanlu3, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu3")));
        itemModels().withExistingParent("liandanlu3",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu3"));
//
//        Block liandanlu4 = ModBlocks.LIANDANLU4.get();
//        simpleBlock(liandanlu4, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu4")));
        itemModels().withExistingParent("liandanlu4",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu4"));
//
//        Block liandanlu5 = ModBlocks.LIANDANLU5.get();
//        simpleBlock(liandanlu5, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu5")));
        itemModels().withExistingParent("liandanlu5",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu5"));
//
//        Block liandanlu6 = ModBlocks.LIANDANLU6.get();
//        simpleBlock(liandanlu6, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu6")));

        itemModels().withExistingParent("liandanlu6",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu6"));
//
//        Block liandanlu7 = ModBlocks.LIANDANLU7.get();
//        simpleBlock(liandanlu7, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu7")));

        itemModels().withExistingParent("liandanlu7",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu7"));
//
//        Block liandanlu8 = ModBlocks.LIANDANLU8.get();
//        simpleBlock(liandanlu8, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu8")));

        itemModels().withExistingParent("liandanlu8",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu8"));
//
//        Block liandanlu9 = ModBlocks.LIANDANLU9.get();
//        simpleBlock(liandanlu9, new ModelFile.UncheckedModelFile(
//                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu9")));

        itemModels().withExistingParent("liandanlu9",
                new ResourceLocation(KlMain.MOD_ID, "block/liandanlu9"));

        Block putuan = ModBlocks.PUTUAN_BLOCK.get();
        simpleBlock(putuan, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/putuan_block")));
        itemModels().withExistingParent("putuan_block",
                new ResourceLocation(KlMain.MOD_ID, "block/putuan_block"));

        Block stonestamp = ModBlocks.STONE_STAMP.get();
        horizontalBlock(stonestamp, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/stone_stamp")));
        itemModels().withExistingParent("stone_stamp",
                new ResourceLocation(KlMain.MOD_ID, "block/stone_stamp"));

        Block summonstone = ModBlocks.SUMMON_TOWER.get();
        simpleBlock(summonstone, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/summon_tower")));
        itemModels().withExistingParent("summon_tower",
                new ResourceLocation(KlMain.MOD_ID, "block/summon_tower"));

        // 两个上半格：模型留空（视觉全在主方块那个 32 高的模型上），
        // 否则会把主方块的贴图再叠一遍
        // ⚠️ 空模型会导致破坏时掉「黑紫方块」粒子 —— 粒子纹理取的是模型的 particle 贴图，
        //    没有就是 missingno。这里挂 block/block 作父（无 elements → 不渲染几何体），
        //    再单独指定 particle = 原版石头，粒子就正常了。
        simpleBlock(ModBlocks.STONE_STAMP_UPPER.get(),
                models().getBuilder("stone_stamp_upper")
                        .parent(new ModelFile.UncheckedModelFile("block/block"))
                        .texture("particle", "minecraft:block/stone"));
        simpleBlock(ModBlocks.SUMMON_TOWER_UPPER.get(),
                models().getBuilder("summon_tower_upper")
                        .parent(new ModelFile.UncheckedModelFile("block/block"))
                        .texture("particle", "minecraft:block/stone"));

        Block spirit = ModBlocks.SPIRIT_GATHERING_ALTAR.get();        simpleBlock(spirit, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_altar")));
        itemModels().withExistingParent("spirit_gathering_altar",
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_altar"));

        Block stone = ModBlocks.SPIRIT_GATHERING_STONE.get();
        simpleBlock(stone, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone")));
        itemModels().withExistingParent("spirit_gathering_stone",
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone"));

        // ---- 汇灵台 / 底座：模型是手写 json（Blockbench 导出），这里只挂引用 ----
        Block hunlingAltar = ModBlocks.HUNLING_ALTAR.get();
        simpleBlock(hunlingAltar, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/hunling_altar")));
        itemModels().withExistingParent("hunling_altar",
                new ResourceLocation(KlMain.MOD_ID, "block/hunling_altar"));

        Block hunlingAltarBase = ModBlocks.HUNLING_ALTAR_BASE.get();
        simpleBlock(hunlingAltarBase, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/hunling_altar_base")));
        itemModels().withExistingParent("hunling_altar_base",
                new ResourceLocation(KlMain.MOD_ID, "block/hunling_altar_base"));

        Block stone1 = ModBlocks.SPIRIT_GATHERING_STONE_0.get();
        stoneWithOccupied(stone1, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone_0")));
        itemModels().withExistingParent("spirit_gathering_stone_0",
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone_0"));

        Block stone2 = ModBlocks.SPIRIT_GATHERING_STONE_1.get();
        stoneWithOccupied(stone2, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone_1")));
        itemModels().withExistingParent("spirit_gathering_stone_1",
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone_1"));

        Block stone3 = ModBlocks.SPIRIT_GATHERING_STONE_2.get();
        stoneWithOccupied(stone3, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone_2")));
        itemModels().withExistingParent("spirit_gathering_stone_2",
                new ResourceLocation(KlMain.MOD_ID, "block/spirit_gathering_stone_2"));

        Block underwater = ModBlocks.UNDERWATER_ALTAR.get();
        simpleBlock(underwater, new ModelFile.UncheckedModelFile(
                new ResourceLocation(KlMain.MOD_ID, "block/underwater_alta")));
        itemModels().withExistingParent("underwater_alta",
                new ResourceLocation(KlMain.MOD_ID, "block/underwater_alta"));

    }

    private void makeCrop(CropBlock block, String name) {
        VariantBlockStateBuilder builder = getVariantBuilder(block);
        for (int age = 0; age <= 3; age++) {
            ModelFile model = models().cross(name + "_stage" + age,
                    modLoc("block/" + name + "_stage" + age)).renderType("cutout");

            builder.partialState().with(BlockStateProperties.AGE_3, age)
                    .modelForState().modelFile(model).addModel();
        }
    }

    /**
     * 聚魂基柱带 {@code OCCUPIED} 属性，<b>不能</b>用 {@code simpleBlock}。
     *
     * <p>{@code simpleBlock} 只生成 {@code ""} 一个 variant；客户端拿到
     * {@code occupied=true} 的状态时找不到对应 variant，会直接渲染成紫黑缺失模型。</p>
     *
     * <p>这里显式补全 {@code occupied=false} / {@code occupied=true} 两个 variant，
     * 视觉上暂时用同一个模型（后续要做"链接成功"的亮色外观时，
     * 只需把 occupied=true 换成另一个 model 即可）。</p>
     */
    private void stoneWithOccupied(Block block, ModelFile model) {
        VariantBlockStateBuilder builder = getVariantBuilder(block);
        for (Boolean occupied : new Boolean[]{Boolean.FALSE, Boolean.TRUE}) {
            builder.partialState()
                    .with(SpiritGatheringStoneBlock.OCCUPIED, occupied)
                    .modelForState().modelFile(model).addModel();
        }
    }
}

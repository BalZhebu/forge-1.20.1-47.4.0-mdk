package com.TovidY.kunluncontinent.datagen.blockprovider;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, KlMain.MOD_ID, existingFileHelper);
    }
    //该方法意思是将指定的矿物可以被什么工具所破坏
    @Override
    protected void addTags(HolderLookup.Provider pProvider) {

        //铲子
        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.SOUL_SOIL.get());

        //锄子
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.PUTUAN_BLOCK.get())
                .add(ModBlocks.DROSS_BLOCK.get())
                // ⭐ 神界草：用锄子铲（同原版草）
                .add(ModBlocks.DIVINE_REALM_GRASS.get());
        tag(BlockTags.REPLACEABLE)
                .add(ModBlocks.DIVINE_REALM_GRASS.get());
        tag(BlockTags.REPLACEABLE_BY_TREES)
                .add(ModBlocks.DIVINE_REALM_GRASS.get());
        // ⚠️ 不要把神界草加进 BlockTags.DIRT：草地不是泥土，
        //    而且 mayPlaceOn 一旦用 DIRT 判断，它就会「允许种在自己身上」，能无限叠。

        //斧子
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.DIVINE_REALM_LOG.get())
                .add(ModBlocks.DIVINE_REALM_PLANKS.get());

        tag(BlockTags.SAPLINGS)
                .add(ModBlocks.DIVINE_REALM_SAPLING.get());

        tag(BlockTags.LEAVES)
                .add(ModBlocks.DIVINE_REALM_LEAVES.get());

        tag(BlockTags.REPLACEABLE_BY_TREES)
                .add(ModBlocks.DIVINE_REALM_SAPLING.get());

        //树叶可以用剪刀（骨粉）修好
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.DIVINE_REALM_LEAVES.get());

        tag(BlockTags.PLANKS)
                .add(ModBlocks.DIVINE_REALM_PLANKS.get());

        tag(BlockTags.LOGS)
                .add(ModBlocks.DIVINE_REALM_LOG.get());

        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.DIVINE_REALM_LOG.get());

        tag(BlockTags.OVERWORLD_NATURAL_LOGS)
                .add(ModBlocks.DIVINE_REALM_LOG.get());

        // MINEABLE_WITH_AXE 上面已加 → 原木/木板都能用斧子快速挖掘
        // ⚠️ 若想让神界木"不可燃"，把上面 LOGS_THAT_BURN / LOGS 两行删掉即可

        //镐子
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.GRAY_IRON_ORE.get())
                .add(ModBlocks.CLOUD_PATTERNED_BRONZE_ORE.get())
                .add(ModBlocks.RED_FIRE_ORE.get())
                .add(ModBlocks.SUNKEN_SILVER_ORE.get())
                .add(ModBlocks.RUBY_ORE.get())
                .add(ModBlocks.AMETHYST_ORE.get())
                .add(ModBlocks.SAPPHIRE_ORE.get())
                .add(ModBlocks.STARLIGHT_STONE_ORE.get())
                .add(ModBlocks.COLD_HEARTED_STEEL_ORE.get())
                .add(ModBlocks.THUNDER_REALM_PORTAL_BLOCK.get())
                .add(ModBlocks.POLAR_ICE_PORTAL_BLOCK.get())
                .add(ModBlocks.LIANDANLU1.get())
                .add(ModBlocks.LIANDANLU2.get())
                .add(ModBlocks.LIANDANLU3.get())
                .add(ModBlocks.LIANDANLU4.get())
                .add(ModBlocks.LIANDANLU5.get())
                .add(ModBlocks.LIANDANLU6.get())
                .add(ModBlocks.LIANDANLU7.get())
                .add(ModBlocks.LIANDANLU8.get())
                .add(ModBlocks.LIANDANLU9.get())
                .add(ModBlocks.STONE_STAMP.get())
                .add(ModBlocks.SPIRIT_GATHERING_ALTAR.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE_0.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE_1.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE_2.get())
                .add(ModBlocks.HUNLING_ALTAR.get())
                .add(ModBlocks.HUNLING_ALTAR_BASE.get())
                //蕴灵矿（九阶全部都要在这里，否则镐子不算「有效工具」：
                //     挖掘速度退回 1.0、且破坏进度按 /100 算，表现就是"挖半天还挖不动、也挖不出东西"）
                .add(ModBlocks.ONE_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.TWO_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.THREE_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.FOUR_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.FIVE_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.SIX_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.SEVEN_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.EIGHT_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.NINE_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.FEIQI_SPIRIT_STONE_BLOCK.get())

                .add(ModBlocks.EXTREME_COLD_STONE.get())
                .add(ModBlocks.EXTREME_COLD_COBBLESTONE.get())

                //矿物块
                .add(ModBlocks.GRAY_BLOCK.get())
                .add(ModBlocks.CLOUD_PATTERNED_BRONZE_BLOCK.get())
                .add(ModBlocks.RED_FIRE_BLOCK.get())
                .add(ModBlocks.SUNKEN_SILVER_BLOCK.get())
                .add(ModBlocks.COLD_HEARTED_STEEL_BLOCK.get())
                .add(ModBlocks.RINSEI_BLOCK.get())

        ;
        // 极寒圆石：登记为「圆石」，让按 forge:cobblestone 找材料的配方/数据包能直接用它
        tag(Tags.Blocks.COBBLESTONE)
                .add(ModBlocks.EXTREME_COLD_COBBLESTONE.get());

        // 极寒石要能被矿石特征替换（6 阶蕴灵矿用 STONE_ORE_REPLACEABLES 当替换目标）
        tag(BlockTags.STONE_ORE_REPLACEABLES)
                .add(ModBlocks.EXTREME_COLD_STONE.get());

        //需要铁镐破坏
        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.GRAY_IRON_ORE.get())
                .add(ModBlocks.RUBY_ORE.get())
                .add(ModBlocks.GRAY_BLOCK.get())
                .add(ModBlocks.CLOUD_PATTERNED_BRONZE_BLOCK.get())
                .add(ModBlocks.FEIQI_SPIRIT_STONE_BLOCK.get())
        ;
        //需要钻石镐
        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(ModBlocks.CLOUD_PATTERNED_BRONZE_ORE.get())
                .add(ModBlocks.STONE_STAMP.get())
                .add(ModBlocks.SAPPHIRE_ORE.get())
                .add(ModBlocks.RED_FIRE_ORE.get())
                .add(ModBlocks.LIANDANLU1.get())
                .add(ModBlocks.LIANDANLU2.get())
                .add(ModBlocks.LIANDANLU3.get())
                .add(ModBlocks.LIANDANLU4.get())
                .add(ModBlocks.LIANDANLU5.get())
                .add(ModBlocks.LIANDANLU6.get())
                .add(ModBlocks.POLAR_ICE_PORTAL_BLOCK.get())

                .add(ModBlocks.FOUR_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.FIVE_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.SIX_SPIRIT_STONE_ORE.get())

                .add(ModBlocks.RED_FIRE_BLOCK.get())
                .add(ModBlocks.SUNKEN_SILVER_BLOCK.get())
                .add(ModBlocks.COLD_HEARTED_STEEL_BLOCK.get())
                .add(ModBlocks.RINSEI_BLOCK.get())
                .add(ModBlocks.SPIRIT_GATHERING_ALTAR.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE_0.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE_1.get())
                .add(ModBlocks.SPIRIT_GATHERING_STONE_2.get())
                .add(ModBlocks.HUNLING_ALTAR.get())
                .add(ModBlocks.HUNLING_ALTAR_BASE.get())

        ;

        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL)
                .add(ModBlocks.THUNDER_REALM_PORTAL_BLOCK.get())
                .add(ModBlocks.AMETHYST_ORE.get())
                .add(ModBlocks.STARLIGHT_STONE_ORE.get())
                .add(ModBlocks.SUNKEN_SILVER_ORE.get())
                .add(ModBlocks.COLD_HEARTED_STEEL_ORE.get())

                .add(ModBlocks.SEVEN_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.EIGHT_SPIRIT_STONE_ORE.get())
                .add(ModBlocks.NINE_SPIRIT_STONE_ORE.get())

                .add(ModBlocks.LIANDANLU7.get())
                .add(ModBlocks.LIANDANLU8.get())
                .add(ModBlocks.LIANDANLU9.get())
        ;
    }
}

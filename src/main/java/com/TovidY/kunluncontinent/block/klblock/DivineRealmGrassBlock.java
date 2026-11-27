package com.TovidY.kunluncontinent.block.klblock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DivineRealmGrassBlock extends BushBlock {

    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public DivineRealmGrassBlock(Properties properties) {
        super(properties);
    }

    /**
     * 只能种在「土」上。
     *
     * <p>⚠️ <b>不要用 {@code BlockTags.DIRT} 判断</b>：草方块自己一旦被加进这个 tag
     * （之前 datagen 就是这么写的），{@code mayPlaceOn} 就会把「另一棵草」也当成合法地面，
     * 于是可以一层层往上叠。这里改成显式白名单，谁也改不了。</p>
     */
    @Override
    public boolean mayPlaceOn(BlockState below, BlockGetter level, BlockPos pos) {
        return below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.ROOTED_DIRT)
                || below.is(Blocks.MYCELIUM)
                || below.is(Blocks.FARMLAND)
                || below.is(Blocks.MUD);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
        pTooltip.add(Component.translatable("divine_realm_grass_block").withStyle(ChatFormatting.DARK_GRAY));
        pTooltip.add(Component.translatable("divine_realm_grass_block_1").withStyle(ChatFormatting.DARK_GRAY));
        pTooltip.add(Component.translatable("divine_realm_grass_block_2").withStyle(ChatFormatting.DARK_GRAY));
    }
}
package com.TovidY.kunluncontinent.tower.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/**
 * 两格高方块的<b>上半格</b>。
 *
 * <h3>为什么不能只把 shape 做到 32 高</h3>
 * <p>之前两个方块（石碑 / 召唤塔）是「单格方块 + 32 高的 VoxelShape」，看着像两格，
 * 但方块本体只占一格。原版对超出 {@code [0,1]} 的形状处理很差：碰撞箱会侵占上方格子，
 * 导致上方放不了方块；而且射线命中后 {@code BlockHitResult} 的语义混乱，右键经常没反应。</p>
 *
 * <h3>这里怎么做的</h3>
 * <ul>
 *   <li>本类只负责「占住上面那格」，<b>没有任何渲染</b>（模型是空的，视觉全交给主方块的 32 高模型）；</li>
 *   <li>{@link #use} 把交互<b>转发给下方主方块</b>，所以点上半和点下半效果一致；</li>
 *   <li>被破坏时连带破坏下方（掉落由下方负责，自己 {@code noLootTable}）；</li>
 *   <li>下方主方块消失时自动跟着消失（{@link #updateShape}）。</li>
 * </ul>
 */
public class TallUpperBlock extends Block {

    private final Supplier<Block> coreSupplier;

    public TallUpperBlock(Supplier<Block> coreSupplier, Properties properties) {
        super(properties);
        this.coreSupplier = coreSupplier;
    }

    private boolean isCore(BlockState state) {
        return state.is(coreSupplier.get());
    }

    /** 右键转发给下方主方块 —— 这是「点上半没反应」的核心修复。 */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockPos below = pos.below();
        BlockState core = level.getBlockState(below);
        if (isCore(core)) {
            return core.getBlock().use(core, level, below, player, hand, hit);
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    /** 玩家挖掉上半时，连带把下方也破坏掉（掉落物品由下方给）。 */
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos below = pos.below();
        if (isCore(level.getBlockState(below))) {
            level.destroyBlock(below, !player.isCreative(), player);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    /** 下方不是主方块了就自己消失，避免留下浮空的半截。 */
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !isCore(neighborState)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /** 不允许被其它方块替换掉，否则会出现「上半被覆盖、下半还在」。 */
    @Override
    public boolean canBeReplaced(BlockState state, net.minecraft.world.item.context.BlockPlaceContext context) {
        return false;
    }

    /** 创造模式中键 / 选取方块不应该拿到这个半截。 */
    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    /** 让漏斗/活塞等「看向下方主方块」，避免半截被单独处理。 */
    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return false;
    }
}

package com.TovidY.kunluncontinent.block.klblock;

import com.TovidY.kunluncontinent.block.ModBlockEntities;
import com.TovidY.kunluncontinent.block.blockentity.LiandanluBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.List;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LiandanluBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    /** 两格高：下半 = 本体（带方块实体、可交互），上半 = 隐形占位（只挡放置、右键转发）。 */
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private final int tier;

    /**
     * 下半身（炉座 + 炉体 + 炉耳）。
     *
     * <p>⚠️ <b>所有坐标必须落在 0~16 内</b>。原来的形状用了 {@code -7 ~ 23}、{@code 21 ~ 31} 这类越界值，
     * 而方块只占一格 —— 越界部分的碰撞/射线行为不可靠，正是「上方放方块会卡没、对着上方点不开」的根源。</p>
     */
    private static final VoxelShape SHAPE_LOWER_NORTH = Shapes.or(
            Block.box(0, 0, 0, 16, 5, 16),     // 底部脚座
            Block.box(0, 5, 0, 16, 16, 16),    // 炉体
            Block.box(0, 10, 7, 16, 16, 9)     // 左右炉耳
    );

    /** 上半身（盖子 + 顶纽），坐标相对<b>上半格</b>，所以整体下移 16。 */
    private static final VoxelShape SHAPE_UPPER_NORTH = Shapes.or(
            Block.box(1, 0, 1, 15, 5, 15),     // 盖子下层
            Block.box(4, 5, 4, 12, 15, 12)     // 盖子顶纽
    );

    private static final VoxelShape[] LOWER_SHAPES = rotateAll(SHAPE_LOWER_NORTH);
    private static final VoxelShape[] UPPER_SHAPES = rotateAll(SHAPE_UPPER_NORTH);

    /** 按 NORTH/EAST/SOUTH/WEST 的顺序生成 4 个朝向。 */
    private static VoxelShape[] rotateAll(VoxelShape north) {
        return new VoxelShape[]{
                north,
                calculateRotation(north, Direction.EAST),
                calculateRotation(north, Direction.SOUTH),
                calculateRotation(north, Direction.WEST)
        };
    }

    private static VoxelShape pick(VoxelShape[] shapes, Direction facing) {
        return switch (facing) {
            case EAST -> shapes[1];
            case SOUTH -> shapes[2];
            case WEST -> shapes[3];
            default -> shapes[0];
        };
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        boolean upper = pState.getValue(HALF) == DoubleBlockHalf.UPPER;
        return pick(upper ? UPPER_SHAPES : LOWER_SHAPES, pState.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return this.getShape(pState, pLevel, pPos, pContext);
    }


    /**
     * 辅助工具：将 VoxelShape 绕 Y 轴旋转到指定方向
     */
    private static VoxelShape calculateRotation(VoxelShape src, Direction to) {
        VoxelShape[] buffer = new VoxelShape[]{src, Shapes.empty()};
        int times = (to.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;

        for (int i = 0; i < times; i++) {
            buffer[0].forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
                buffer[1] = Shapes.joinUnoptimized(
                        buffer[1],
                        Shapes.box(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX),
                        BooleanOp.OR
                );
            });
            buffer[0] = buffer[1];
            buffer[1] = Shapes.empty();
        }
        return buffer[0].optimize();
    }

    public LiandanluBlock(Properties pProperties, int tier) {
        super(pProperties.noCollission().noOcclusion());
        this.tier = tier;
    }

    public int getTier() {
        return this.tier;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        // 上半格是纯逻辑占位，模型由下半那块（31/16 高）一次画完，这里必须隐形
        return pState.getValue(HALF) == DoubleBlockHalf.UPPER ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, HALF, net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext pContext) {
        BlockPos pos = pContext.getClickedPos();
        // 两格高：上方被占就放不下（否则会出现「只有下半身」的残炉）
        if (pos.getY() >= pContext.getLevel().getMaxBuildHeight() - 1
                || !pContext.getLevel().getBlockState(pos.above()).canBeReplaced(pContext)) {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, pContext.getHorizontalDirection().getOpposite())
                .setValue(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
        // 补上半格：隐形、只负责挡放置和转发右键
        pLevel.setBlockAndUpdate(pPos.above(), pState.setValue(HALF, DoubleBlockHalf.UPPER));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return pState.getValue(HALF) == DoubleBlockHalf.LOWER
                ? new LiandanluBlockEntity(pPos, pState, this.tier)
                : null;
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        // 点上半身也当作在点炼炉 → 统一转到下半格（方块实体在那儿）
        BlockPos masterPos = pState.getValue(HALF) == DoubleBlockHalf.UPPER ? pPos.below() : pPos;
        if (!pLevel.isClientSide() && pPlayer instanceof ServerPlayer sp) {
            BlockEntity entity = pLevel.getBlockEntity(masterPos);
            if (entity instanceof LiandanluBlockEntity be) {
                NetworkHooks.openScreen(sp, be, masterPos);
            }
        }
        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.LIANDANLU_BE.get(), LiandanluBlockEntity::serverTick);
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        // 连带拆掉另一半，避免留下「半截炉子」
        if (!pState.is(pNewState.getBlock())) {
            DoubleBlockHalf half = pState.getValue(HALF);
            BlockPos otherPos = half == DoubleBlockHalf.LOWER ? pPos.above() : pPos.below();
            BlockState otherState = pLevel.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(HALF) != half) {
                pLevel.setBlockAndUpdate(otherPos, Blocks.AIR.defaultBlockState());
            }
        }

        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if (blockEntity instanceof LiandanluBlockEntity be) {
                be.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        Containers.dropItemStack(pLevel, pPos.getX(), pPos.getY(), pPos.getZ(), handler.getStackInSlot(i));
                    }
                });
            }
            super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
        }
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable BlockGetter pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
        pTooltip.add(Component.translatable("tooltip.kunluncontinent.liandanlu").withStyle(ChatFormatting.DARK_GRAY));
    }

    /**
     * 炼制中：炉口上方冒火焰 + 时不时响一声「火焰噼啪」。
     *
     * <p>完全照原版熔炉（{@code AbstractFurnaceBlock#animateTick}）的处理方式：
     * 火焰/烟每 tick 以一定概率生成，音效用 {@code SoundEvents.FURNACE_FIRE_CRACKLE}
     * 且只有 10% 概率播放 —— 这样才不会变成噪音轰炸。</p>
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        // ⚠️ 用方块状态 LIT 而不是 BE.isWorking()：BE 的 progress 不会自动同步给客户端
        //    （只有 getUpdateTag 被主动发送时才同步），客户端读到的永远是 0。
        //    方块状态是原生同步的，和原版熔炉一个做法。
        if (!state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)) {
            return;
        }
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return;
        }

        double x = pos.getX() + 0.5D;
        double z = pos.getZ() + 0.5D;
        // 炉子是两格高（模型到 32/16）。火焰要出现在「上面那一格的正中」，
        // 也就是 y + 1.5 —— 原来写 +1.02 正好在炉体内部，被模型挡住了看不见。
        double y = pos.getY() + 1.5D;

        // 顶部火焰（跳动的橘色火苗）
        if (random.nextDouble() < 0.55D) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME,
                    x + (random.nextDouble() - 0.5D) * 0.45D, y,
                    z + (random.nextDouble() - 0.5D) * 0.45D,
                    0.0D, 0.012D, 0.0D);
        }
        // 淡淡的烟，往上飘
        if (random.nextDouble() < 0.3D) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    x + (random.nextDouble() - 0.5D) * 0.3D, y + 0.25D,
                    z + (random.nextDouble() - 0.5D) * 0.3D,
                    0.0D, 0.02D, 0.0D);
        }
        // 偶尔一点火星
        if (random.nextDouble() < 0.12D) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.LAVA,
                    x, y, z, 0.0D, 0.0D, 0.0D);
        }

        // 音效：和原版熔炉一致（10% 概率 / 每 tick）
        if (random.nextDouble() < 0.1D) {
            level.playLocalSound(x, pos.getY(), z,
                    net.minecraft.sounds.SoundEvents.FURNACE_FIRE_CRACKLE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
    }
}

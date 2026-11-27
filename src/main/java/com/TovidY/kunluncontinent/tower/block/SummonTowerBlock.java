package com.TovidY.kunluncontinent.tower.block;

import com.TovidY.kunluncontinent.advancement.AchievementAPI;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.server.PacketSyncTowerTimer;
import com.TovidY.kunluncontinent.tower.TowerSpawnerEngine;
import com.TovidY.kunluncontinent.tower.floor.TowerFloorRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.stream.Stream;


public class SummonTowerBlock extends Block {

    /**
     * 开放层数锁定值。
     *
     * <p><b>0 = 不锁定</b>，跟随 {@link TowerFloorRegistry#getMaxAvailableFloor()}
     * （第 101 层起由公式无限延伸，所以默认不设终点）；
     * 想把进度锁在某一层（比如先只放到第 20 层）就把这里改成具体数字。</p>
     */
    private static final int LOCKED_MAX_FLOOR = 0;

    private static int maxAvailableFloor() {
        return LOCKED_MAX_FLOOR > 0 ? LOCKED_MAX_FLOOR : TowerFloorRegistry.getMaxAvailableFloor();
    }

    public SummonTowerBlock(Properties properties) {
        super(properties);
    }

    protected static final VoxelShape SHAPE = Stream.of(
            Block.box(1.0D, 0.0D, 2.0D, 15.0D, 8.0D, 14.0D),
            Block.box(3.0D, 8.0D, 4.0D, 13.0D, 26.0D, 12.0D),
            Block.box(2.0D, 26.0D, 3.0D, 14.0D, 32.0D, 13.0D)
    ).reduce(Shapes::or).get();

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    /**
     * 碰撞箱只取<b>下面那一格</b>（{@code [0, 16]}）。
     *
     * <p>{@link #getShape} 刻意做到 32 高（视觉上两格），但方块本身只占一个格子 ——
     * 原版对超出 {@code [0,1]} 的碰撞箱处理很糟：它会侵占上方格子的空间，
     * 导致「在上方放方块放不上去」、站在上面也会被挤压。碰撞箱限制在一格内就没事了。</p>
     *
     * <p>射线检测（右键）用的是 {@code getShape}，所以点上半部分仍然打得到这个方块、
     * {@code use} 能正常触发。</p>
     */
    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.level.block.Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        // 两格高：上方必须是可替换方块
        if (!context.getLevel().getBlockState(context.getClickedPos().above())
                .canBeReplaced(context)) {
            return null;
        }
        return this.defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @javax.annotation.Nullable net.minecraft.world.entity.LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        BlockPos above = pos.above();
        if (level.getBlockState(above).canBeReplaced()) {
            level.setBlock(above,
                    com.TovidY.kunluncontinent.block.ModBlocks.SUMMON_TOWER_UPPER.get()
                            .defaultBlockState(), 3);
        }
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos above = pos.above();
        if (level.getBlockState(above).is(
                com.TovidY.kunluncontinent.block.ModBlocks.SUMMON_TOWER_UPPER.get())) {
            level.removeBlock(above, false);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(attr -> {

                int floor = attr.getCurrentTowerFloor();
                int maxFloor = maxAvailableFloor();

                if ((floor + 1) > maxFloor) {
                    serverPlayer.sendSystemMessage(Component.literal("§6§l[昆仑大陆] §c无法进入，当前层数暂未开放（当前最高开放至第 " + maxFloor + " 层）！"));
                    return;
                }

                if (attr.isTowerChallenging()) {
                    serverPlayer.sendSystemMessage(Component.literal("§c[昆仑大陆] 历练已经开启，请专心迎敌！"));
                    return;
                }

                attr.setTowerLastActiveTick(serverPlayer.server.getTickCount());
                attr.setTowerChallenging(true);
                AchievementAPI.onTowerStart(serverPlayer);

                var floorData = TowerFloorRegistry.getFloorData(floor);
                NetworkHandler.sendToClient(new PacketSyncTowerTimer(floorData.timeLimitSeconds, true), serverPlayer);

                TowerSpawnerEngine.spawnFloorMonsters(serverPlayer, floor, pos);
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
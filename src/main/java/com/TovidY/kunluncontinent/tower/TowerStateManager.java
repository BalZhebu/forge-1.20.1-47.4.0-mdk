package com.TovidY.kunluncontinent.tower;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.worldgen.ModDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 幻境塔的<b>占用账本</b>：记录每一座塔当前被哪位玩家占用。
 *
 * <h3>这次改了什么</h3>
 * <ul>
 *   <li><b>不再缓存"总塔数"</b>：原来 {@code currentTotalTowers} 在类初始化时读一次
 *       {@code TowerPreBuilder.getTotalTowers()} 就固定了。而预生成实际只建
 *       10（客户端）/ 50（服务器）座 —— 如果账本先于预生成器初始化（例如玩家在大世界
 *       就按下了石印），它就会以为有 100 座塔，把玩家分到<b>根本没建过的空塔</b>里，
 *       传送过去直接掉虚空。现在每次分配都现读 {@link TowerPreBuilder#getBuiltTowers()}，
 *       只扫"确实已经建好"的区间。</li>
 *   <li><b>扩容建塔建到塔维度去</b>：原来用 {@code player.serverLevel()}（= 玩家当前所在维度，
 *       通常是大世界）当目标维度，池子满了就会把一座塔<b>盖在大世界的 x=towerId*300 处</b>。
 *       现在固定取塔维度。</li>
 *   <li>日志从 {@code System.out} 换成 {@link KlMain#LOGGER}。</li>
 * </ul>
 *
 * <p>分配/释放都加了 {@code synchronized}（与原实现一致）：账本被玩家进塔、死亡、
 * 换维度多条路径同时动，虽然都在主线程，但保持串行更不容易出错。</p>
 */
public final class TowerStateManager {

    /** 每座塔当前是谁在挑战（KEY: 塔 id，VALUE: 玩家 UUID）。 */
    private static final Map<Integer, UUID> TOWER_OCCUPANCY = new HashMap<>();

    private TowerStateManager() {
    }

    /**
     * 为准备进入的玩家挑一座空闲塔并立刻占用。
     *
     * @return 塔 id；<b>-1</b> 表示现在一座都进不去（还在预生成 / 塔维度没加载）
     */
    /** 塔位间距（与 {@code StoneStampBlock} 的传送坐标保持一致）。 */
    public static final double TOWER_STRIDE = 300.0D;
    /**
     * 清理半径。
     *
     * <p>⚠️ 不能取「间距的一半(150)」：{@code getEntitiesOfClass} 只看<b>已加载区块</b>里的实体，
     * 半径 150 会覆盖 19×19 = 361 个区块，绝大多数根本没加载，清了个寂寞。
     * 塔主体 + 掉落物扩散范围 60 格足够，而且基本都在玩家传送后已加载的区块内。</p>
     */
    public static final double CLEAR_RADIUS = 60.0D;

    /**
     * 清空某个塔位范围内的所有非玩家实体。
     *
     * <p><b>为什么需要</b>：塔位是<b>复用</b>的（玩家离开后 {@code releaseTower} 会把编号放回池子，
     * 下一个玩家可能拿到同一个位面）。上一个玩家留下的掉落物、召唤物、残留怪物、
     * 甚至他自己放的实体都会留在原地 —— 多人服务器里表现为「刚进去就有一堆东西」。</p>
     *
     * <p><b>为什么只清半径 60 而不是整个维度</b>：塔位按 {@code id * 300} 排布，一个维度里可能
     * 有多个玩家同时在不同的塔位打。整维度 {@code discard} 会把隔壁玩家正在打的怪一起清掉。</p>
     *
     * <p>⚠️ <b>实体只存在于已加载的区块里</b>。所以这个方法的调用点选在
     * {@code releaseTower}（玩家离开塔的瞬间）—— 那时他已经在塔里活动过，
     * 走过的区块都是加载状态。进入时调用会被区块加载时序坑掉，见 {@link #clearTowerOnRelease}。</p>
     *
     * <p>⚠️ 必须先复制成列表再 discard：{@code discard} 会改动实体列表，边遍历边删会 CME。</p>
     */
    public static int clearTowerArea(net.minecraft.server.level.ServerLevel level, int towerId) {
        double cx = towerId * TOWER_STRIDE;

        // ==================================================================================
        //  🚨 必须先强制加载区块 —— 这是第一版失效的真正原因
        //
        //  `getEntitiesOfClass` 只遍历【已加载区块】的实体。玩家刚 teleportTo 过来时，
        //  服务端只保证他脚下那一两个区块是加载的，塔主体（15 格外）和上一场战斗留下的
        //  掉落物所在区块**根本没加载**，实体压根不在内存里 → 清了个寂寞。
        // ==================================================================================
        int minChunkX = (int) Math.floor((cx - CLEAR_RADIUS) / 16.0D);
        int maxChunkX = (int) Math.floor((cx + CLEAR_RADIUS) / 16.0D);
        int minChunkZ = (int) Math.floor(-CLEAR_RADIUS / 16.0D);
        int maxChunkZ = (int) Math.floor(CLEAR_RADIUS / 16.0D);
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                // getChunk(int,int) 是同步强制加载（generate=true），返回后该区块实体已进内存
                level.getChunk(chunkX, chunkZ);
            }
        }

        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(
                cx - CLEAR_RADIUS, level.getMinBuildHeight(), -CLEAR_RADIUS,
                cx + CLEAR_RADIUS, level.getMaxBuildHeight(), CLEAR_RADIUS);

        java.util.List<net.minecraft.world.entity.Entity> toRemove = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity e : level.getEntitiesOfClass(
                net.minecraft.world.entity.Entity.class, area,
                e -> !(e instanceof net.minecraft.server.level.ServerPlayer))) {
            toRemove.add(e);
        }
        for (net.minecraft.world.entity.Entity e : toRemove) {
            e.discard();
        }
        return toRemove.size();
    }

    public static synchronized int allocateFreeTower(ServerPlayer player) {
        UUID playerUUID = player.getUUID();

        // 1. 防呆：已经在某座塔里的（掉线重连等）直接回原塔
        for (Map.Entry<Integer, UUID> entry : TOWER_OCCUPANCY.entrySet()) {
            if (entry.getValue().equals(playerUUID)) {
                return entry.getKey();
            }
        }

        // 2. 只在【已建成】的区间里找空位 —— 未建好的塔分出去就是掉虚空
        int built = TowerPreBuilder.getBuiltTowers();
        for (int i = 0; i < built; i++) {
            if (!TOWER_OCCUPANCY.containsKey(i)) {
                TOWER_OCCUPANCY.put(i, playerUUID);
                KlMain.LOGGER.info("[昆仑大陆] 幻境塔分配：{} → 第 {} 座", player.getName().getString(), i + 1);
                return i;
            }
        }

        // 3. 池子满了：预生成还没跑完就先别给（否则给的是空塔）
        if (TowerPreBuilder.isGenerating()) {
            KlMain.LOGGER.info("[昆仑大陆] 幻境塔分配失败：{} 想进塔，但预生成尚未完成（已建 {} 座）",
                    player.getName().getString(), built);
            return -1;
        }

        // 4. 现场扩容：⚠️ 目标维度必须是【塔维度】，不是玩家当前所在的大世界
        ServerLevel towerLevel = player.server.getLevel(ModDimensions.TOWER_REALM_LEVEL_KEY);
        if (towerLevel == null) {
            KlMain.LOGGER.error("[昆仑大陆] 幻境塔分配失败：塔维度未加载，无法为 {} 扩建",
                    player.getName().getString());
            return -1;
        }

        int newTowerId = built;
        KlMain.LOGGER.info("[昆仑大陆] 幻境塔已满（{} 座），为 {} 现场扩建第 {} 座",
                built, player.getName().getString(), newTowerId + 1);

        TowerPreBuilder.buildSingleTowerDirectly(towerLevel, newTowerId);
        TOWER_OCCUPANCY.put(newTowerId, playerUUID);
        return newTowerId;
    }

    /**
     * 玩家离开（挑战完成 / 死亡 / 退出）时释放他的塔。
     *
     * <p>人走茶凉：塔立刻回到公共池，后面的人可以复用。</p>
     */
    public static synchronized void releaseTower(ServerPlayer player) {
        UUID playerUUID = player.getUUID();
        TOWER_OCCUPANCY.entrySet().removeIf(entry -> {
            if (entry.getValue().equals(playerUUID)) {
                // ======================================================================
                //  ⭐ 清场放在「释放」这一刻，而不是「进入」时
                //
                //  进入时清不掉是个死结：`teleportTo` 只保证玩家脚下 1~2 个区块加载，
                //  塔主体（+15 格）和掉落物所在区块多半没加载，`getEntitiesOfClass`
                //  静默返回空 —— 试过强制 getChunk 也不稳定。
                //
                //  而「离开」这个时刻，玩家已经在塔里打了一阵：
                //  · 他走遍/看到过的区块全部是加载状态；
                //  · 失败死亡、主动石碑离开、违规踢出，三个入口都在塔内触发；
                //  这时清理覆盖率最高，也不用再赌区块加载。
                // ======================================================================
                clearTowerOnRelease(player, entry.getKey());
                KlMain.LOGGER.info("[昆仑大陆] 幻境塔释放：{} 离开第 {} 座，该塔转为空闲",
                        player.getName().getString(), entry.getKey() + 1);
                return true;
            }
            return false;
        });
    }

    /** 释放前清掉该塔位的遗留实体（只在已加载区块里操作，不主动加载）。 */
    private static void clearTowerOnRelease(ServerPlayer player, int towerId) {
        net.minecraft.server.MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        net.minecraft.server.level.ServerLevel towerLevel = server.getLevel(
                com.TovidY.kunluncontinent.worldgen.ModDimensions.TOWER_REALM_LEVEL_KEY);
        if (towerLevel == null) {
            return;
        }
        int cleared = clearTowerArea(towerLevel, towerId);
        if (cleared > 0) {
            KlMain.LOGGER.info("[昆仑大陆] 幻境塔清理：第 {} 座清除了 {} 个遗留实体",
                    towerId + 1, cleared);
        }
    }

    /** 清空所有占用（服务器关服/重载时用）。 */
    public static synchronized void clearAllOccupancy() {
        TOWER_OCCUPANCY.clear();
    }
}

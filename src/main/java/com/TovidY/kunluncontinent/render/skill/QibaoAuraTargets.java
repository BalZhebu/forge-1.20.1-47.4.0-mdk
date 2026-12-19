package com.TovidY.kunluncontinent.render.skill;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端「谁身上该画几道七宝光环」的镜像表（由 {@code S2CQibaoAuraPacket} 维护）。
 *
 * <h3>为什么需要它</h3>
 * <p>七宝光环原先只读<b>本地玩家自己的 capability</b>（{@code qibaoAuraRings}），
 * 而 capability 只同步给本人 —— 所以「被增幅的其他人/生物」永远不显示光环。
 * 和 {@code BindTargets} 同一套解法：服务端每 10 tick 推一份
 * 「实体 id → 道数」的全量快照，客户端按 {@link #TTL_TICKS} 到期自动清理。</p>
 *
 * <p>⚠️ 纯数据类，不 import 任何客户端类型，专用服务器加载也无害。</p>
 */
public final class QibaoAuraTargets {

    /** 快照有效期（tick）。服务端 10 tick 重发一次，留 3 倍余量。 */
    public static final int TTL_TICKS = 30;

    /** entityId → (道数, 到期时间)。 */
    private static final Map<Integer, Entry> TABLE = new HashMap<>();

    private QibaoAuraTargets() {
    }

    private record Entry(int rings, long expireAt) {
    }

    /** 收到全量快照：整表替换（不做增量，避免漏清除）。 */
    public static void accept(int[] entityIds, int[] rings, long gameTime) {
        TABLE.clear();
        if (entityIds == null || rings == null) {
            return;
        }
        long expireAt = gameTime + TTL_TICKS;
        int n = Math.min(entityIds.length, rings.length);
        for (int i = 0; i < n; i++) {
            if (rings[i] > 0) {
                TABLE.put(entityIds[i], new Entry(rings[i], expireAt));
            }
        }
    }

    /** 该实体这一帧该画几道环（过期即 0）。 */
    public static int ringsOf(int entityId, long gameTime) {
        Entry e = TABLE.get(entityId);
        if (e == null) {
            return 0;
        }
        if (e.expireAt() < gameTime) {
            TABLE.remove(entityId);
            return 0;
        }
        return e.rings();
    }

    /** 退出世界 / 断线时清空。 */
    public static void clear() {
        TABLE.clear();
    }
}

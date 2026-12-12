package com.TovidY.kunluncontinent.render.skill;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * 客户端「谁该画哪一种绑定特效」的镜像表（由 {@code S2CBindTargetsPacket} 维护）。
 *
 * <h3>为什么需要它</h3>
 * <p>原版 1.20.1 <b>只同步玩家自己和骑乘载具的 MobEffect</b>，生物身上的效果从不下发
 * （见 {@code S2CBindTargetsPacket} 的类注释）。所以所有挂在<b>生物</b>身上的
 * 表现层效果（禁锢金链、缠绕绿藤、蛛网、护盾）在客户端用 {@code hasEffect} 永远查不到，
 * 必须靠服务端下发 id 快照。</p>
 *
 * <p>服务端每 10 tick 发一次全量快照，这里按「种类」分别记 {@value #TTL_TICKS} tick 的到期时间：
 * 目标死亡 / 效果结束 / 断流时最多 1.5 秒自然失效，不需要额外的清除包。</p>
 *
 * <p>⚠️ 本类是纯数据（不 import 任何客户端类），放普通包也不会拖累专用服务器。</p>
 */
public final class BindTargets {

    /** 快照有效期（tick）。服务端 10 tick 重发一次，留 3 倍余量。 */
    public static final int TTL_TICKS = 30;

    /** 绑定特效的种类（与 {@code ModEffects} 一一对应）。 */
    public enum Kind {
        /** 禁锢金链 —— {@code JINGU}。 */
        JINGU,
        /** 缠绕绿藤 —— {@code LANYIN_VINE_BIND}。 */
        VINE,
        /** 蛛网束缚 —— {@code LANYIN_WEB_BIND}。 */
        WEB,
        /** 邪魔镜护盾 —— {@code MIRROR_SHIELD}。 */
        SHIELD
    }

    private static final Map<Kind, Map<Integer, Long>> EXPIRY = new EnumMap<>(Kind.class);

    static {
        for (Kind kind : Kind.values()) {
            EXPIRY.put(kind, new HashMap<>());
        }
    }

    private BindTargets() {
    }

    /** 收到某一种类的全量快照：直接替换整张表（不做增量，避免漏清除）。 */
    public static void accept(Kind kind, int[] entityIds, long gameTime) {
        Map<Integer, Long> table = EXPIRY.get(kind);
        table.clear();
        if (entityIds == null || entityIds.length == 0) {
            return;
        }
        long expireAt = gameTime + TTL_TICKS;
        for (int id : entityIds) {
            table.put(id, expireAt);
        }
    }

    /** 该实体这一帧是否该画这种特效（过期即视为没有）。 */
    public static boolean contains(Kind kind, int entityId, long gameTime) {
        Map<Integer, Long> table = EXPIRY.get(kind);
        Long expireAt = table.get(entityId);
        if (expireAt == null) {
            return false;
        }
        if (expireAt < gameTime) {
            table.remove(entityId);
            return false;
        }
        return true;
    }

    /** 退出世界 / 断线时清空。 */
    public static void clear() {
        for (Map<Integer, Long> table : EXPIRY.values()) {
            table.clear();
        }
    }
}

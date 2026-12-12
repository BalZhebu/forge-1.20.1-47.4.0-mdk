package com.TovidY.kunluncontinent.network.server;

import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 「挂在实体身上的技能特效」目标同步（服务端 → 客户端）。
 *
 * <h3>为什么必须有这个包（根因）</h3>
 * <p>原版 1.20.1 <b>只把「玩家自己」和「自己正在骑乘的载具」上挂的 MobEffect 发给客户端</b>：</p>
 * <ul>
 *   <li>{@code LivingEntity#onEffectAdded} → {@code sendEffectToPassengers}：只给<b>乘客</b>发；</li>
 *   <li>{@code PlayerList#placeNewPlayer} / {@code ServerPlayer#restoreFrom}：进服、重生、换维度时
 *       补发<b>自己身上</b>的效果。</li>
 * </ul>
 * <p>生物（怪物、NPC、动物）身上的效果<b>从不下发到任何客户端</b>，也不在
 * {@code ServerEntity} / {@code ChunkMap.TrackedEntity} 的同步字段里。所以：服务端
 * {@code hasEffect} 为真、控制/伤害确实生效，但客户端对生物恒为 {@code false} ——
 * 纯客户端扫描的渲染器一个目标都扫不到，特效只对玩家自己可见。</p>
 *
 * <h3>本包做什么</h3>
 * <p>一次带四种特效各自的「该画哪些实体」id 快照：</p>
 * <ul>
 *   <li>{@code jingu} —— 禁锢金链（{@code JINGU}）；</li>
 *   <li>{@code vine} —— 缠绕绿藤（{@code LANYIN_VINE_BIND}）；</li>
 *   <li>{@code web} —— 蛛网束缚（{@code LANYIN_WEB_BIND}）；</li>
 *   <li>{@code shield} —— 邪魔镜护盾（{@code MIRROR_SHIELD}）。</li>
 * </ul>
 * <p>服务端每 {@code 10} tick 重发一次全量快照；客户端自带 {@code 30} tick 到期时间，
 * 中断/死亡后最多 1.5 秒消失，不依赖额外的清除包。</p>
 */
public class S2CBindTargetsPacket {

    private static final int[] EMPTY = new int[0];

    private final int[] jingu;
    private final int[] vine;
    private final int[] web;
    private final int[] shield;

    public S2CBindTargetsPacket(int[] jingu, int[] vine, int[] web, int[] shield) {
        this.jingu = jingu == null ? EMPTY : jingu;
        this.vine = vine == null ? EMPTY : vine;
        this.web = web == null ? EMPTY : web;
        this.shield = shield == null ? EMPTY : shield;
    }

    /** 发给单个玩家（每名玩家只收到自己视野内的目标）。 */
    public static void send(ServerPlayer player, int[] jingu, int[] vine, int[] web, int[] shield) {
        if (player == null || NetworkHandler.INSTANCE == null) {
            return;
        }
        NetworkHandler.sendToClient(new S2CBindTargetsPacket(jingu, vine, web, shield), player);
    }

    public static void encode(S2CBindTargetsPacket msg, FriendlyByteBuf buffer) {
        write(buffer, msg.jingu);
        write(buffer, msg.vine);
        write(buffer, msg.web);
        write(buffer, msg.shield);
    }

    public static S2CBindTargetsPacket decode(FriendlyByteBuf buffer) {
        int[] jingu = read(buffer);
        int[] vine = read(buffer);
        int[] web = read(buffer);
        int[] shield = read(buffer);
        return new S2CBindTargetsPacket(jingu, vine, web, shield);
    }

    public static void handle(S2CBindTargetsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        // 客户端逻辑统一在 ClientPacketHandlers（本类不能出现 Minecraft/ClientLevel）
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.bindTargets(msg.jingu, msg.vine, msg.web, msg.shield)));
        ctx.get().setPacketHandled(true);
    }

    private static void write(FriendlyByteBuf buffer, int[] ids) {
        buffer.writeVarInt(ids.length);
        for (int id : ids) {
            buffer.writeVarInt(id);
        }
    }

    private static int[] read(FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        if (size <= 0) {
            return EMPTY;
        }
        int[] ids = new int[size];
        for (int i = 0; i < size; i++) {
            ids[i] = buffer.readVarInt();
        }
        return ids;
    }
}

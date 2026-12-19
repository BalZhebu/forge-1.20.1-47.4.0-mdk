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
 * 七宝光环的「实体 → 道数」快照（服务端 → 客户端）。
 *
 * <p>光环本身是客户端渲染（{@code QibaoAuraRenderer}）。本地玩家靠自己的
 * capability 知道道数，但<b>被增幅的其他人/生物</b>的道数客户端无从得知
 * （capability 只同步给本人、生物身上更没有），所以由服务端每 10 tick 推一份全量快照，
 * 客户端存进 {@code QibaoAuraTargets}（30 tick 自动过期）。</p>
 *
 * <p>道数 = 该实体身上七宝系效果的数量（六个增益 + 真身，最多 7）。</p>
 */
public class S2CQibaoAuraPacket {

    private static final int[] EMPTY = new int[0];

    private final int[] entityIds;
    private final int[] rings;

    public S2CQibaoAuraPacket(int[] entityIds, int[] rings) {
        this.entityIds = entityIds == null ? EMPTY : entityIds;
        this.rings = rings == null ? EMPTY : rings;
    }

    /** 发给单个玩家（每名玩家只收到自己视野内的目标）。 */
    public static void send(ServerPlayer player, int[] entityIds, int[] rings) {
        if (player == null || NetworkHandler.INSTANCE == null) {
            return;
        }
        NetworkHandler.sendToClient(new S2CQibaoAuraPacket(entityIds, rings), player);
    }

    public static void encode(S2CQibaoAuraPacket msg, FriendlyByteBuf buffer) {
        buffer.writeVarInt(msg.entityIds.length);
        for (int id : msg.entityIds) {
            buffer.writeVarInt(id);
        }
        buffer.writeVarInt(msg.rings.length);
        for (int r : msg.rings) {
            buffer.writeVarInt(r);
        }
    }

    public static S2CQibaoAuraPacket decode(FriendlyByteBuf buffer) {
        int n = buffer.readVarInt();
        int[] ids = new int[n];
        for (int i = 0; i < n; i++) {
            ids[i] = buffer.readVarInt();
        }
        int m = buffer.readVarInt();
        int[] rings = new int[m];
        for (int i = 0; i < m; i++) {
            rings[i] = buffer.readVarInt();
        }
        return new S2CQibaoAuraPacket(ids, rings);
    }

    public static void handle(S2CQibaoAuraPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.qibaoAura(msg.entityIds, msg.rings)));
        ctx.get().setPacketHandled(true);
    }
}

package com.TovidY.kunluncontinent.network.server;

import com.TovidY.kunluncontinent.capability.faction.FactionEntry;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.ClientPacketHandlers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * 阵营面板：<b>自己名单</b>的全量快照（服务端 → 客户端）。
 *
 * <p>只在开面板 / 名单变动 / 对方接受结盟时发一次（不是周期包），
 * 因为名单是低频变更的数据，没必要每 tick 同步。</p>
 */
public class S2CFactionListPacket {

    private final CompoundTag data;

    public S2CFactionListPacket(CompoundTag data) {
        this.data = data == null ? new CompoundTag() : data;
    }

    public static void send(ServerPlayer player, List<FactionEntry> entries) {
        if (player == null || NetworkHandler.INSTANCE == null) {
            return;
        }
        NetworkHandler.sendToClient(new S2CFactionListPacket(FactionEntry.saveRoot(entries)), player);
    }

    public static void encode(S2CFactionListPacket msg, FriendlyByteBuf buffer) {
        buffer.writeNbt(msg.data);
    }

    public static S2CFactionListPacket decode(FriendlyByteBuf buffer) {
        return new S2CFactionListPacket(buffer.readNbt());
    }

    public static void handle(S2CFactionListPacket msg, Supplier<NetworkEvent.Context> ctx) {
        // 客户端逻辑统一在 ClientPacketHandlers（本类不能出现 Minecraft/ClientLevel）
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.factionList(msg.data)));
        ctx.get().setPacketHandled(true);
    }
}

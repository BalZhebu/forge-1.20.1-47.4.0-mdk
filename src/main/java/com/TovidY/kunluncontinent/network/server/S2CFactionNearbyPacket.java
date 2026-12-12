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
 * 阵营面板：「附近可加入的实体」快照（服务端 → 客户端）。
 *
 * <p>只带展示需要的字段（UUID / 类型 / 名字），
 * 加入时客户端回传的是 UUID，服务端再按距离 + 存活重新校验 —— 客户端说什么不算数。</p>
 *
 * <p>不周期推送：面板上有「刷新附近」按钮，打开面板时也会刷一次。</p>
 */
public class S2CFactionNearbyPacket {

    private final CompoundTag data;

    public S2CFactionNearbyPacket(CompoundTag data) {
        this.data = data == null ? new CompoundTag() : data;
    }

    public static void send(ServerPlayer player, List<FactionEntry> entries) {
        if (player == null || NetworkHandler.INSTANCE == null) {
            return;
        }
        NetworkHandler.sendToClient(new S2CFactionNearbyPacket(FactionEntry.saveRoot(entries)), player);
    }

    public static void encode(S2CFactionNearbyPacket msg, FriendlyByteBuf buffer) {
        buffer.writeNbt(msg.data);
    }

    public static S2CFactionNearbyPacket decode(FriendlyByteBuf buffer) {
        return new S2CFactionNearbyPacket(buffer.readNbt());
    }

    public static void handle(S2CFactionNearbyPacket msg, Supplier<NetworkEvent.Context> ctx) {
        // 客户端逻辑统一在 ClientPacketHandlers（本类不能出现 Minecraft/ClientLevel）
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.factionNearby(msg.data)));
        ctx.get().setPacketHandled(true);
    }
}

package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSupport;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 七宝琉璃塔「临时增幅」：客户端准心对非敌对实体指满 3 秒后发一次。
 *
 * <p>服务端在 {@link QibaoSupport#applyTemporary} 里复核一切
 * （武魂 / 选中槽位 / 敌对判定 / 20 格距离 / 名额 / 精神力），客户端传什么都无法越权。</p>
 */
public class CPacketQibaoBuffTarget {

    private final int targetId;

    public CPacketQibaoBuffTarget(int targetId) {
        this.targetId = targetId;
    }

    public static void encode(CPacketQibaoBuffTarget msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.targetId);
    }

    public static CPacketQibaoBuffTarget decode(FriendlyByteBuf buf) {
        return new CPacketQibaoBuffTarget(buf.readVarInt());
    }

    public static void handle(CPacketQibaoBuffTarget msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            QibaoSupport.applyTemporary(sender, msg.targetId);
        });
        ctx.get().setPacketHandled(true);
    }
}

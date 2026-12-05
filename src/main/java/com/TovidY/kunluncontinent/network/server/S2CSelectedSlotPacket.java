package com.TovidY.kunluncontinent.network.server;

import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/**
 * 选中魂技槽位的服务端权威同步（单体魂技「锁定释放」专用）。
 *
 * <p>选中槽位（{@code selectedSkillIndexMap}）刻意不进 NBT，客户端本有一份本地镜像
 * （见 {@code SkillTargetingClient}）。镜像可能在轮换 / 直发 / 轮盘三条路径上漂移，
 * 一旦漂移，客户端就会判错「当前槽位是不是单体技」→ 长按 V 的瞄准静默失效。
 * 所以凡是服务端 {@code setSelectedSkillSlot} 的地方，都补发本包兜底校正。</p>
 */
public class S2CSelectedSlotPacket {

    private final int slot;

    public S2CSelectedSlotPacket(int slot) {
        this.slot = slot;
    }

    /** 发给玩家本人（服务端改完选中槽位后调用）。 */
    public static void send(ServerPlayer player, int slot) {
        if (player == null || NetworkHandler.INSTANCE == null) {
            return;
        }
        NetworkHandler.sendToClient(new S2CSelectedSlotPacket(slot), player);
    }

    public static void encode(S2CSelectedSlotPacket msg, FriendlyByteBuf buffer) {
        buffer.writeInt(msg.slot);
    }

    public static S2CSelectedSlotPacket decode(FriendlyByteBuf buffer) {
        return new S2CSelectedSlotPacket(buffer.readInt());
    }

    public static void handle(S2CSelectedSlotPacket msg, Supplier<NetworkEvent.Context> ctx) {
        // 客户端逻辑统一在 ClientPacketHandlers（本类不能出现 Minecraft/ClientLevel）
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.selectedSlotSync(msg.slot)));
        ctx.get().setPacketHandled(true);
    }
}

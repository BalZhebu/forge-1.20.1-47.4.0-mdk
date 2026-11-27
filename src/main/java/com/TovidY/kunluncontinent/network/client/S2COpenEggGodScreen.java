package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.network.NetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务端 → 客户端：打开「彩蛋神位」界面（99 级岔路 / 取名）。
 *
 * <p>没有负载：界面要显示什么，全部从本地 capability 读（岔路状态、信仰、目标经验都在里面，
 * 由 {@code SPacketPlayerAttribute} 同步）。</p>
 *
 * <p>⚠️ 本类不能出现任何 {@code Screen}/{@code Minecraft} 引用 —— 专用服务器加载到会崩
 * （{@code Attempted to load class ... for invalid dist DEDICATED_SERVER}）。
 * 统一走 {@link ClientPacketHandlers}。</p>
 */
public class S2COpenEggGodScreen {

    public S2COpenEggGodScreen() {
    }

    public S2COpenEggGodScreen(FriendlyByteBuf buf) {
        // 无负载
    }

    public void encode(FriendlyByteBuf buf) {
        // 无负载
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> ClientPacketHandlers::openEggGodScreen));
        context.setPacketHandled(true);
    }

    public static void sendTo(net.minecraft.server.level.ServerPlayer player) {
        NetworkHandler.INSTANCE.sendTo(new S2COpenEggGodScreen(),
                player.connection.connection,
                net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT);
    }
}

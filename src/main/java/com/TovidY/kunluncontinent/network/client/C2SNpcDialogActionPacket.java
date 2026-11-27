package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity;
import com.TovidY.kunluncontinent.screen.playernpc.buy.BuyMenu;
import com.TovidY.kunluncontinent.screen.playernpc.shoumai.SellMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Supplier;

public class C2SNpcDialogActionPacket {
    private final int entityId;
    private final int actionId; // 0: 交易, 1: 切磋, 2: 出售, 3: 离开

    public C2SNpcDialogActionPacket(int entityId, int actionId) {
        this.entityId = entityId;
        this.actionId = actionId;
    }

    public C2SNpcDialogActionPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.actionId = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.actionId);
    }

    public static void handle(C2SNpcDialogActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            Entity entity = player.level().getEntity(msg.entityId);
            if (!(entity instanceof PlayerNpcEntity npc)) return;

            switch (msg.actionId) {
                case 0 -> openBuyMenu(player, npc);   // 自建交易栏，替掉原版 MerchantMenu
                case 1 -> npc.startSparring(player);
                case 2 -> openSellMenu(player, npc);
                case 3 -> {} // 离开，无操作
                default -> {}
            }
        });
        context.setPacketHandled(true);
    }

    /**
     * 打开自建的<b>购买</b>界面（替代原版 {@code MerchantMenu}）。
     *
     * <p>原版交易只有两个支付槽、且一次交易量被 offer 的 result.count 卡死；
     * 新界面把商品全铺成只读格，再配「×1/×8/×16/×64」的数量档，一次能成交满堆叠。</p>
     */
    private static void openBuyMenu(ServerPlayer player, PlayerNpcEntity npc) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.VILLAGER_YES, SoundSource.PLAYERS, 1.0f, 1.0f);

        // 🚨 必须把商品写进附加 buffer：客户端要按同样的数量建槽，
        //    否则 AbstractContainerMenu 双端槽位数不一致，物品同步会整体错位
        //    （表现就是「商品全空、背包串行」）。
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                        (containerId, inventory, p) -> new BuyMenu(containerId, inventory, npc),
                        Component.literal("交易")),
                buf -> BuyMenu.BuyEntry.write(buf,
                        BuyMenu.collectEntries(npc, BuyMenu.isListDescending(player))));
    }

    /** 打开 NPC 售卖界面 */
    private static void openSellMenu(ServerPlayer player, PlayerNpcEntity npc) {
        Level level = player.level();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.VILLAGER_YES, SoundSource.PLAYERS, 1.0f, 1.0f);

        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (containerId, inventory, p) -> new SellMenu(containerId, inventory, npc),
                Component.literal("出售物品")
        ));
    }
}

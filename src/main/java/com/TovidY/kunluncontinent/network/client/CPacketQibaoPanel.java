package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import com.TovidY.kunluncontinent.item.ModItems;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSupport;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 七宝专属面板（技能轮盘 →「技能编辑」）的两个动作：
 * <ul>
 *   <li>{@link #GIVE_WAND}：发一根白名单木棍；</li>
 *   <li>{@link #REMOVE}：把某个 UUID 从常增幅名单里移除（payload = UUID 字符串）。</li>
 * </ul>
 *
 * <p>服务端统一校验「当前开启的武魂是不是七宝琉璃塔」—— 面板虽然是客户端打开的，
 * 动作仍然不能越权。</p>
 */
public class CPacketQibaoPanel {

    public static final int GIVE_WAND = 0;
    public static final int REMOVE = 1;

    private final int action;
    private final String payload;

    public CPacketQibaoPanel(int action, String payload) {
        this.action = action;
        this.payload = payload == null ? "" : payload;
    }

    public static void encode(CPacketQibaoPanel msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.action);
        buf.writeUtf(msg.payload);
    }

    public static CPacketQibaoPanel decode(FriendlyByteBuf buf) {
        return new CPacketQibaoPanel(buf.readVarInt(), buf.readUtf());
    }

    public static void handle(CPacketQibaoPanel msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            PlayerAttributeCapability cap = sender.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .orElse(null);
            if (cap == null || !Wuhunname.qibaoliulita.equals(cap.getWuhunName())) {
                sender.displayClientMessage(Component.literal("§c请先开启七宝琉璃塔武魂"), true);
                return;
            }
            switch (msg.action) {
                case GIVE_WAND -> {
                    ItemStack stack = new ItemStack(ModItems.QIBAO_WAND.get());
                    if (!sender.getInventory().add(stack)) {
                        sender.drop(stack, false);
                    }
                    sender.displayClientMessage(Component.literal("§b[七宝] 已发放白名单木棍：右键玩家加入常增幅名单"), true);
                }
                case REMOVE -> {
                    try {
                        UUID id = UUID.fromString(msg.payload);
                        if (cap.removeQibaoWhitelist(id)) {
                            sender.displayClientMessage(Component.literal("§7[七宝] 已从常增幅名单移除。"), true);
                            SynsAPI.synsPlayerAttribute(sender);
                        }
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                default -> {
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }

    // 便于面板侧构造
    public static CPacketQibaoPanel giveWand() {
        return new CPacketQibaoPanel(GIVE_WAND, "");
    }

    public static CPacketQibaoPanel remove(UUID id) {
        return new CPacketQibaoPanel(REMOVE, id.toString());
    }
}

package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.godclass.egg.EggGodPath;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务端：彩蛋神位界面的操作。
 *
 * <p>三种动作：</p>
 * <ul>
 *   <li>{@link #CHOOSE_FIND} 选「寻找其他神位」→ 永久退出彩蛋；</li>
 *   <li>{@link #CHOOSE_SELF} 选「我独自成神」→ 锁定目标经验，开始累积信仰；</li>
 *   <li>{@link #SUBMIT_NAME} 提交自创神位名 → 真正封神。</li>
 * </ul>
 *
 * <p>⚠️ 岔路只能选一次：服务端会重新校验 {@code eggGodChoice == 0}，防止客户端重放包改主意
 * （用户明确要求「确认后不可修改」）。</p>
 */
public class C2SEggGodAction {

    public static final int CHOOSE_FIND = 1;
    public static final int CHOOSE_SELF = 2;
    public static final int SUBMIT_NAME = 3;

    private final int action;
    private final String name;

    public C2SEggGodAction(int action, String name) {
        this.action = action;
        this.name = name == null ? "" : name;
    }

    public C2SEggGodAction(FriendlyByteBuf buf) {
        this.action = buf.readVarInt();
        this.name = buf.readUtf(64);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.action);
        buf.writeUtf(this.name, 64);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            PlayerAttributeCapability cap = EggGodPath.cap(player);
            if (cap == null) {
                return;
            }

            switch (this.action) {
                case CHOOSE_FIND -> {
                    // 只能从「未选」变成 1，避免重放改成别的
                    if (cap.getEggGodChoice() == EggGodPath.CHOICE_NONE) {
                        cap.setEggGodChoice(EggGodPath.CHOICE_FIND);
                        player.sendSystemMessage(Component.literal(
                                "§a你决定去寻找这个世界上已有的神位。"));
                        SynsAPI.synsPlayerAttribute(player);
                    }
                }
                case CHOOSE_SELF -> {
                    if (cap.getEggGodChoice() == EggGodPath.CHOICE_NONE) {
                        cap.setEggGodChoice(EggGodPath.CHOICE_SELF);
                        // 目标经验在「选路那一刻」算一次并锁死
                        EggGodPath.lockTargetExp(cap);
                        player.sendSystemMessage(Component.literal(
                                "§6你选择了独自成神 —— 从此再也接不到任何神考。"));
                        player.sendSystemMessage(Component.literal(
                                "§e引导书内似乎新增了一些内容？去看看吧？也许对自创神位有什么帮助？"));
                        SynsAPI.synsPlayerAttribute(player);
                    }
                }
                case SUBMIT_NAME -> {
                    // 只有「独自成神」的玩家能提交名字
                    if (cap.getEggGodChoice() != EggGodPath.CHOICE_SELF) {
                        return;
                    }
                    // 已封神：只有自创神位允许改名（正常神位名字是固定的）
                    if (cap.isGod()) {
                        if (!EggGodPath.CUSTOM_GOD_ID.equals(cap.getGodName())) {
                            return;
                        }
                        String newName = this.name == null ? "" : this.name.trim();
                        if (newName.isEmpty() || newName.codePointCount(0, newName.length())
                                > EggGodPath.NAME_MAX_LENGTH) {
                            player.sendSystemMessage(Component.literal(
                                    "§c神位名不能为空，且不能超过 10 个字符。"));
                            return;
                        }
                        cap.setCustomGodName(newName);
                        SynsAPI.synsPlayerAttribute(player);
                        player.sendSystemMessage(Component.literal(
                                "§a你的神位已更名为：§f" + newName));
                        return;
                    }
                    String trimmed = this.name.trim();
                    if (trimmed.isEmpty() || trimmed.codePointCount(0, trimmed.length())
                            > EggGodPath.NAME_MAX_LENGTH) {
                        player.sendSystemMessage(Component.literal("§c神位名不能为空，且不能超过 10 个字符。"));
                        return;
                    }
                    cap.setCustomGodName(trimmed);
                    EggGodPath.ascendNow(player, cap, false);
                    SynsAPI.synsPlayerAttribute(player);
                    // 界面由客户端在提交后自行关闭（客户端是乐观关闭的，
                    // 服务端校验失败会发消息提示，不需要再往回发一个"关界面"包）
                }
                default -> {
                }
            }
        });
        context.setPacketHandled(true);
    }
}

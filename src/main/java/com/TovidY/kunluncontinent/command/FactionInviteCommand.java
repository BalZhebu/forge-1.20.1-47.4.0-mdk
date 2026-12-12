package com.TovidY.kunluncontinent.command;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.faction.FactionAPI;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * 结盟邀请的「点击响应」指令：{@code /klfaction join <uuid>} / {@code /klfaction deny <uuid>}。
 *
 * <h3>为什么要一条独立指令</h3>
 * <p>聊天栏的 {@code [加入] / [拒绝]} 只能用 {@code ClickEvent.Action.RUN_COMMAND} 实现，
 * 而 {@code /kunluncontinent} 根节点挂在 {@code ADMIN_PERMISSION(2)} 下 ——
 * 普通玩家点一下只会得到「权限不足」。所以这里另起一个<b>不带权限门槛</b>的根节点，
 * 只暴露「同意 / 拒绝」两个动作，且服务端还会校验请求是否真的存在、是否过期。</p>
 *
 * <p>UUID 由服务端自己发出去，玩家改包也只能改成<b>自己收到过请求的</b>那几个，
 * 因为 {@link FactionAPI#respond} 只认内存里的待处理请求表。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID)
public final class FactionInviteCommand {

    private FactionInviteCommand() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("klfaction")
                .then(Commands.literal("join")
                        .then(Commands.argument("uuid", StringArgumentType.word())
                                .executes(ctx -> respond(ctx, true))))
                .then(Commands.literal("deny")
                        .then(Commands.argument("uuid", StringArgumentType.word())
                                .executes(ctx -> respond(ctx, false)))));
    }

    private static int respond(CommandContext<CommandSourceStack> ctx, boolean accept) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("§c该指令只能由玩家执行。"));
            return 0;
        }
        UUID requester;
        try {
            requester = UUID.fromString(StringArgumentType.getString(ctx, "uuid"));
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("§c无效的请求标识。"));
            return 0;
        }
        if (!FactionAPI.respond(player, requester, accept)) {
            source.sendFailure(Component.literal("§e[阵营] 请求已过期或不存在。"));
            return 0;
        }
        return 1;
    }
}

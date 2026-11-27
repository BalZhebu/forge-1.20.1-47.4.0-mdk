package com.TovidY.kunluncontinent.title;

import com.TovidY.kunluncontinent.KlMain;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 把修为称号做成聊天里玩家名的<b>前缀</b>：{@code <§9魂尊§r Dev> 内容}。
 *
 * <h3>为什么是「取消 + 自己广播」</h3>
 * <p>试过两条更"正规"的路，都不行：</p>
 * <ul>
 *   <li>{@code ServerChatEvent#setMessage} 只改<b>内容段</b>。原版广播时是
 *       {@code Component.literal("<" + displayName + "> ").append(内容)}，
 *       尖括号和名字是原版自己加的 —— 结果就是 {@code <Dev> <极限斗罗> Dev: 123}，
 *       名字在前、还重复了一次。</li>
 *   <li>{@code PlayerEvent.NameFormat} 看起来正合适（换 displayName），
 *       但 1.20.1 的 Forge 把它改成了<b>只读</b>（只有 {@code getUsername()}，没有 setter），
 *       编译直接报「找不到方法 setName」。</li>
 * </ul>
 *
 * <p>所以这里直接取消原版广播，自己拼一条 {@code <称号> <名字> 内容} 用
 * {@code PlayerList#broadcastSystemMessage} 发出去 —— 格式完全可控，也没有重复。</p>
 *
 * <h3>代价</h3>
 * <p>原版 1.19+ 的「签名聊天」丢了（社交界面里无法举报/验证这条消息）。
 * 单机 / 私服用没有任何影响；如果哪天上了正版联机需要保留签名，就得回到
 * 「setMessage 只改内容」那种方案，接受名字排在称号前面。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TitleChatHandler {

    /** 配置位：「称号显示」（默认关）。 */
    public static final int TITLE_CONFIG_INDEX = 20;

    private TitleChatHandler() {
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        Component raw = event.getMessage();
        if (raw == null) {
            return;
        }

        // 配置位「称号显示」(20)：默认关 → 不动原版聊天
        boolean titleOn = player.getCapability(
                        com.TovidY.kunluncontinent.capability.playerattributes
                                .PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.isConfigOpen(TITLE_CONFIG_INDEX))
                .orElse(false);
        if (!titleOn) {
            return;
        }

        int level = RealmTitles.levelOf(player);
        String title = RealmTitles.of(level);
        String color = RealmTitles.colorOf(level);

        // 原版那条作废，改成自己拼的：<称号 名字> 内容
        event.setCanceled(true);

        // <极限斗罗> <Dev> 内容 —— 称号和名字各占一个尖括号
        Component line = Component.literal("[" + color + title + "§r] <")
                .append(player.getName())
                .append(Component.literal(">§r "))
                .append(raw);

        player.server.getPlayerList().broadcastSystemMessage(line, false);
    }
}

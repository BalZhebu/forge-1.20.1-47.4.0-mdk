package com.TovidY.kunluncontinent.godclass.egg;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.network.client.S2COpenEggGodScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 彩蛋神位界面的触发时机。
 *
 * <ul>
 *   <li><b>登录</b>：未选路 → 立刻弹（用户要求「每次登录都弹，选了就永不弹」）；</li>
 *   <li><b>到达 99 级且未选路</b> → 弹；</li>
 *   <li><b>已选自创且达成封神条件</b> → 弹取名界面。</li>
 * </ul>
 *
 * <p>用 tick 每 2 秒扫一次而不是挂钩升级/击杀事件：条件来源太多（等级会因转生/调试变化、
 * 信仰和经验两条路都可能达标），统一在一处判定不容易漏。客户端那边有防重复打开，
 * 所以多发几次包不会导致界面被反复顶掉。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EggGodTrigger {

    private EggGodTrigger() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            prompt(sp);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer sp) || sp.tickCount % 40 != 0) {
            return;
        }
        prompt(sp);
    }

    private static void prompt(ServerPlayer player) {
        PlayerAttributeCapability cap = EggGodPath.cap(player);
        if (cap == null || cap.isGod()) {
            return;
        }

        int choice = cap.getEggGodChoice();
        if (choice == EggGodPath.CHOICE_NONE) {
            // 未选路：要么已经 99 级且身上没有神考
            if (cap.getDengji() >= 99 && cap.getGodName().isEmpty()) {
                S2COpenEggGodScreen.sendTo(player);
            }
            return;
        }

        if (choice == EggGodPath.CHOICE_SELF) {
            // 迁移：早期版本按 maxjingyan × 10000 锁过目标值，现在改成 × 1000。
            // 老存档里的值会明显偏大（约 10 倍），这里一次性修正，避免玩家永远够不到。
            float expect = cap.getMaxjingyan() * 1000f;
            if (!cap.isGod() && cap.getEggGodTargetExp() > expect * 1.5f) {
                cap.setEggGodTargetExp(expect);
                com.TovidY.kunluncontinent.network.SynsAPI.synsPlayerAttribute(player);
            }

            // 已选自创：条件达成 → 弹取名
            boolean faithDone = cap.getFaithPower() >= EggGodPath.FAITH_TARGET;
            boolean expDone = cap.getEggGodTargetExp() > 0f
                    && cap.getJingyan() >= cap.getEggGodTargetExp();
            if (faithDone || expDone) {
                S2COpenEggGodScreen.sendTo(player);
            }
        }
    }
}

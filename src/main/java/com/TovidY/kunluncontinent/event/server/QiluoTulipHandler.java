package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.QibaoliuliWuhun;
import com.TovidY.kunluncontinent.item.ModItems;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 绮罗郁金香（{@code qiluo_tulip}）—— 右键解除七宝琉璃塔 79 级限制。
 *
 * <ul>
 *   <li>要求拥有七宝琉璃塔武魂、且还没解除过（{@code QibaoliuliWuhun.isLevelLockUnlocked}）；</li>
 *   <li>右键：调用 {@link QibaoliuliWuhun#unlockLevelLock(ServerPlayer)} 解锁（升级 / 神考 /
 *       7 环上限三处拦截一并放开），并<b>最大精神力 +5000</b>（上限与当前一起加）；</li>
 *   <li>消耗 1 个（创造模式不消耗），每名玩家只能生效一次；</li>
 *   <li>无获取途径（按用户要求不做），只负责使用逻辑。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QiluoTulipHandler {

    /** 解锁时额外提升的最大精神力。 */
    public static final float MAX_JINGSHENLI_BONUS = 5000.0f;

    private QiluoTulipHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.QILUO_TULIP.get())) {
            return;
        }
        // 客户端：只取消交互，保证挥手动画与不误触后续原版逻辑
        if (event.getLevel().isClientSide) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        PlayerAttributeCapability cap = sp.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .orElse(null);
        if (cap == null) {
            return;
        }
        if (!QibaoliuliWuhun.hasWuhun(cap)) {
            sp.sendSystemMessage(Component.literal("§c需要拥有七宝琉璃塔武魂才能使用绮罗郁金香！")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        if (QibaoliuliWuhun.isLevelLockUnlocked(sp)) {
            sp.sendSystemMessage(Component.literal("§e七宝琉璃塔的 79 级限制已经解除过了。")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }

        // ① 解锁 79 级限制（升级 / 神考 / 7 环上限三处拦截自动放开）
        QibaoliuliWuhun.unlockLevelLock(sp);
        // ② 最大精神力 +5000（上限与当前一起加，和吸环返还同口径）
        cap.setMaxjingshenli(cap.getMaxjingshenli() + MAX_JINGSHENLI_BONUS);
        cap.setJingshenli(cap.getJingshenli() + MAX_JINGSHENLI_BONUS);
        sp.sendSystemMessage(Component.literal("§d§l【绮罗郁金香】§f七宝琉璃塔的等级限制已解除，最大精神力 +"
                + (int) MAX_JINGSHENLI_BONUS + "！").withStyle(ChatFormatting.LIGHT_PURPLE));
        SynsAPI.synsPlayerAttribute(sp);

        // ③ 消耗 1 个（创造模式不消耗）
        if (!sp.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }
}

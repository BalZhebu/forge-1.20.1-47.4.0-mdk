package com.TovidY.kunluncontinent.item.klitem;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSupport;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 七宝白名单木棍 —— 七宝专属面板（技能轮盘 →「技能编辑」）里领取。
 *
 * <ul>
 *   <li>右键<b>玩家</b>：加入常增幅名单（受人数上限约束）；</li>
 *   <li>潜行 + 右键：从名单移除。</li>
 * </ul>
 *
 * <p>真正的入口在 {@code QibaoWandHandler} 的 {@code PlayerInteractEvent.EntityInteract}
 * （原版 {@code entity.interact} 之前，能 cancel 掉村民开交易这类默认交互），
 * 本类只提供 {@link #use} 这一份逻辑。</p>
 */
public class QibaoWandItem extends Item {

    public QibaoWandItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** 真正的右键逻辑（<b>只在服务端调用</b>）。 */
    public static boolean use(ServerPlayer player, LivingEntity target) {
        if (target == null || target == player) {
            return false;
        }
        PlayerAttributeCapability cap = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .orElse(null);
        if (cap == null || !Wuhunname.qibaoliulita.equals(cap.getWuhunName())) {
            player.displayClientMessage(Component.literal("§c请先开启七宝琉璃塔武魂"), true);
            return true;
        }

        // 潜行 = 移出
        if (player.isShiftKeyDown()) {
            boolean removed = cap.removeQibaoWhitelist(target.getUUID());
            player.displayClientMessage(Component.literal(removed
                    ? "§e[七宝] 已将 " + target.getName().getString() + " 移出常增幅名单。"
                    : "§7[七宝] 目标不在名单内。"), true);
            if (removed) {
                SynsAPI.synsPlayerAttribute(player);
            }
            return true;
        }

        if (QibaoSupport.isHostile(target)) {
            player.displayClientMessage(Component.literal("§c敌对生物不能加入常增幅名单"), true);
            return true;
        }
        if (cap.getQibaoWhitelist().contains(target.getUUID())) {
            player.displayClientMessage(Component.literal("§e" + target.getName().getString() + " 已在名单里了。"), true);
            return true;
        }
        int capacity = QibaoSupport.capacity(cap.getDengji());
        if (cap.getQibaoWhitelist().size() >= capacity) {
            player.displayClientMessage(Component.literal(
                    "§c常增幅名单已满（" + capacity + " 人，随等级提升）"), true);
            return true;
        }
        cap.addQibaoWhitelist(target.getUUID());
        SynsAPI.synsPlayerAttribute(player);
        player.displayClientMessage(Component.literal("§a" + target.getName().getString()
                + " 已加入常增幅名单 §7（" + cap.getQibaoWhitelist().size() + " / " + capacity + "）"), true);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7右键玩家 / 非敌对生物：加入七宝常增幅名单").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§7潜行 + 右键：移出名单").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§8名单里的目标开着七宝增益、在范围内且名额未满时自动吃增幅").withStyle(ChatFormatting.DARK_GRAY));
    }
}

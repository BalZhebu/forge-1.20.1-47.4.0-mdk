package com.TovidY.kunluncontinent.item.klitem;

import com.TovidY.kunluncontinent.capability.faction.FactionAPI;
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
 * 盟约木棍 —— 阵营面板「领取盟约木棍」发给玩家的工具。
 *
 * <ul>
 *   <li>右键<b>生物</b>：直接拉进同盟（生物不需要同意）；</li>
 *   <li>右键<b>玩家</b>：发一条带 {@code [加入] / [拒绝]} 的结盟请求，对方点了才算；</li>
 *   <li><b>潜行</b>右键任意目标：把自己名单里那一条移除。</li>
 * </ul>
 *
 * <h3>⚠️ 真正的入口不是 {@code interactLivingEntity}</h3>
 * <p>原版 {@code Player#interactOn} 的顺序是<b>先 {@code entity.interact(...)}，再物品的
 * {@code interactLivingEntity}</b> —— 右击村民会先开交易界面、右击马会先上马，
 * 我们的逻辑永远轮不到（尤其别的 mod 的实体几乎都重写了 {@code mobInteract}）。</p>
 * <p>所以实际入口是 {@code FactionWandHandler} 里的 {@code PlayerInteractEvent.EntityInteract}
 * （事件在 {@code entity.interact} 之前触发，可以 cancel 掉原版交互），
 * 本类只提供 {@link #use} 这一份逻辑给事件调用。</p>
 *
 * <h3>为什么是普通物品</h3>
 * <p>不消耗、不绑定玩家、可丢弃：掉线了面板点一下就能再领一根，
 * 没有「唯一钥匙」那种丢失风险。真正的数据在玩家 capability 里，不在物品上。</p>
 */
public class AllyWandItem extends Item {

    public AllyWandItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /**
     * 真正的右键逻辑（<b>只在服务端调用</b>）。
     *
     * @return 是否处理了这个目标（处理了就该 cancel 掉原版交互）
     */
    public static boolean use(ServerPlayer player, LivingEntity target) {
        if (target == null || target == player) {
            return false;
        }

        // 潜行 = 移出
        if (player.isShiftKeyDown()) {
            boolean removed = FactionAPI.remove(player, target.getUUID());
            player.displayClientMessage(Component.literal(removed
                    ? "§e[阵营] 已将 " + target.getName().getString() + " 移出同盟。"
                    : "§7[阵营] 目标不在此白名单内。"), true);
            if (removed) {
                FactionAPI.sync(player);
                FactionAPI.syncNearby(player);
            }
            return true;
        }

        // 玩家：走「对方同意」
        if (target instanceof ServerPlayer other) {
            switch (FactionAPI.requestPlayer(player, other)) {
                case OK -> {
                }
                case ALREADY -> player.displayClientMessage(
                        Component.literal("§e[阵营] 你们已经是同盟了。"), true);
                case FULL -> player.displayClientMessage(
                        Component.literal("§c[阵营] 你的同盟玩家名额已满（30）。"), true);
                default -> player.displayClientMessage(
                        Component.literal("§c[阵营] 无法与目标结盟。"), true);
            }
            return true;
        }

        // 生物：直接拉入
        FactionAPI.Result result = FactionAPI.addMob(player, target);
        String name = target.getName().getString();
        switch (result) {
            case OK -> player.displayClientMessage(
                    Component.literal("§a" + name + " 已加入同盟。"), true);
            case ALREADY -> player.displayClientMessage(
                    Component.literal("§e" + name + " 已经在同盟里了。"), true);
            case FULL -> player.displayClientMessage(
                    Component.literal("§c同盟生物名额已满（30）。"), true);
            case REFUSED -> player.displayClientMessage(
                    Component.literal("§c该生物不愿与你同盟。"), true);
            case TOO_STRONG -> player.displayClientMessage(
                    Component.literal("§c该生物年限过高（≥8000 年），不愿与你同盟。"), true);
            default -> player.displayClientMessage(
                    Component.literal("§c无法加入该目标。请联系作者"), true);
        }
        if (result == FactionAPI.Result.OK) {
            FactionAPI.sync(player);
            FactionAPI.syncNearby(player);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7右键生物：拉入阵营").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§7右键玩家：发送结盟请求（对方需点「加入」才能同盟）").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("§7潜行 + 右键：移出阵营").withStyle(ChatFormatting.GRAY));
    }
}

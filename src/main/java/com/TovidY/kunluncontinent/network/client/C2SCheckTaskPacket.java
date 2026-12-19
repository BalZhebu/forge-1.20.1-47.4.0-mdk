package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.godclass.GodExamFeedback;
import com.TovidY.kunluncontinent.godclass.interfac.GodTaskType;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;

public class C2SCheckTaskPacket {
    public C2SCheckTaskPacket() {}
    public static void encode(C2SCheckTaskPacket msg, FriendlyByteBuf buffer) {}
    public static C2SCheckTaskPacket decode(FriendlyByteBuf buffer) {
        return new C2SCheckTaskPacket();
    }

    public static void handle(C2SCheckTaskPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player == null) return;

        ctx.get().enqueueWork(() -> {
            player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {

                if (!cap.hasActiveTask() || cap.isGod()) return;

                // 七宝琉璃塔越级违规状态：禁止完成神考（在播「通过」演出之前就拦住）
                if (com.TovidY.kunluncontinent.capability.playerattributes.QibaoliuliWuhun
                        .isOverLevelLock(player, cap)) {
                    player.sendSystemMessage(Component.literal(
                            "§c七宝琉璃塔的等级限制未解除，无法完成神考"));
                    player.playNotifySound(SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0F, 1.0F);
                    return;
                }

                int stage = cap.getCurrentStage();

                // 【孤竹神 · 第九考】这个按钮在这个神位下改作「开启试炼考核」：
                //   试炼要靠"高度 / 飞行 / 落地"逐 tick 判定，没法用一次性的检查按钮算出来。
                //   放在最前面，绕开下面"第九考要求 99 级"的通用校验。
                if (com.TovidY.kunluncontinent.godclass.LoneBambooGodPath.GOD_ID.equals(cap.getGodName())
                        && stage == 9) {
                    com.TovidY.kunluncontinent.godclass.LoneBambooTrial.start(player);
                    return;
                }

                // 事件考（TRIAL）：只能由代码在合适时机判定，按钮不该误报"未达成"
                if ("TRIAL".equals(cap.getAssignedTypes()[stage])) {
                    player.sendSystemMessage(Component.literal(
                            "§e本考由事件自动判定，无需手动检查。").withStyle(net.minecraft.ChatFormatting.YELLOW));
                    return;
                }

                if (stage == 9) {
                    if (cap.getDengji() < 99) {
                        player.sendSystemMessage(Component.literal("§c§l【神祇要求】 §f请将自身等级提升到99级"), true);
                        player.playNotifySound(SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0F, 1.0F);
                        return;
                    }
                }

                String typeStr = cap.getAssignedTypes()[stage];
                String target = cap.getAssignedTargets()[stage];
                int required = cap.getAssignedCounts()[stage];
                if (typeStr == null || target == null) return;
                GodTaskType type = GodTaskType.valueOf(typeStr);
                boolean success = false;
                if (type == GodTaskType.ATTRIBUTE) {
                    // 用"面板上显示的数值"判定 —— 含魂环/魂骨/装备/药水等全部外部加成。
                    // 之前用的是 cap.getGodAttributeValue()，那只是玩家自身的裸值，所以面板达标也过不了。
                    float currentVal = ModAttributeAPI.getPanelAttributeValue(player, target);
                    if (currentVal >= required) {
                        success = true;
                    } else {
                        player.sendSystemMessage(Component.literal("§c当前" + attributeLabel(target)
                                + "为: §e" + formatAttrValue(currentVal)
                                + " §c，未达考核要求: §e" + formatAttrValue(required)));
                    }
                } else if (type == GodTaskType.HUNHUAN_NIANXIAN) {
                    if (cap.getWuhunList() != null && !cap.getWuhunList().isEmpty()) {
                        Map<String, List<MobAttributeCapability>> wuhunRingsMap = cap.getMonsterCapabilityLists();
                        long maxNianxianFound = 0;
                        for (List<MobAttributeCapability> rings : wuhunRingsMap.values()) {
                            if (rings == null) continue;
                            for (MobAttributeCapability ringCap : rings) {
                                if (ringCap.getNianxian() > maxNianxianFound) {
                                    maxNianxianFound = (long) ringCap.getNianxian();
                                }
                            }
                        }
                        if (maxNianxianFound >= required) {
                            success = true;
                        } else {
                            player.sendSystemMessage(Component.literal("§c当前最高魂环年限为: §e" + maxNianxianFound + " §c，未达考核要求: §e" + required));
                        }
                    } else {
                        player.sendSystemMessage(Component.translatable("请开启武魂"));
                    }
                }else if (type == GodTaskType.ITEM_CONSUME || type == GodTaskType.ITEM_CHECK) {
                    int count = countItem(player, target);
                    if (count >= required) {
                        success = true;
                        if (type == GodTaskType.ITEM_CONSUME) removeItem(player, target, required);
                    }
                }
                if (success) {
                    int completedStage = cap.getCurrentStage();

                    // ⭐ 演出统一走 GodExamFeedback —— 与击杀达成的路径共用同一份代码，
                    //    免得两边提示内容/音效/公告日久生情。
                    GodExamFeedback.announcePass(player, completedStage);

                    cap.checkTaskCompletion(player);

                    NetworkHandler.sendToClient(new PacketSyncGodData(cap), player);
                } else {
                    player.playNotifySound(SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1.0F, 0.5F);
                    player.sendSystemMessage(Component.literal("§c§n考核条件未达成§r §7- 请继续努力"), false);
                }
            });
        });
        ctx.get().setPacketHandled(true);
    }

    /** 属性键 → 中文名（只用于"未通过"的提示，免得玩家看不懂检查的是什么）。 */
    private static String attributeLabel(String key) {
        return switch (key) {
            case "maxshengming" -> "最大生命值";
            case "gongji" -> "攻击力";
            case "fangyu" -> "防御力";
            case "baojilv" -> "暴击率";
            case "baojishanghai" -> "暴击伤害";
            case "shengminghuifu" -> "生命恢复";
            case "xixue" -> "吸血";
            case "shanbi" -> "闪避";
            case "mingzhong" -> "命中";
            case "wuchuan" -> "物穿";
            case "kangbao" -> "抗暴";
            default -> key;
        };
    }

    /** 提示用数值格式化：大数字去掉小数点。 */
    private static String formatAttrValue(float value) {
        if (Math.abs(value) >= 1000f) {
            return String.valueOf((long) value);
        }
        return String.format("%.1f", value);
    }

    private static int countItem(Player player, String itemId) {
        ResourceLocation targetRl = ResourceLocation.tryParse(itemId);
        if (targetRl == null) return 0;
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && ForgeRegistries.ITEMS.getKey(stack.getItem()).equals(targetRl)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void removeItem(Player player, String itemId, int amount) {
        ResourceLocation targetRl = ResourceLocation.tryParse(itemId);
        if (targetRl == null) return;
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && ForgeRegistries.ITEMS.getKey(stack.getItem()).equals(targetRl)) {
                int toRemove = Math.min(stack.getCount(), remaining);
                stack.shrink(toRemove);
                remaining -= toRemove;
                if (remaining <= 0) break;
            }
        }
    }
}
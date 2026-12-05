package com.TovidY.kunluncontinent.command.tovid;

import com.TovidY.kunluncontinent.capability.hunhuanattributes.WuhunAttributeProfile;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.command.KLCommands;
import com.TovidY.kunluncontinent.network.SynsAPI;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;

/**
 * 武魂属性档案的调试命令。
 *
 * <pre>
 *   /kunluncontinent wuhunattr recalc            ← 把「自己所有武魂」的环按当前配比重算
 *   /kunluncontinent wuhunattr recalc 七杀剑      ← 只重算某个武魂
 *   /kunluncontinent wuhunattr list               ← 打印 7 个武魂的配比 + 环战力（平衡对账）
 * </pre>
 *
 * <h3>为什么需要 recalc</h3>
 * <p>配比只在<b>吸收那一刻</b>生效（老存档的环不会自动变）。这条命令用于：
 * 老存档玩家想吃到新配比、或我调完系数表后现场验证。
 * {@code WuhunAttributeProfile#apply} 是幂等的（基于环自己的 NBT 快照重算），
 * 反复执行不会越乘越夸张。</p>
 */
public final class WuhunAttrCommand {

    private WuhunAttrCommand() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("wuhunattr")
                .then(Commands.literal("recalc")
                        .executes(ctx -> recalcAll(ctx.getSource()))
                        .then(Commands.argument("wuhun", StringArgumentType.greedyString())
                                .suggests(wuhunSuggestions())
                                .executes(ctx -> recalcOne(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "wuhun")))))
                .then(Commands.literal("list")
                        .executes(WuhunAttrCommand::list));
    }

    /** 重算自己所有武魂的环。 */
    private static int recalcAll(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令只能由玩家执行"));
            return 0;
        }
        PlayerAttributeCapability cap = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .orElse(null);
        if (cap == null) {
            source.sendFailure(Component.literal("读不到玩家属性"));
            return 0;
        }

        int rings = 0;
        for (Map.Entry<String, List<MobAttributeCapability>> entry
                : cap.getMonsterCapabilityLists().entrySet()) {
            String wuhun = entry.getKey();
            for (MobAttributeCapability ring : entry.getValue()) {
                WuhunAttributeProfile.apply(ring, wuhun);
                rings++;
            }
        }
        SynsAPI.synsPlayerAttribute(player);
        final int total = rings;
        source.sendSuccess(() -> Component.literal("§a已按武魂配比重算 §e" + total + " §a枚魂环")
                .withStyle(ChatFormatting.GREEN), false);
        return total;
    }

    /** 只重算某个武魂的环。 */
    private static int recalcOne(CommandSourceStack source, String wuhun) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令只能由玩家执行"));
            return 0;
        }
        PlayerAttributeCapability cap = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .orElse(null);
        if (cap == null) {
            source.sendFailure(Component.literal("读不到玩家属性"));
            return 0;
        }
        List<MobAttributeCapability> rings = cap.getMonsterCapabilityLists().get(wuhun);
        if (rings == null || rings.isEmpty()) {
            source.sendFailure(Component.literal("§c你身上没有《" + wuhun + "》的魂环"));
            return 0;
        }
        for (MobAttributeCapability ring : rings) {
            WuhunAttributeProfile.apply(ring, wuhun);
        }
        SynsAPI.synsPlayerAttribute(player);
        source.sendSuccess(() -> Component.literal("§a《" + wuhun + "》§a的 §e" + rings.size() + " §a枚魂环已按配比重算")
                .withStyle(ChatFormatting.GREEN), false);
        return rings.size();
    }

    /** 打印配比表 + 用一枚「万年环」估算的战力（平衡对账用，不改任何数据）。 */
    private static int list(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        source.sendSuccess(() -> Component.literal("§6===== 武魂属性配比 ====="), false);
        source.sendSuccess(() -> Component.literal(
                "§7色块含义：攻/防/血 | 暴击/暴伤/抗暴 | 吸血/命中/闪避/穿透 | 回春"), false);
        for (Map.Entry<String, WuhunAttributeProfile.Profile> entry : WuhunAttributeProfile.all().entrySet()) {
            WuhunAttributeProfile.Profile p = entry.getValue();
            String line = String.format(
                    "§e%-6s §f攻%.2f 防%.2f 血%.2f §7| §f暴%.2f 暴伤%.2f 抗暴%.2f §7| §f吸%.2f 命%.2f 闪%.2f 穿%.2f §7| §f回%.2f",
                    entry.getKey(), p.gongji(), p.fangyu(), p.maxshengming(),
                    p.baojilv(), p.baojishanghai(), p.kangbao(),
                    p.xixue(), p.mingzhong(), p.shanbi(), p.wuchuan(),
                    p.shengminghuifu());
            source.sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> wuhunSuggestions() {
        return (context, builder) -> {
            for (String name : WuhunAttributeProfile.all().keySet()) {
                builder.suggest(name);
            }
            return builder.buildFuture();
        };
    }
}

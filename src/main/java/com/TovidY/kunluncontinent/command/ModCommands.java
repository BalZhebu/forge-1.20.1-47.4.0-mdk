package com.TovidY.kunluncontinent.command;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.command.tovid.AttributeCommand;
import com.TovidY.kunluncontinent.command.tovid.BankCommand;
import com.TovidY.kunluncontinent.command.tovid.CoinDropCommand;
import com.TovidY.kunluncontinent.command.tovid.DropTableCommand;
import com.TovidY.kunluncontinent.command.tovid.HunguCommand;
import com.TovidY.kunluncontinent.command.tovid.MonsterCommand;
import com.TovidY.kunluncontinent.command.tovid.NpcDebugCommand;
import com.TovidY.kunluncontinent.command.tovid.NpcSpawnCommand;
import com.TovidY.kunluncontinent.command.tovid.NeidanCommand;
import com.TovidY.kunluncontinent.command.tovid.TianfuCommand;
import com.TovidY.kunluncontinent.command.tovid.TowerCommand;
import com.TovidY.kunluncontinent.command.tovid.UpgradeTestCommand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 指令注册入口。
 *
 * <p><b>改造说明</b>：原先 12 个指令类各自调用
 * {@code dispatcher.register(Commands.literal("kunluncontinent")...)}，
 * 同一个根节点被重复注册 12 次（Brigadier 会静默合并子节点，所以能跑，
 * 但权限等级、命名、出错信息各写一遍，极易不一致，且看不出真实指令全貌）。</p>
 *
 * <p>现在改为：各指令类只提供 {@code node()}（自己的子命令树），
 * 由 {@link KLCommands#register} 统一挂到唯一的 {@code kunluncontinent} 根节点下，
 * 权限等级也只在 {@link KLCommands#ADMIN_PERMISSION} 定义一次。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID)
public class ModCommands {

    /**
     * 按当前的 {@code baselineOf} 表重算玩家所有魂环的属性。
     *
     * <p>魂环的 11 项属性是<b>存下来的</b>（`setBaojilv` 等已经写进 NBT），
     * 改档位表只影响「以后新生成的环」—— 已有环必须显式重算才会吃到新数值。
     * 重算只按年限重新生成，随机浮动会重新掷一次。</p>
     */
    private static int rescaleRings(net.minecraft.commands.CommandSourceStack source,
                                    net.minecraft.server.level.ServerPlayer player) {
        var cap = player.getCapability(com.TovidY.kunluncontinent.capability.playerattributes
                .PlayerAttributeCapabilityProvider.CAPABILITY).orElse(null);
        if (cap == null) {
            return 0;
        }
        int count = 0;
        var map = cap.getMonsterCapabilityLists();
        if (map != null) {
            for (var rings : map.values()) {
                if (rings == null) {
                    continue;
                }
                for (var ring : rings) {
                    long nx = ring.getNianxian();
                    if (nx > 0) {
                        ring.initNianxian(nx);   // 同年限重算
                        count++;
                    }
                }
            }
        }
        com.TovidY.kunluncontinent.network.SynsAPI.synsPlayerAttribute(player);
        final int total = count;
        source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                "§a已按新数值表重算 §e" + player.getName().getString() + " §a的 §e" + total + " §a枚魂环"), true);
        return 1;
    }

    /** {@code /kunluncontinent mobskill} 的实现：给视线内最近的生物挂词条。 */
    private static int giveMobSkills(net.minecraft.commands.CommandSourceStack source,
                                     int randomCount, String skillsRaw) {
        var player = source.getPlayer();
        if (player == null) {
            source.sendFailure(net.minecraft.network.chat.Component.literal("§c该指令只能由玩家执行。"));
            return 0;
        }
        var level = player.level();
        net.minecraft.world.phys.Vec3 eye = player.getEyePosition();
        net.minecraft.world.phys.Vec3 end = eye.add(player.getLookAngle().scale(32.0D));
        // 沿视线找最近的一个生物（AABB.clip 只有 (起点,终点) 版本，单点版不存在）
        net.minecraft.world.entity.Mob target = null;
        double bestSq = Double.MAX_VALUE;
        for (net.minecraft.world.entity.Mob m : level.getEntitiesOfClass(
                net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(32.0D))) {
            var hitOpt = m.getBoundingBox().inflate(0.4D).clip(eye, end);
            if (hitOpt.isPresent()) {
                double d = eye.distanceToSqr(hitOpt.get());
                if (d < bestSq) {
                    bestSq = d;
                    target = m;
                }
            }
        }
        if (target == null) {
            source.sendFailure(net.minecraft.network.chat.Component.literal("§c视线内没有生物。"));
            return 0;
        }

        java.util.List<String> specified = new java.util.ArrayList<>();
        if (skillsRaw != null && !skillsRaw.isBlank()) {
            for (String part : skillsRaw.split("[,\\s]+")) {
                if (!part.isBlank()) {
                    specified.add(part);
                }
            }
        }

        com.TovidY.kunluncontinent.tower.skill.WorldMobSkills
                .applyCustom(target, specified, randomCount, 1);
        final var found = target;   // lambda 里要用，先转成 effectively final
        source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                "§a已给 " + found.getDisplayName().getString() + " 挂上词条：指定 "
                        + specified.size() + " 个 + 随机 " + randomCount + " 个"), true);
        return 1;
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        var d = event.getDispatcher();

        // ---- 属性与养成 ----
        KLCommands.register(d, AttributeCommand.node());
        KLCommands.register(d, TianfuCommand.node());
        // /kunluncontinent wuhunattr recalc [武魂] | list
        KLCommands.register(d, com.TovidY.kunluncontinent.command.tovid.WuhunAttrCommand.node());
        // /kunluncontinent gongfa learn <id> | xp <id> <amount>
        KLCommands.register(d, com.TovidY.kunluncontinent.command.tovid.GongfaCommand.node());

        // ---- 内丹与掉落 ----
        KLCommands.register(d, NeidanCommand.node());
        KLCommands.register(d, MonsterCommand.node());
        KLCommands.register(d, HunguCommand.node());
        KLCommands.register(d, CoinDropCommand.node());
        KLCommands.register(d, DropTableCommand.node());

        // ---- 银行 ----
        // /kunluncontinent bank give <玩家> <gold|silver|copper> <数量>
        KLCommands.register(d, BankCommand.node());

        // ---- NPC ----
        KLCommands.register(d, NpcSpawnCommand.node());
        KLCommands.register(d, NpcDebugCommand.node());

        // ---- 彩蛋神位测试 ----
        // /kunluncontinent faith <玩家> <数量>   例：faith @s 100000
        KLCommands.register(d, net.minecraft.commands.Commands.literal("faith")
                .then(net.minecraft.commands.Commands.argument("player",
                                net.minecraft.commands.arguments.EntityArgument.player())
                        .then(net.minecraft.commands.Commands.argument("amount",
                                        com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg())
                                .executes(ctx -> {
                                    var target = net.minecraft.commands.arguments.EntityArgument
                                            .getPlayer(ctx, "player");
                                    double amount = com.mojang.brigadier.arguments.DoubleArgumentType
                                            .getDouble(ctx, "amount");
                                    var cap = com.TovidY.kunluncontinent.godclass.egg
                                            .EggGodPath.cap(target);
                                    if (cap == null) {
                                        return 0;
                                    }
                                    cap.addFaithPower((float) amount);
                                    com.TovidY.kunluncontinent.network.SynsAPI
                                            .synsPlayerAttribute(target);
                                    ctx.getSource().sendSuccess(() -> net.minecraft.network.chat
                                            .Component.literal("§a" + target.getName().getString()
                                                    + " 信仰之力 → §e" + cap.getFaithPower()), true);
                                    return 1;
                                }))));

        // ---- 魂环数值重算（改过 baselineOf 之后，让已有魂环按新表刷新）----
        // /kunluncontinent rescalerings [玩家]   不填则作用于自己
        KLCommands.register(d, net.minecraft.commands.Commands.literal("rescalerings")
                .executes(ctx -> rescaleRings(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(net.minecraft.commands.Commands.argument("player",
                                net.minecraft.commands.arguments.EntityArgument.player())
                        .executes(ctx -> rescaleRings(ctx.getSource(),
                                net.minecraft.commands.arguments.EntityArgument.getPlayer(ctx, "player")))));

        // ---- 彩蛋神位测试 2 ----
        // /kunluncontinent test99 <玩家>   一键 99 级 + 按 NPC 配置随机生成魂环
        KLCommands.register(d, net.minecraft.commands.Commands.literal("test99")
                .then(net.minecraft.commands.Commands.argument("player",
                                net.minecraft.commands.arguments.EntityArgument.player())
                        .executes(ctx -> {
                            var target = net.minecraft.commands.arguments.EntityArgument
                                    .getPlayer(ctx, "player");
                            var cap = com.TovidY.kunluncontinent.godclass.egg.EggGodPath.cap(target);
                            if (cap == null) {
                                return 0;
                            }
                            cap.setDengji(99);
                            // 和 NPC 同一套生成逻辑：按等级随机魂环（年限也随机）
                            com.TovidY.kunluncontinent.entity.playernpc.NpcSoulGenerator
                                    .initNpcSoulData(cap, 99);
                            com.TovidY.kunluncontinent.network.SynsAPI.synsPlayerAttribute(target);
                            ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component
                                    .literal("§a已把 " + target.getName().getString()
                                            + " 设为 99 级并按 NPC 配置生成了魂环"), true);
                            return 1;
                        })));

        // /kunluncontinent renamegod <玩家>   让自创神位的玩家重新取一次名（正常神位无效）
        KLCommands.register(d, net.minecraft.commands.Commands.literal("renamegod")
                .then(net.minecraft.commands.Commands.argument("player",
                                net.minecraft.commands.arguments.EntityArgument.player())
                        .executes(ctx -> {
                            var target = net.minecraft.commands.arguments.EntityArgument
                                    .getPlayer(ctx, "player");
                            var cap = com.TovidY.kunluncontinent.godclass.egg.EggGodPath.cap(target);
                            if (cap == null) {
                                return 0;
                            }
                            if (!com.TovidY.kunluncontinent.godclass.egg.EggGodPath.CUSTOM_GOD_ID
                                    .equals(cap.getGodName())) {
                                ctx.getSource().sendFailure(net.minecraft.network.chat.Component
                                        .literal("§c该玩家不是自创神位，无法改名。"));
                                return 0;
                            }
                            com.TovidY.kunluncontinent.network.client.S2COpenEggGodScreen
                                    .sendTo(target);
                            ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component
                                    .literal("§a已向 " + target.getName().getString()
                                            + " 发送改名界面"), true);
                            return 1;
                        })));

        // ---- 世界生物词条测试 ----
        // /kunluncontinent mobskill <随机数量> [指定词条...]   对视线内的生物生效
        KLCommands.register(d, net.minecraft.commands.Commands.literal("mobskill")
                .then(net.minecraft.commands.Commands.argument("randomCount",
                                com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 6))
                        .executes(ctx -> giveMobSkills(ctx.getSource(), com.mojang.brigadier.arguments
                                .IntegerArgumentType.getInteger(ctx, "randomCount"), ""))
                        .then(net.minecraft.commands.Commands.argument("skills",
                                        com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                .executes(ctx -> giveMobSkills(ctx.getSource(), com.mojang.brigadier.arguments
                                        .IntegerArgumentType.getInteger(ctx, "randomCount"),
                                        com.mojang.brigadier.arguments.StringArgumentType
                                                .getString(ctx, "skills"))))));

        // ---- 技能伤害诊断 ----
        // /kunluncontinent skilldebug <槽位 1~9>
        KLCommands.register(d, net.minecraft.commands.Commands.literal("skilldebug")
                .then(net.minecraft.commands.Commands.argument("slot",
                                com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 9))
                        .executes(ctx -> {
                            var player = ctx.getSource().getPlayerOrException();
                            int slot = com.mojang.brigadier.arguments.IntegerArgumentType
                                    .getInteger(ctx, "slot") - 1;
                            var cap = player.getCapability(
                                            com.TovidY.kunluncontinent.capability.playerattributes
                                                    .PlayerAttributeCapabilityProvider.CAPABILITY)
                                    .orElse(null);
                            if (cap == null) {
                                return 0;
                            }
                            var skills = cap.getWuhunSkillsMap().get(cap.getWuhunName());
                            if (skills == null || slot < 0 || slot >= skills.length || skills[slot] == null) {
                                ctx.getSource().sendFailure(net.minecraft.network.chat.Component
                                        .literal("§c该槽位没有魂技。"));
                                return 0;
                            }
                            long nianxian = 10L;
                            var rings = cap.getMonsterCapabilityLists().get(cap.getWuhunName());
                            if (rings != null && slot < rings.size()) {
                                nianxian = rings.get(slot).getNianxian();
                            }
                            skills[slot].debugDamage(player, nianxian);
                            return 1;
                        })));

        // ---- 魂塔与神考 ----
        KLCommands.register(d, TowerCommand.node());
        KLCommands.register(d, com.TovidY.kunluncontinent.command.tovid.ShenweiCommand.node());
        KLCommands.register(d, com.TovidY.kunluncontinent.command.shenkao.ShenweiCommand.node());

        // ⚠️ 这两个挂在「目标玩家」之外（不是 shenwei 的子命令），所以要单独注册
        KLCommands.register(d, com.TovidY.kunluncontinent.command.tovid.ShenweiCommand.completeNode());
        KLCommands.register(d, com.TovidY.kunluncontinent.command.tovid.ShenweiCommand.grantNode());

        // ⚠️ /testupgrade 历史上是独立根节点，不在 /kunluncontinent 下，保持原样
        UpgradeTestCommand.register(d);
    }
}
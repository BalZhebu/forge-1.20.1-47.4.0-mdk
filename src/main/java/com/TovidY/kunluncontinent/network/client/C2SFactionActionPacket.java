package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.capability.faction.FactionAPI;
import com.TovidY.kunluncontinent.item.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 阵营面板 / 盟约木棍的<b>所有操作</b>（客户端 → 服务端）。
 *
 * <h3>一个包干完所有动作</h3>
 * <p>面板上的「加入 / 移除 / 清空 / 刷新 / 领木棍」都是低频操作，
 * 分成 5 个包只会让注册表变长；用一个动作码更省事。</p>
 *
 * <h3>服务端必须重新校验</h3>
 * <p>客户端只说「我要加这个 UUID」，其余全由服务端判定：
 * 目标在不在、是否存活、距离够不够、名额满没满。改包也拿不到别处的实体。</p>
 *
 * <p>⚠️ 本类<b>不能</b>出现任何客户端类（面板集体校验见 {@code NetworkHandler}）。</p>
 */
public class C2SFactionActionPacket {

    /** 把一只生物拉进同盟。 */
    public static final int ADD_MOB = 1;
    /** 向一名玩家发起结盟请求（对方要在聊天栏点「加入」）。 */
    public static final int ADD_PLAYER = 2;
    /** 从自己的名单里移除。 */
    public static final int REMOVE = 3;
    /** 清空名单。 */
    public static final int CLEAR = 4;
    /** 刷新「附近可加入」列表。 */
    public static final int REFRESH = 5;
    /** 领一根盟约木棍。 */
    public static final int GIVE_WAND = 6;

    private final int action;
    private final UUID target;

    public C2SFactionActionPacket(int action, UUID target) {
        this.action = action;
        this.target = target;
    }

    public C2SFactionActionPacket(int action) {
        this(action, null);
    }

    public C2SFactionActionPacket(FriendlyByteBuf buf) {
        this.action = buf.readVarInt();
        this.target = buf.readBoolean() ? buf.readUUID() : null;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.action);
        buf.writeBoolean(this.target != null);
        if (this.target != null) {
            buf.writeUUID(this.target);
        }
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            switch (this.action) {
                case ADD_MOB -> addMob(player, this.target);
                case ADD_PLAYER -> addPlayer(player, this.target);
                case REMOVE -> {
                    if (this.target != null && FactionAPI.remove(player, this.target)) {
                        player.displayClientMessage(Component.literal("§a[阵营] 已移出同盟。"), true);
                        FactionAPI.sync(player);
                        FactionAPI.syncNearby(player);
                    }
                }
                case CLEAR -> {
                    FactionAPI.clear(player);
                    player.displayClientMessage(Component.literal("§e[阵营] 同盟名单已清空。"), true);
                    FactionAPI.sync(player);
                    FactionAPI.syncNearby(player);
                }
                case REFRESH -> FactionAPI.syncNearby(player);
                case GIVE_WAND -> giveWand(player);
                default -> {
                }
            }
        });
        context.setPacketHandled(true);
    }

    private static void addMob(ServerPlayer player, UUID targetId) {
        if (targetId == null || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        Entity entity = level.getEntity(targetId);
        if (!(entity instanceof LivingEntity living) || living == player || !living.isAlive()) {
            player.displayClientMessage(Component.literal("§c[阵营] 目标不存在或已消失。"), true);
            return;
        }
        if (living.distanceToSqr(player) > FactionAPI.ADD_RANGE * FactionAPI.ADD_RANGE) {
            player.displayClientMessage(Component.literal("§c[阵营] 目标太远了。"), true);
            return;
        }
        if (living instanceof Player) {
            // 玩家必须走「对方同意」那条路
            addPlayer(player, targetId);
            return;
        }
        reportResult(player, FactionAPI.addMob(player, living), living.getName().getString());
        if (FactionAPI.isAlly(player, targetId)) {
            FactionAPI.sync(player);
            FactionAPI.syncNearby(player);
        }
    }

    private static void addPlayer(ServerPlayer player, UUID targetId) {
        if (targetId == null) {
            return;
        }
        ServerPlayer other = player.server.getPlayerList().getPlayer(targetId);
        if (other == null) {
            player.displayClientMessage(Component.literal("§c[阵营] 该玩家不在线。"), true);
            return;
        }
        switch (FactionAPI.requestPlayer(player, other)) {
            case OK -> {
            } // requestPlayer 内部已经发了两边提示
            case ALREADY -> player.displayClientMessage(
                    Component.literal("§e[阵营] 你们已经是同盟了。"), true);
            case FULL -> player.displayClientMessage(
                    Component.literal("§c[阵营] 你的同盟玩家名额已满（30）。"), true);
            default -> player.displayClientMessage(
                    Component.literal("§c[阵营] 无法与目标结盟。"), true);
        }
    }

    private static void reportResult(ServerPlayer player, FactionAPI.Result result, String name) {
        switch (result) {
            case OK -> player.displayClientMessage(
                    Component.literal("§a[阵营] " + name + " 已加入同盟。"), true);
            case ALREADY -> player.displayClientMessage(
                    Component.literal("§e[阵营] " + name + " 已经在同盟里了。"), true);
            case FULL -> player.displayClientMessage(
                    Component.literal("§c[阵营] 同盟生物名额已满（30）。"), true);
            case REFUSED -> player.displayClientMessage(
                    Component.literal("§c[阵营] 该生物不愿与你同盟。"), true);
            case TOO_STRONG -> player.displayClientMessage(
                    Component.literal("§c[阵营] 该生物年限过高（≥8000 年），不愿与你同盟。"), true);
            default -> player.displayClientMessage(
                    Component.literal("§c[阵营] 无法加入该目标。"), true);
        }
    }

    private static void giveWand(ServerPlayer player) {
        if (hasWand(player)) {
            player.sendSystemMessage(Component.literal("§e[阵营] 背包里已经有一根盟约木棍了。"));
            return;
        }

        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.ALLY_WAND.get()));
        player.sendSystemMessage(Component.literal(
                "§a右键生物拉入同盟，潜行右键移出；右键玩家发起结盟请求。"));
    }

    /** 背包（含副手/装备栏）里是否已经有一根。 */
    private static boolean hasWand(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (isWand(stack)) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isWand(stack)) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (isWand(stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWand(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.ALLY_WAND.get());
    }
}

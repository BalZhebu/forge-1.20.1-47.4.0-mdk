package com.TovidY.kunluncontinent.capability.faction;

import com.TovidY.kunluncontinent.network.server.S2CFactionListPacket;
import com.TovidY.kunluncontinent.network.server.S2CFactionNearbyPacket;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 阵营系统的全部业务逻辑（谁和谁同盟、加人 / 删人 / 结盟请求 / 面板数据）。
 *
 * <h3>「同盟」的判定口径</h3>
 * <p>只认 {@link FactionEntry#uuid()}。判定是<b>双向</b>的、且两边都查：
 * {@code A 的名单里有 B} 或 {@code B 的名单里有 A} → 互为同盟。
 * 所以即使某一边的数据因为异常丢了，只要另一边还记着，保护依然生效。</p>
 *
 * <p>玩家 ↔ 玩家 的同盟在<b>双方名单里各写一条</b>（对称存储），这样两边的面板都能看到对面，
 * 而不是「我加了你，你的面板里却没有我」。</p>
 *
 * <h3>玩家结盟需要对方同意</h3>
 * <p>生物直接拉进来就行；玩家不行 —— 服务端发一条带 {@code [加入] / [拒绝]} 可点击文字的私聊，
 * 对方点「加入」走 {@code /klfaction join <uuid>}（<b>无 OP 门槛</b>，见 {@code FactionInviteCommand}）。
 * 请求 60 秒过期，只存内存（不乱写 NBT）。</p>
 *
 * <h3>施法者上下文（用于拦截 debuff）</h3>
 * <p>1.20.1 的 {@code MobEffectEvent.Applicable} 只告诉你「谁要被挂效果」，<b>不告诉你是谁挂的</b>。
 * 所以技能释放的入口（{@code CPacketReleaseSkill} 调 {@code handleRelease} 那一行）
 * 用 {@link #pushCaster}/{@link #popCaster} 压一份「当前施法者」，拦截时取出来判同盟。</p>
 */
public final class FactionAPI {

    /** 结盟请求有效期（tick）。 */
    public static final long REQUEST_TIMEOUT_TICKS = 1200L;

    /** 拉生物进同盟的距离上限（格）：和面板「附近实体」一致。 */
    public static final double ADD_RANGE = 64.0D;

    /** 面板「附近实体」扫描半径。 */
    public static final double NEARBY_RANGE = 32.0D;

    /** 待处理结盟请求：target → (requester → 过期 gameTime)。 */
    private static final Map<UUID, Map<UUID, Long>> PENDING = new HashMap<>();

    /** 当前施法者（技能同步执行期间的上下文）。 */
    private static final ThreadLocal<Player> CASTER = new ThreadLocal<>();

    private FactionAPI() {
    }

    // ==================================================================================
    //  基础查询
    // ==================================================================================

    public static FactionCapability cap(Player player) {
        if (player == null) {
            return null;
        }
        return player.getCapability(FactionCapabilityProvider.CAPABILITY).orElse(null);
    }

    public static boolean isAlly(Player owner, UUID uuid) {
        FactionCapability capability = cap(owner);
        return capability != null && capability.contains(uuid);
    }

    /**
     * 两个实体是否互为同盟（双向判定）。
     *
     * <p>只看「玩家名单」：生物没有名单，它是被玩家收进来的那一方。</p>
     */
    public static boolean areAllied(Entity a, Entity b) {
        if (a == null || b == null || a == b) {
            return false;
        }
        if (a instanceof Player pa && b instanceof Player pb && pa.getUUID().equals(pb.getUUID())) {
            return false;
        }
        if (a instanceof Player pa && isAlly(pa, b.getUUID())) {
            return true;
        }
        if (b instanceof Player pb && isAlly(pb, a.getUUID())) {
            return true;
        }
        return false;
    }

    // ==================================================================================
    //  施法者上下文
    // ==================================================================================

    public static void pushCaster(Player player) {
        CASTER.set(player);
    }

    public static void popCaster() {
        CASTER.remove();
    }

    /** @return 当前正在施法的玩家；不是技能同步执行期间返回 {@code null} */
    public static Player getCaster() {
        return CASTER.get();
    }

    /** 这个效果是否该被同盟保护挡下来（技能施法者 → 目标）。 */
    public static boolean blocksEffect(MobEffectInstance instance, LivingEntity target) {
        if (instance == null || target == null || instance.getEffect().isBeneficial()) {
            return false;
        }
        Player caster = getCaster();
        return caster != null && caster != target && areAllied(caster, target);
    }

    // ==================================================================================
    //  加人 / 删人
    // ==================================================================================

    public enum Result {
        OK,
        ALREADY,
        FULL,
        INVALID,
        /** 目标在「不可结盟」黑名单里（末影龙 / 坚守者 / 凋零 / 雪帝 / 魔鲸）。 */
        REFUSED,
        /** 敌对生物且年限达到上限（≥ 8000 年），不愿同盟。 */
        TOO_STRONG
    }

    /** 敌对生物能被拉进同盟的年限上限；{@code >=} 这个值就不愿同盟。 */
    public static final long HOSTILE_MAX_NIANXIAN = 8000L;

    /**
     * 代码写死的「不可结盟」名单：BOSS 级生物不进白名单。
     *
     * <p>延迟构造：{@code ModItems/EntityInit} 的 {@code RegistryObject.get()} 要等注册完成，
     * 放静态字段里可能在类加载期就炸。</p>
     */
    private static java.util.Set<net.minecraft.world.entity.EntityType<?>> blacklist;

    private static java.util.Set<net.minecraft.world.entity.EntityType<?>> blacklist() {
        if (blacklist == null) {
            blacklist = new java.util.HashSet<>();
            blacklist.add(net.minecraft.world.entity.EntityType.ENDER_DRAGON);
            blacklist.add(net.minecraft.world.entity.EntityType.WARDEN);
            blacklist.add(net.minecraft.world.entity.EntityType.WITHER);
            blacklist.add(com.TovidY.kunluncontinent.entity.EntityInit.ICE_EMPRESS.get());
            blacklist.add(com.TovidY.kunluncontinent.entity.EntityInit.DEMON_WHALE.get());
        }
        return blacklist;
    }

    /** 该实体是否被硬编码拒绝结盟。 */
    public static boolean isRefused(LivingEntity entity) {
        return entity != null && blacklist().contains(entity.getType());
    }

    /**
     * 是否「敌对生物」。
     *
     * <p>用原版标记接口 {@link net.minecraft.world.entity.monster.Enemy}（{@code Monster} 都实现它），
     * 而不是 {@code MobCategory.MONSTER} —— 后者会把一些 mod 的中立生物也算进来。
     * 僵尸猪灵、末影人这类「挂着敌对标记但平时中立」的也算敌对，按用户口径一并受年限限制。</p>
     */
    public static boolean isHostile(LivingEntity entity) {
        return entity instanceof net.minecraft.world.entity.monster.Enemy;
    }

    /** 读魂环年限（没挂到 mob capability 时按 0 处理）。 */
    public static long nianxianOf(LivingEntity entity) {
        var optional = entity.getCapability(MobAttributeCapabilityProvider.CAPABILITY);
        if (!optional.isPresent()) {
            return 0L;
        }
        MobAttributeCapability capability = optional.orElse(null);
        return capability == null ? 0L : capability.getNianxian();
    }

    /** 敌对且年限过高 → 不允许结盟（中立 / 和平生物不受这条限制）。 */
    public static boolean tooStrongForAlliance(LivingEntity entity) {
        return isHostile(entity) && nianxianOf(entity) >= HOSTILE_MAX_NIANXIAN;
    }

    /** 把一只生物拉进同盟（无需同意）。 */
    public static Result addMob(ServerPlayer owner, LivingEntity target) {
        FactionCapability capability = cap(owner);
        if (capability == null || target == null || target == owner || !target.isAlive()) {
            return Result.INVALID;
        }
        if (target instanceof Player) {
            return Result.INVALID;
        }
        // 🚨 邪魂师（敌对 NPC 分支）绝对不肯入盟 —— 在黑名单判定之前拦，
        //    否则它表面是「NPC」身份会绕过敌对年限限制
        if (target instanceof com.TovidY.kunluncontinent.entity.playernpc.EvilSoulMasterEntity) {
            return Result.REFUSED;
        }
        if (isRefused(target)) {
            return Result.REFUSED;
        }
        // 敌对的强者拉不动：年限 ≥ 8000 年一律拒绝（中立 / 和平生物不看年限）
        if (tooStrongForAlliance(target)) {
            return Result.TOO_STRONG;
        }
        if (capability.contains(target.getUUID())) {
            return Result.ALREADY;
        }
        if (capability.countMobs() >= FactionCapability.MAX_MOBS) {
            return Result.FULL;
        }
        if (capability.add(FactionEntry.of(target).withOnline(true))) {
            // 等同于给了一个命名牌：MC 的 despawn 判定会跳过它
            if (target instanceof net.minecraft.world.entity.Mob mob) {
                mob.setPersistenceRequired();
            }
            return Result.OK;
        }
        return Result.FULL;
    }

    /** 对玩家发起结盟请求（对方要在聊天栏点「加入」）。 */
    public static Result requestPlayer(ServerPlayer owner, ServerPlayer target) {
        if (owner == target) {
            return Result.INVALID;
        }
        FactionCapability capability = cap(owner);
        if (capability == null) {
            return Result.INVALID;
        }
        if (capability.contains(target.getUUID())) {
            return Result.ALREADY;
        }
        if (capability.countPlayers() >= FactionCapability.MAX_PLAYERS) {
            return Result.FULL;
        }

        long now = owner.serverLevel().getGameTime();
        Map<UUID, Long> forTarget = PENDING.computeIfAbsent(target.getUUID(), k -> new HashMap<>());
        forTarget.entrySet().removeIf(e -> e.getValue() < now);
        forTarget.put(owner.getUUID(), now + REQUEST_TIMEOUT_TICKS);

        sendInvite(owner, target);
        return Result.OK;
    }

    /** 处理对方点「加入 / 拒绝」。 */
    public static boolean respond(ServerPlayer target, UUID requesterId, boolean accept) {
        long now = target.serverLevel().getGameTime();
        Map<UUID, Long> forTarget = PENDING.get(target.getUUID());
        if (forTarget == null) {
            return false;
        }
        Long expire = forTarget.get(requesterId);
        if (expire == null || expire < now) {
            forTarget.remove(requesterId);
            return false;
        }
        forTarget.remove(requesterId);

        ServerPlayer requester = target.server.getPlayerList().getPlayer(requesterId);
        if (requester == null) {
            return false;
        }
        FactionCapability targetCap = cap(target);
        FactionCapability requesterCap = cap(requester);
        if (targetCap == null || requesterCap == null) {
            return false;
        }

        if (!accept) {
            msg(requester, "§e[阵营] §f" + target.getName().getString() + " §f拒绝了你的结盟请求。");
            msg(target, "§7[阵营] 你拒绝了 §f" + requester.getName().getString() + " §7 的结盟请求。");
            sync(requester);
            return true;
        }

        if (targetCap.countPlayers() >= FactionCapability.MAX_PLAYERS
                || requesterCap.countPlayers() >= FactionCapability.MAX_PLAYERS) {
            msg(target, "§c[阵营] 同盟名额已满，无法加入。");
            msg(requester, "§c[阵营] " + target.getName().getString() + " §c的同盟名额已满。");
            return false;
        }

        // 对称写入：两边面板都能看到对面
        targetCap.add(FactionEntry.of(requester).withOnline(true));
        requesterCap.add(FactionEntry.of(target).withOnline(true));

        msg(requester, "§a[阵营] §f" + target.getName().getString() + " §a已与你是同盟。");
        msg(target, "§a[阵营] §f" + requester.getName().getString() + " §a已与你是同盟。");
        sync(requester);
        sync(target);
        return true;
    }

    public static boolean remove(ServerPlayer owner, UUID uuid) {
        FactionCapability capability = cap(owner);
        if (capability == null || uuid == null) {
            return false;
        }
        FactionEntry entry = capability.find(uuid);
        if (entry == null) {
            return false;
        }
        capability.remove(uuid);

        // 玩家是双向存储的，单边删除会让对面「打不到我、我却能打他」—— 两边一起退
        if (entry.player()) {
            ServerPlayer other = owner.server.getPlayerList().getPlayer(uuid);
            if (other != null) {
                FactionCapability otherCap = cap(other);
                if (otherCap != null && otherCap.remove(owner.getUUID())) {
                    msg(other, "§e[阵营] §f" + owner.getName().getString() + " §e已解除与你的同盟。");
                    S2CFactionListPacket.send(other, view(other));
                }
            }
        }
        return true;
    }

    public static void clear(ServerPlayer owner) {
        FactionCapability capability = cap(owner);
        if (capability == null) {
            return;
        }
        for (FactionEntry entry : new ArrayList<>(capability.getAllies())) {
            if (entry.player()) {
                ServerPlayer other = owner.server.getPlayerList().getPlayer(entry.uuid());
                if (other != null) {
                    FactionCapability otherCap = cap(other);
                    if (otherCap != null && otherCap.remove(owner.getUUID())) {
                        msg(other, "§e[阵营] §f" + owner.getName().getString() + " §e已解除与你的同盟。");
                        S2CFactionListPacket.send(other, view(other));
                    }
                }
            }
        }
        capability.clear();
    }

    // ==================================================================================
    //  面板数据
    // ==================================================================================

    /** 自己名单的展示快照（带「目标还在不在」）。 */
    public static List<FactionEntry> view(ServerPlayer viewer) {
        FactionCapability capability = cap(viewer);
        List<FactionEntry> result = new ArrayList<>();
        if (capability == null) {
            return result;
        }
        ServerLevel level = viewer.serverLevel();

        // 一次遍历收集「当前维度还活着的实体 UUID」。
        // ⚠️ 之前用 level.getEntity(uuid) 单独查，配合「Online 没写进包」的 bug，
        //    面板上所有生物都是「已消失」；这里改成集合直查，判定口径也更明确（同维度 + 存活）。
        java.util.Set<UUID> present = new java.util.HashSet<>();
        for (Entity e : level.getAllEntities()) {
            if (e instanceof LivingEntity && e.isAlive()) {
                present.add(e.getUUID());
            }
        }

        for (FactionEntry entry : capability.getAllies()) {
            boolean online;
            if (entry.player()) {
                ServerPlayer other = viewer.server.getPlayerList().getPlayer(entry.uuid());
                online = other != null;
            } else {
                online = present.contains(entry.uuid());
            }
            result.add(entry.withOnline(online));
        }
        return result;
    }

    /** 附近可拉进同盟的实体（含是否已在名单里）。 */
    public static List<FactionEntry> nearby(ServerPlayer viewer) {
        List<FactionEntry> result = new ArrayList<>();
        FactionCapability capability = cap(viewer);
        for (Entity e : viewer.level().getEntities(viewer,
                viewer.getBoundingBox().inflate(NEARBY_RANGE))) {
            if (!(e instanceof LivingEntity living) || living == viewer || !living.isAlive()) {
                continue;
            }
            // 黑名单生物（BOSS）根本不列出来，免得玩家点了才发现「不愿同盟」
            if (isRefused(living)) {
                continue;
            }
            // 敌对且年限过高的也一样：列出来只会让人点到「拒绝」
            if (tooStrongForAlliance(living)) {
                continue;
            }
            // 已在名单里的不再重复列出（不然「加入」按钮会点出「已存在」）
            if (capability != null && capability.contains(living.getUUID())) {
                continue;
            }
            result.add(FactionEntry.of(living).withOnline(true));
        }
        return result;
    }

    /**
     * 给名单里的生物补一次「命名牌」效果（{@code persistenceRequired}）。
     *
     * <p>加人的那一刻已经设过一次；这里在开面板时兜底，把<b>改动前加进来的</b>老条目
     * 也补上 —— 否则那些生物仍然会被 MC 的正常去刷逻辑清掉。</p>
     */
    public static void applyPersistence(ServerPlayer viewer) {
        FactionCapability capability = cap(viewer);
        if (capability == null) {
            return;
        }
        ServerLevel level = viewer.serverLevel();
        for (FactionEntry entry : capability.getAllies()) {
            if (entry.player()) {
                continue;
            }
            Entity found = level.getEntity(entry.uuid());
            if (found instanceof net.minecraft.world.entity.Mob mob && !mob.isPersistenceRequired()) {
                mob.setPersistenceRequired();
            }
        }
    }

    /** 把名单推给客户端（面板刷新用）。 */
    public static void sync(ServerPlayer player) {
        if (player == null) {
            return;
        }
        S2CFactionListPacket.send(player, view(player));
    }

    /** 把「附近实体」推给客户端。 */
    public static void syncNearby(ServerPlayer player) {
        if (player == null) {
            return;
        }
        S2CFactionNearbyPacket.send(player, nearby(player));
    }

    // ==================================================================================
    //  内部
    // ==================================================================================

    private static void sendInvite(ServerPlayer owner, ServerPlayer target) {
        String ownerName = owner.getName().getString();
        UUID ownerId = owner.getUUID();

        Component invite = Component.literal("§e[阵营] §f" + ownerName + " §f请求与你结盟：")
                .append(Component.literal(" §a§l[加入]")
                        .withStyle(Style.EMPTY
                                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                                        "/klfaction join " + ownerId))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                        Component.literal("§7点击同意结盟")))
                                .withUnderlined(true)))
                .append(Component.literal("  §c§l[拒绝]")
                        .withStyle(Style.EMPTY
                                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                                        "/klfaction deny " + ownerId))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                        Component.literal("§7点击拒绝")))
                                .withUnderlined(true)));
        msg(target, invite);
        msg(owner, Component.literal("§7[阵营] 已向 §f" + target.getName().getString()
                + " §7发送结盟请求，等待对方在聊天栏点「加入」。").withStyle(ChatFormatting.GRAY));
    }

    private static void msg(ServerPlayer player, String text) {
        msg(player, Component.literal(text));
    }

    private static void msg(ServerPlayer player, Component component) {
        if (player != null) {
            player.sendSystemMessage(component);
        }
    }

    /**
     * 玩家下线时清掉指向他的待处理请求。
     *
     * <p>过期判断用的是世界 gameTime，这里拿不到世界，所以下线直接整张丢掉 ——
     * 反正人都不在线了，回来也得重新发请求。</p>
     */
    public static void cleanPending(UUID targetId) {
        if (targetId != null) {
            PENDING.remove(targetId);
        }
    }
}

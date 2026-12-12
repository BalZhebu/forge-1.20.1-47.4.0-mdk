package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.faction.FactionAPI;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 阵营保护：同盟之间<b>不互相造成伤害、也不互相挂负面效果</b>。
 *
 * <h3>为什么只拦 {@link LivingAttackEvent}</h3>
 * <p>它是伤害结算前的统一闸门 —— 近战、弹射物、范围技能、真伤、爆炸全都走
 * {@code hurt → LivingAttackEvent}，拦这一处就全覆盖，不用去每个技能里各写一遍
 * （项目里 {@code JinguEventHandler} 也是同一处拦「禁锢无法攻击」）。</p>
 *
 * <h3>为什么 debuff 要额外拦一层</h3>
 * <p>挂效果不经过伤害事件。1.20.1 的 {@link MobEffectEvent.Applicable} 只给
 * 「谁要被挂」，不给「谁挂的」，所以用 {@link FactionAPI#getCaster()} ——
 * 技能释放入口压进去的施法者上下文。只有<b>玩家主动施放技能那一瞬间</b>有效，
 * 定期 tick 里补挂的效果（寄生每 0.5 秒那种）不在保护范围内，这是已知边界。</p>
 *
 * <p>⚠️ 客户端直接 return：客户端没有名单数据（阵营只同步给开面板的人），
 * 放它进来只会白跑一遍判定；真正的拦截在服务端。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FactionProtectionHandler {

    /** 「打不到同盟」提示的节流（tick）：避免连击刷屏。 */
    private static final long HINT_COOLDOWN_TICKS = 20L;

    private static final Map<UUID, Long> LAST_HINT = new HashMap<>();

    private FactionProtectionHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.isCanceled()) {
            return;
        }
        Entity direct = event.getSource().getEntity();
        if (!(direct instanceof LivingEntity attacker) || attacker == target) {
            return;
        }
        if (!FactionAPI.areAllied(attacker, target)) {
            return;
        }
        event.setCanceled(true);
        if (attacker instanceof ServerPlayer player) {
            hintThrottled(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        if (FactionAPI.blocksEffect(event.getEffectInstance(), target)) {
            event.setResult(Event.Result.DENY);
            if (FactionAPI.getCaster() instanceof ServerPlayer player) {
                hintThrottled(player);
            }
        }
    }

    private static void hintThrottled(ServerPlayer player) {
        long now = player.level().getGameTime();
        Long last = LAST_HINT.get(player.getUUID());
        if (last != null && now - last < HINT_COOLDOWN_TICKS) {
            return;
        }
        LAST_HINT.put(player.getUUID(), now);
    }

    /** 下线时清掉节流记录与指向他的待处理结盟请求。 */
    @SubscribeEvent
    public static void onLogout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player.getUUID());
            FactionAPI.cleanPending(player.getUUID());
        }
    }

    /** 下线时清掉节流记录。 */
    public static void forget(UUID playerId) {
        if (playerId != null) {
            LAST_HINT.remove(playerId);
        }
    }
}

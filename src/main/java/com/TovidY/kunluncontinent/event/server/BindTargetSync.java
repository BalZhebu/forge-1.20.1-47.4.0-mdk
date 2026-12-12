package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.network.server.S2CBindTargetsPacket;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * 「挂在实体身上的技能特效」目标同步：把视野内谁带哪种效果每 10 tick 推给对应玩家。
 *
 * <h3>为什么服务端要管渲染</h3>
 * <p>原版只同步<b>玩家自己</b>（和坐骑）的 MobEffect，生物身上的效果客户端根本没有
 * （详见 {@link S2CBindTargetsPacket}）。所以纯客户端扫描的渲染器
 * （{@code JinguChainRenderer} 金链、{@code LanyinBindRenderer} 绿藤/蛛网/护盾）
 * 对生物一个目标都扫不到 —— 这就是「特效只对玩家有、对生物什么都没有」的根因。</p>
 *
 * <p>做法：每 {@value #INTERVAL_TICKS} tick 用玩家周围的碰撞箱检索一次（走区块实体索引，
 * 不是全服遍历），一次收集四种效果，合并成一个包；全都没有就不发包，
 * 客户端靠 30 tick 到期自然清除。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BindTargetSync {

    /** 发包间隔（tick）。客户端 TTL 是 30，留了足够余量。 */
    private static final int INTERVAL_TICKS = 10;

    /** 与渲染器保持一致，远处不白传。 */
    private static final double RANGE = 64.0D;

    private BindTargetSync() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % INTERVAL_TICKS != 0) {
            return;
        }

        MobEffect jingu = ModEffects.JINGU.get();
        MobEffect vine = ModEffects.LANYIN_VINE_BIND.get();
        MobEffect web = ModEffects.LANYIN_WEB_BIND.get();
        MobEffect shield = ModEffects.MIRROR_SHIELD.get();
        if (jingu == null || vine == null || web == null || shield == null) {
            return;
        }

        List<Integer> jinguIds = null;
        List<Integer> vineIds = null;
        List<Integer> webIds = null;
        List<Integer> shieldIds = null;

        for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(RANGE))) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            int id = living.getId();
            if (living.hasEffect(jingu)) {
                jinguIds = add(jinguIds, id);
            }
            if (living.hasEffect(vine)) {
                vineIds = add(vineIds, id);
            }
            if (living.hasEffect(web)) {
                webIds = add(webIds, id);
            }
            if (living.hasEffect(shield)) {
                shieldIds = add(shieldIds, id);
            }
        }

        if (jinguIds == null && vineIds == null && webIds == null && shieldIds == null) {
            // 没有目标就不发：客户端手里的旧快照会在 TTL 到期后自动失效
            return;
        }

        S2CBindTargetsPacket.send(player, toArray(jinguIds), toArray(vineIds),
                toArray(webIds), toArray(shieldIds));
    }

    private static List<Integer> add(List<Integer> list, int id) {
        if (list == null) {
            list = new ArrayList<>(4);
        }
        list.add(id);
        return list;
    }

    private static int[] toArray(List<Integer> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        int[] arr = new int[list.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }
}

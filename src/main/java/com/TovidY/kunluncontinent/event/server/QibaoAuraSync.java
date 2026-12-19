package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSupport;
import com.TovidY.kunluncontinent.network.server.S2CQibaoAuraPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * 七宝光环的「谁该画几道环」同步（服务端视角）。
 *
 * <h3>根因</h3>
 * <p>光环是客户端渲染的，之前只读本地玩家的 {@code qibaoAuraRings}（capability，只同步给本人），
 * 所以<b>被增幅的其他人/生物</b>永远没环。这里每 {@value #INTERVAL_TICKS} tick
 * 扫一遍玩家周围 {@value #RANGE} 格内的活体，按「身上七宝系效果的数量」打包下发。</p>
 *
 * <p>不需要知道是谁施放的：目标身上有几种七宝效果就画几道环，
 * 和施法者自己的道数口径完全一致（六个增益 + 真身）。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QibaoAuraSync {

    /** 发包间隔（tick）：客户端 TTL 30，留足余量。 */
    private static final int INTERVAL_TICKS = 10;

    /** 与渲染器一致的视野范围（格）。 */
    private static final double RANGE = 64.0D;

    private QibaoAuraSync() {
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

        List<Integer> ids = null;
        List<Integer> rings = null;
        for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(RANGE))) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            int count = QibaoSupport.ringsOn(living);
            if (count <= 0) {
                continue;
            }
            if (ids == null) {
                ids = new ArrayList<>(4);
                rings = new ArrayList<>(4);
            }
            ids.add(living.getId());
            rings.add(count);
        }
        if (ids == null) {
            // 没有目标就不发：客户端旧快照 30 tick 后自动失效
            return;
        }
        S2CQibaoAuraPacket.send(player, toArray(ids), toArray(rings));
    }

    private static int[] toArray(List<Integer> list) {
        int[] arr = new int[list.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }
}

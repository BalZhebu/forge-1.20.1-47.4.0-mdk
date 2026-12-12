package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.item.klitem.AllyWandItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 盟约木棍的右键入口。
 *
 * <h3>为什么不用 {@code Item#interactLivingEntity}</h3>
 * <p>原版 {@code Player#interactOn} 先跑 {@code entity.interact(...)} 再跑物品的
 * {@code interactLivingEntity} —— 村民会先开交易、马会先上马、别的 mod 的实体基本都重写了
 * {@code mobInteract}，木棍永远轮不到。{@link PlayerInteractEvent.EntityInteract} 在
 * 那之前触发，{@code setCanceled(true)} 就能把原版交互挡掉。</p>
 *
 * <p>只处理服务端；客户端那边让它照常走过去（{@code item.interactLivingEntity} 已不再做逻辑，
 * 不会有双重执行），挥手动画由服务端的 {@code SUCCESS} 结果驱动。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FactionWandHandler {

    private FactionWandHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof AllyWandItem)) {
            return;
        }
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        if (AllyWandItem.use(player, target)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}

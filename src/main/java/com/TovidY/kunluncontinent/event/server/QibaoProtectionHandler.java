package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerHunhuanAPI;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.eight.SkillQibao8;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 七宝琉璃塔的两个「保命类」魂技的挡伤处理（第八、第九）。
 *
 * <h3>为什么挂 LivingHurtEvent 而不是 LivingAttackEvent</h3>
 * <p>LivingAttackEvent 在原版 10 tick 无敌帧检查<b>之前</b>触发 ——
 * 高频小伤害（连续箭雨、多段判定）会白白消耗护体次数。
 * LivingHurtEvent 只在「这次伤害真的要落下去」时触发，挡一次就是一次实打实的命中。</p>
 *
 * <h3>与 CombatEventHandler 的关系</h3>
 * <p>同样是 HIGHEST：先到先得 —— 谁先 cancel 谁生效。被闪避/免伤挡掉的攻击
 * 不消耗护体次数（那次 LivingHurt 根本到不了本 handler）；被本 handler 挡掉的
 * 也轮不到伤害公式再跑一遍，双方语义互不干扰。</p>
 */
@Mod.EventBusSubscriber(modid = com.TovidY.kunluncontinent.KlMain.MOD_ID)
public final class QibaoProtectionHandler {

    private QibaoProtectionHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isRemoved()) {
            return;
        }

        // ============ 第九魂技：九宝无敌神光 —— 绝对无敌 ============
        if (player.hasEffect(ModEffects.QIBAO_INVINCIBLE.get())) {
            event.setCanceled(true);
            return;
        }

        // ============ 第八魂技：九宝神光护体 —— 免疫 8 次伤害并转精神力 ============
        if (!player.hasEffect(ModEffects.QIBAO_SHIELD.get())) {
            return;
        }
        int charges = player.getPersistentData().getInt(SkillQibao8.NBT_CHARGES);
        if (charges <= 0) {
            player.removeEffect(ModEffects.QIBAO_SHIELD.get());
            player.getPersistentData().remove(SkillQibao8.NBT_CHARGES);
            return;
        }

        event.setCanceled(true);
        charges--;
        player.getPersistentData().putInt(SkillQibao8.NBT_CHARGES, charges);

        // 本次伤害数值转化为精神力反哺（单次上限 1000，8 次 → 总上限 8000）
        float refund = Math.min(SkillQibao8.MAX_REFUND, Math.max(0f, event.getAmount()));
        if (refund > 0f) {
            PlayerHunhuanAPI.addJingshenli(player, refund);
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8f, 1.6f);

        if (charges <= 0) {
            player.removeEffect(ModEffects.QIBAO_SHIELD.get());
            player.getPersistentData().remove(SkillQibao8.NBT_CHARGES);
            player.displayClientMessage(Component.literal(
                    "§b§l九宝神光护体 §7神光消散（" + SkillQibao8.MAX_CHARGES + " 次挡伤全部用尽）"), true);
        } else {
            player.addEffect(new MobEffectInstance(ModEffects.QIBAO_SHIELD.get(),
                    Math.max(player.getEffect(ModEffects.QIBAO_SHIELD.get()).getDuration(), 40),
                    0, false, false, true));
            player.displayClientMessage(Component.literal(String.format(
                    "§b§l九宝神光护体 §7挡下一次伤害 §f(剩余 §e%d§f 次) §b精神力 +%.0f",
                    charges, refund)), true);
        }
    }
}

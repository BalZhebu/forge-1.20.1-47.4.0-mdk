package com.TovidY.kunluncontinent.godclass.buff;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * 极冰神神位被动 ——「极冰之威」。
 *
 * <p>造成伤害 +{@value #DAMAGE_BONUS_PERCENT}%，并让目标获得
 * {@value #FROST_SECONDS} 秒缓慢 II。定位是<b>控场型</b>：伤害增幅不如罗刹，
 * 但每一击都在给目标叠冰霜减速。</p>
 *
 * <p>实现挂在 {@link GodBuff#onLivingHurt}，由 {@code GodBuffEventHandler} 以
 * <b>LOWEST</b> 优先级调用，保证乘的是 {@code CombatEventHandler}（HIGHEST）重算后的最终伤害。</p>
 */
public class IceGodBuff extends GodBuff {

    public static final IceGodBuff INSTANCE = new IceGodBuff();

    /** 增伤倍率。 */
    public static final float DAMAGE_MULTIPLIER = 1.15F;

    /** 冰霜持续时间（tick）。 */
    public static final int FROST_TICKS = 80;

    /** 缓慢等级（amplifier：1 = 缓慢 II）。 */
    public static final int FROST_AMPLIFIER = 1;

    private static final int DAMAGE_BONUS_PERCENT = 15;
    private static final int FROST_SECONDS = 4;

    public IceGodBuff() {
        super("ice_god", ChatFormatting.DARK_AQUA, "极冰之威",
                "造成伤害 +" + DAMAGE_BONUS_PERCENT + "%，并让目标获得 "
                        + FROST_SECONDS + " 秒缓慢 II");
    }

    @Override
    public float onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return Float.NaN;
        }
        if (!GodBuffs.hasGod(player, godId())) {
            return Float.NaN;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return Float.NaN;
        }

        event.getEntity().addEffect(new MobEffectInstance(
                MobEffects.MOVEMENT_SLOWDOWN, FROST_TICKS, FROST_AMPLIFIER, false, true, true));

        return amount * DAMAGE_MULTIPLIER;
    }
}

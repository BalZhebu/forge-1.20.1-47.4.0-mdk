package com.TovidY.kunluncontinent.godclass.buff;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.godclass.LoneBambooGodPath;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * 孤竹神神位被动 ——「孤竹天成」。
 *
 * <p>造成伤害 <b>+{@value #DAMAGE_BONUS_PERCENT}%</b>，并按伤害的
 * <b>{@value #LIFESTEAL_PERCENT}%</b> 回复生命。</p>
 *
 * <h3>为什么给这么高</h3>
 * <p>孤竹是彩蛋路：全程只能吸孤竹魂环、拿不到任何别神位、第一环还必须自己撞上孤竹。
 * 代价这么大却<b>原本一条被动都没有</b>（{@code GodBuffs.ALL_PASSIVES} 里根本没有孤竹那一项），
 * 所以这里一次给足：伤害倍率比罗刹（+25%）/ 极冰（+15%）高一档，吸血也比罗刹（8%）高，
 * 但仍是常驻、无条件的稳定收益（不像天使是「只打亡灵 ×11」的场景爆发）。</p>
 *
 * <p>实现照 {@code LuoshaGodBuff} 的写法：挂在 {@link GodBuff#onLivingHurt}，
 * 由 {@code GodBuffEventHandler} 以 <b>LOWEST</b> 优先级调用，
 * 保证乘的是 {@code CombatEventHandler}（HIGHEST）重算后的最终伤害。</p>
 */
public class LoneBambooGodBuff extends GodBuff {

    public static final LoneBambooGodBuff INSTANCE = new LoneBambooGodBuff();

    /** 伤害倍率：+120% = ×2.2。 */
    public static final float DAMAGE_MULTIPLIER = 2.2F;

    /** 吸血比例：按最终伤害的 12% 回血。 */
    public static final float LIFESTEAL_RATIO = 0.12F;

    private static final int DAMAGE_BONUS_PERCENT = 120;
    private static final int LIFESTEAL_PERCENT = 12;

    public LoneBambooGodBuff() {
        super(LoneBambooGodPath.GOD_ID, ChatFormatting.DARK_GREEN, "孤竹天成",
                "造成伤害 +" + DAMAGE_BONUS_PERCENT + "%，并按伤害的 "
                        + LIFESTEAL_PERCENT + "% 回复生命");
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

        // 吸血：只有真的回了血才同步（满血时每次攻击都推一份完整 NBT 太浪费）
        float before = player.getHealth();
        player.heal(amount * LIFESTEAL_RATIO);
        if (player.getHealth() > before) {
            player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
                cap.setShengming(player.getHealth());
                SynsAPI.synsPlayerAttribute(player);
            });
        }

        return amount * DAMAGE_MULTIPLIER;
    }
}

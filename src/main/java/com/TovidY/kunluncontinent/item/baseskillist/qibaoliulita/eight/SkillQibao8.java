package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.eight;

import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSkills;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 七宝琉璃塔·第八魂技 <b>九宝神光护体</b>：给自身附上可挡 <b>8 次</b>任意伤害的神光，
 * 每挡一次把「该次伤害数值」转化成精神力反哺（单次上限 {@code #MAX_REFUND}）。
 *
 * <p>挡伤与转化逻辑在 {@code QibaoProtectionHandler}（{@code event/server}）：
 * 剩余次数存玩家 persistentData，减到 0 自动移除效果。</p>
 */
public class SkillQibao8 extends BaseSkillItem {

    /** 挡伤次数。 */
    public static final int MAX_CHARGES = 8;
    /** 单次伤害转精神力的上限。 */
    public static final float MAX_REFUND = 1000.0f;
    /** 剩余次数在玩家 persistentData 里的键。 */
    public static final String NBT_CHARGES = "KL_QibaoShieldCharges";

    @Override public float getBaseCost() { return 400f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.eight.description";
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel sl)) {
            return;
        }
        // 重铸神光：次数回满（重新释放 = 刷新）
        sp.getPersistentData().putInt(NBT_CHARGES, MAX_CHARGES);
        sp.addEffect(new MobEffectInstance(ModEffects.QIBAO_SHIELD.get(),
                QibaoSkills.SHIELD_TICKS, 0, false, false, true));
        sp.displayClientMessage(net.minecraft.network.chat.Component.literal("§b§l第八魂技：九宝神光护体！"), true);
    }
}

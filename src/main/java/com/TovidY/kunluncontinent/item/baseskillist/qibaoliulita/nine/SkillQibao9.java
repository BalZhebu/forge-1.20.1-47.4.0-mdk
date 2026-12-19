package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.nine;

import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.QibaoSkills;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 七宝琉璃塔·第九魂技 <b>九宝无敌神光</b>：
 * <ul>
 *   <li><b>绝对无敌 5 秒</b>（{@code QibaoProtectionHandler} 挡一切伤害）；</li>
 *   <li>期间<b>防御力整体清零</b>（{@code ModAttributeAPI#getFangyu} 顶部拦截）；</li>
 *   <li>施放瞬间的最终防御 ×1.0 作为<b>固定物攻</b>加回来（快照存 persistentData）。</li>
 * </ul>
 */
public class SkillQibao9 extends BaseSkillItem {

    /** 防御快照（已 ×1.5）在玩家 persistentData 里的键。 */
    public static final String NBT_FANGYU_SNAPSHOT = "KL_QibaoFangyuSnapshot";

    /** 防御 → 物攻的转化倍率。 */
    public static final float FANGYU_TO_GONGJI = 1.0f;

    @Override public float getBaseCost() { return 600f; }
    @Override public float getDamageMultiplier() { return 0f; }
    @Override public int getCastTime() { return 0; }

    @Override
    public String getDescriptionKey() {
        return "skill.qibaoliulita.nine.description";
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel sl)) {
            return;
        }
        // ⚠️ 快照必须在挂效果之前取 —— 挂上后 getFangyu 直接返回 0
        float fangyu = ModAttributeAPI.getFangyu(sp);
        float snapshot = Math.max(0f, fangyu) * FANGYU_TO_GONGJI;
        sp.getPersistentData().putFloat(NBT_FANGYU_SNAPSHOT, snapshot);

        sp.addEffect(new MobEffectInstance(ModEffects.QIBAO_INVINCIBLE.get(),
                QibaoSkills.INVINCIBLE_TICKS, 0, false, false, true));

        sp.displayClientMessage(net.minecraft.network.chat.Component.literal("§b§l第九魂技：九宝无敌神光！"), true);
    }

    /** 读防御快照（{@code QibaoInvincibleEffect#getWugong} 用）。 */
    public static float readFangyuSnapshot(Entity entity) {
        return entity.getPersistentData().getFloat(NBT_FANGYU_SNAPSHOT);
    }
}

package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import static com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem.dealSkillDamage;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 第六魂技 · <b>寄生种子</b>。
 *
 * <p>对面前 {@value #RANGE} 格内的敌人施加寄生：每 0.5 秒扣其最大生命值的 0.1%，
 * 扣除血量 ×10 返还施法者，持续 30 秒（调度与免疫掷骰在 {@link LanyinParasite}）。
 * 目标身上还有「免疫寄生」时不能再种（提示玩家）。</p>
 */
public class SkillLanyin6 extends BaseSkillItem {

    private static final double RANGE = 8.0;
    private static final double CONE_DOT = 0.0;

    @Override public float getBaseCost() { return 260f; }
    @Override public float getDamageMultiplier() { return 0.6f; }
    @Override public int getCastTime() { return 10; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.six.description"; }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {
        this.runSkill(level, player, finalDamage);
    }

    @Override
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage,
                              LivingEntity designatedTarget) {
        this.runSkill(level, player, finalDamage);
    }

    private void runSkill(Level level, Player player, float finalDamage) {
        if (level.isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Vec3 look = player.getLookAngle();
        Vec3 base = player.position();

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(RANGE + 1.0),
                e -> e != player && e.isAlive()
                        && player.distanceTo(e) <= SkillTuning.range(RANGE)
                        && e.position().subtract(base).normalize().dot(look) > CONE_DOT);

        int seeded = 0;
        int immune = 0;
        for (LivingEntity target : targets) {
            dealSkillDamage(target, finalDamage, level.damageSources().mobAttack(player));
            Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0);
            if (SkillFxToggle.useShader(player) && player instanceof ServerPlayer sp) {
                SkillFieldSender.send(sp, SkillEffectStyles.BURST_LANYIN_PARASITE,
                        c.x, c.y, c.z, 1.4F, 16);
            }
            if (!target.isAlive()) {
                continue;
            }
            if (LanyinParasite.apply((ServerPlayer) player, target)) {
                seeded++;
            } else {
                immune++;
            }
        }

        if (immune > 0) {
            player.displayClientMessage(Component.literal(
                    "§7有 §e" + immune + " §7个目标免疫寄生（种子无法萌发）"), true);
        }
        if (seeded > 0) {
            player.displayClientMessage(Component.literal(
                    "§a§l第六魂技：寄生种子！§7寄生 §e" + seeded + " §7个目标，每 0.5 秒抽血反哺"), true);
        }
        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.SWEET_BERRY_BUSH_PLACE, SoundSource.PLAYERS, 1.5f, 0.7f);
    }
}

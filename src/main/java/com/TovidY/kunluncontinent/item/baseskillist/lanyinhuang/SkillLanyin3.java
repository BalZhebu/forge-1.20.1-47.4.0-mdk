package com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang;

import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.potion.ModEffects;
import com.TovidY.kunluncontinent.render.skill.SkillEffectStyles;
import com.TovidY.kunluncontinent.render.skill.SkillFieldSender;
import com.TovidY.kunluncontinent.render.skill.SkillFxToggle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 第三魂技 · <b>蛛网束缚</b>（大范围控制）。
 *
 * <p>对自身周围 {@value #RANGE} 格、高度 ±{@value #HALF_HEIGHT} 格内所有生物实施禁锢
 * （与缠绕同一套 {@code JINGU} 强弱比规则），并造成一次比较弱的伤害。</p>
 *
 * <h3>禁锢时长（用户钦定）</h3>
 * <p>基础 15 秒，目标更强最短缩到 1 秒，更弱最长 {@value #MAX_SECONDS} 秒。</p>
 */
public class SkillLanyin3 extends BaseSkillItem {

    private static final double RANGE = 20.0;
    /** 高度 8 格 → 中心上下各 4。 */
    private static final double HALF_HEIGHT = 4.0;

    private static final float BASE_SECONDS = 15.0f;
    private static final float MIN_SECONDS = 1.0f;
    private static final float MAX_SECONDS = 45.0f;

    @Override public float getBaseCost() { return 380f; }
    @Override public float getDamageMultiplier() { return 1.2f; }
    @Override public int getCastTime() { return 20; }

    @Override
    public String getDescriptionKey() { return "skill.lanyinhuang.three.description"; }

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
        Vec3 base = player.position();

        AABB box = new AABB(base.x - RANGE, base.y - HALF_HEIGHT, base.z - RANGE,
                base.x + RANGE, base.y + HALF_HEIGHT, base.z + RANGE);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive());

        // ---- 特效：目标身上包裹绿色蛛网（{@link LanyinBindRenderer} 按标记效果渲染）----
        // 20 格范围靠一圈大冲击环交代边界（否则远处只看到几个小网，玩家以为没放出来）
        if (SkillFxToggle.useShader(player) && player instanceof ServerPlayer sp) {
            SkillFieldSender.send(sp, SkillEffectStyles.SHOCK_LANYIN,
                    base.x, base.y, base.z, (float) RANGE, 26);
        }
        if (!SkillFxToggle.useShader(player)) {
            var fx = com.TovidY.kunluncontinent.effect.ParticleFx.of(level, player);
            if (fx != null) {
                double rot = serverLevel.getGameTime() * 0.25;
                fx.budget(700);
                fx.shockRing(ParticleTypes.WHITE_ASH, base.add(0, 0.1, 0), RANGE, 1.2, 40);
                for (int i = 0; i < 6; i++) {
                    double a = rot + i * com.TovidY.kunluncontinent.effect.ParticleFx.TAU / 6;
                    Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
                    fx.line(ParticleTypes.WHITE_ASH, base.add(0, 0.5, 0),
                            base.add(dir.scale(RANGE * 0.92)).add(0, 0.5, 0), 0.5, 0.05, 0.0, Vec3.ZERO);
                }
            }
        }
        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 2.0f, 0.6f);
        level.playSound(null, base.x, base.y, base.z(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 1.3f);

        int bound = 0;
        for (LivingEntity target : targets) {
            dealSkillDamage(target, finalDamage, level.damageSources().mobAttack(player));
            if (!target.isAlive()) {
                continue;
            }
            int ticks = LanyinPower.bindTicks(player, target, BASE_SECONDS, MIN_SECONDS, MAX_SECONDS);
            target.addEffect(new MobEffectInstance(ModEffects.JINGU.get(), ticks, 0, false, true, true));
            // 渲染标记：绿色蛛网包裹（与禁锢同长度；JINGU 的金色锁链会被渲染器跳过）
            target.addEffect(new MobEffectInstance(ModEffects.LANYIN_WEB_BIND.get(), ticks, 0, false, false, false));
            bound++;
        }

        String extra = bound > 0 ? " §7缚住 §e" + bound + " §7个目标" : "";
        player.displayClientMessage(Component.literal("§a§l第三魂技：蛛网束缚！" + extra), true);
    }
}

package com.TovidY.kunluncontinent.potion.specialeffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * 霜冻 —— 雪帝的冻结 debuff（雪帝一阶段技能二 / 大冰球命中）。
 *
 * <h3>为什么和「禁锢」分开做</h3>
 * <p>逻辑几乎一样（移速归零 + 位移清零），但玩家必须一眼能分清「这是雪帝冻的」还是
 * 「这是圣光锁链」，所以单独注册一个蓝白色效果，而不是复用金色的 {@code JINGU}。</p>
 *
 * <h3>「移动速度为 0」怎么实现</h3>
 * <p>用一条 {@code MOVEMENT_SPEED} 的 {@link AttributeModifier.Operation#MULTIPLY_TOTAL}
 * 修饰符，数值 {@code -1.0}：所有加速/减速乘完之后再 ×(1 - 1) = <b>0</b>。
 * 比直接改 baseValue 稳 —— 那个会被别的修饰符重新抬起来。</p>
 *
 * <p>{@link #applyEffectTick} 再把水平速度清零：只靠属性挡不住击退、爆炸推力，
 * 也挡不住部分 AI 直接 {@code move()} 的位移。</p>
 *
 * <h3>要不要禁攻击</h3>
 * <p><b>不要</b>。用户对雪帝技能的定义只有「禁止移动」，被冻住的玩家还能还手，
 * 这和 {@code JinguEffect}（禁锢 + 禁攻击）是刻意的差别。</p>
 */
public class FrozenEffect extends MobEffect {

    /** 修饰符 id（1.20.1 的 MobEffect 这里用 String），固定值，别和 JINGU 撞。 */
    private static final String SPEED_MODIFIER_ID = "b3d81e05-4c7a-4f19-9e2a-71c5d8f0a3b4";

    public FrozenEffect() {
        super(MobEffectCategory.HARMFUL, 0x9FE8FF);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID,
                -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    /** 每 tick 都要跑（水平位移清零 + 冰粒子）。 */
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.setSprinting(false);
        entity.setShiftKeyDown(false);
        entity.setSpeed(0.0F);
        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
        }

        Vec3 motion = entity.getDeltaMovement();
        if (Math.abs(motion.x) > 1.0E-4 || Math.abs(motion.z) > 1.0E-4) {
            // y 保留：冻住不等于悬空
            entity.setDeltaMovement(0.0D, motion.y, 0.0D);
            entity.hurtMarked = true;
        }

        // 冰晶包裹感：只由服务端发，客户端数量会被放大，没必要两边都发
        if (entity.level() instanceof ServerLevel serverLevel && entity.tickCount % 3 == 0) {
            var box = entity.getBoundingBox();
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    entity.getX() + (entity.getRandom().nextDouble() - 0.5D) * box.getXsize(),
                    entity.getY() + entity.getRandom().nextDouble() * box.getYsize(),
                    entity.getZ() + (entity.getRandom().nextDouble() - 0.5D) * box.getZsize(),
                    2, 0.1D, 0.1D, 0.1D, 0.0D);
        }
    }
}

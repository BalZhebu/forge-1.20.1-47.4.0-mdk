package com.TovidY.kunluncontinent.entity.icempress;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * 雪帝的主 AI —— 「追人 + 按阶段概率轮盘」。
 *
 * <h3>节奏</h3>
 * <p>每个阶段有自己的攻击间隔（2s / 1.5s / 1s）。间隔一到就掷一次骰子：
 * 按 {@code meleeChance()} 决定「普攻」还是「技能」（技能在阶段池里随机抽，
 * 抽到不可用的会顺延，见 {@link IceEmpressEntity#castRandomSkill}）。</p>
 *
 * <h3>近战掷到了但够不着怎么办</h3>
 * <p><b>不消耗冷却</b>，继续走向目标 —— 这样「骰到普攻」不会因为差半格白掉一次攻击，
 * 走到够得着的下一 tick 立刻挥出来。</p>
 *
 * <h3>轮盘期间还在走</h3>
 * <p>距离大于近战距离就 {@code navigation.moveTo}。技能本身都是远程 / 召唤，
 * 所以它会一边逼近一边放技能，不会像原版 {@code MeleeAttackGoal} 那样站着等贴脸。</p>
 *
 * <h3>转场</h3>
 * <p>{@code canUse / canContinueToUse} 都排除 {@code isTransitioning()} —— 转场必须站桩，
 * 且这时它无敌，也不该继续输出。</p>
 */
public class IceEmpressAttackGoal extends Goal {

    private final IceEmpressEntity empress;

    /** 剩余攻击冷却（tick）。 */
    private int cooldown;

    public IceEmpressAttackGoal(IceEmpressEntity empress) {
        this.empress = empress;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.empress.getTarget();
        return target != null && target.isAlive() && !this.empress.isTransitioning();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        // 进场先缓半秒，避免刚进仇恨范围就贴脸糊一套
        this.cooldown = 10;
    }

    @Override
    public void stop() {
        this.empress.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.empress.getTarget();
        if (target == null) {
            return;
        }
        this.empress.getLookControl().setLookAt(target, 30.0F, 30.0F);

        double dist = this.empress.distanceTo(target);
        double reach = this.empress.meleeReach(target);

        if (dist > reach) {
            this.empress.getNavigation().moveTo(target, 1.0D);
        } else {
            this.empress.getNavigation().stop();
        }

        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }

        if (this.empress.getRandom().nextFloat() < this.empress.meleeChance()) {
            // 普攻：够得着才出手，够不着就继续走（不消耗冷却）
            if (dist <= reach + 0.6D) {
                this.empress.bossMelee(target);
                this.cooldown = this.empress.attackInterval();
            }
            return;
        }

        // 技能：全部不可用（没玩家等）时不消耗冷却，下 tick 重掷
        if (this.empress.castRandomSkill(target)) {
            this.cooldown = this.empress.attackInterval();
        }
    }
}

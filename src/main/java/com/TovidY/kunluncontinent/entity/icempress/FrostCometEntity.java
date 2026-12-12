package com.TovidY.kunluncontinent.entity.icempress;

import com.TovidY.kunluncontinent.entity.EntityInit;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 雪帝二阶段技能一 —— <b>大冰球</b>。
 *
 * <h3>命中结算（两段，刻意分开）</h3>
 * <ol>
 *   <li><b>命中伤害</b>：被砸中的那个实体吃一次 {@value #HIT_MULTIPLIER} 倍最终伤害，并被冻结
 *       {@value #FREEZE_TICKS} tick（3 秒）；</li>
 *   <li><b>爆炸伤害</b>：以命中点为中心 {@value #EXPLOSION_RADIUS} 格力，<b>再</b>结算一次
 *       {@value #HIT_MULTIPLIER} 倍最终伤害 —— 被砸中的实体<b>也会再吃这一下</b>，
 *       所以正撞上的目标是两次倍率伤害（用户明确要求）。</li>
 * </ol>
 *
 * <p>砸在方块上同样会爆，只是少了「命中」那一段。</p>
 *
 * <h3>为什么伤害不走 {@code hurt(source, amount)}</h3>
 * <p>模组的 {@code CombatEventHandler} 会把生物攻击重算成
 * {@code (攻击力 + 原始伤害) × 防御系数}。要想拿到「最终伤害 × N」，
 * 必须走 {@code BaseSkillItem.dealSkillDamage}（它把目标标成技能伤害，
 * 公式变成 {@code amount × 防御系数}），由雪帝的
 * {@link IceEmpressEntity#bossHit} 统一算基数。这里只负责选目标。</p>
 */
public class FrostCometEntity extends ThrowableProjectile {

    /** 存活上限（4 秒），避免飞出去还在跑。 */
    private static final int MAX_LIFE = 80;

    /** 命中 / 爆炸的最终伤害倍率（两段各一次）。 */
    public static final float HIT_MULTIPLIER = 1.8F;

    /** 爆炸半径（格）。 */
    private static final double EXPLOSION_RADIUS = 5.0D;

    /** 命中冻结时长（60 tick = 3 秒）。 */
    private static final int FREEZE_TICKS = 60;

    public FrostCometEntity(EntityType<? extends FrostCometEntity> type, Level level) {
        super(type, level);
    }

    public FrostCometEntity(Level level, IceEmpressEntity owner) {
        super(EntityInit.FROST_COMET.get(), owner, level);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        // 没有额外同步字段（位置 / 速度由原版 Entity 自己同步）
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            // 冰霜拖尾
            for (int i = 0; i < 4; i++) {
                double dx = (this.random.nextDouble() - 0.5D) * 0.6D;
                double dy = (this.random.nextDouble() - 0.5D) * 0.6D;
                double dz = (this.random.nextDouble() - 0.5D) * 0.6D;
                this.level().addParticle(ParticleTypes.SNOWFLAKE,
                        this.getX() + dx, this.getY() + dy, this.getZ() + dz, 0.0D, 0.0D, 0.0D);
            }
            this.level().addParticle(ParticleTypes.ITEM_SNOWBALL,
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            return;
        }
        if (this.tickCount > MAX_LIFE) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }
        IceEmpressEntity owner = this.owner();

        // ① 命中：1.8 倍 + 冻结 3 秒
        if (result.getEntity() instanceof LivingEntity target) {
            deal(target, owner);
            target.addEffect(new MobEffectInstance(ModEffects.FROZEN.get(), FREEZE_TICKS, 0));
        }

        // ② 爆炸：范围内再结算一次 1.8 倍（含刚被砸中的那个）
        this.explode(result.getLocation(), owner);
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide) {
            return;
        }
        this.explode(result.getLocation(), this.owner());
        this.discard();
    }

    /** 以 {@code center} 为球心的范围爆炸（只算敌人，不伤雪帝自己的小弟）。 */
    private void explode(Vec3 center, IceEmpressEntity owner) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double r = EXPLOSION_RADIUS;
        AABB area = new AABB(center.x - r, center.y - r, center.z - r,
                center.x + r, center.y + r, center.z + r);
        for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != owner)) {
            if (living.getPersistentData().getBoolean(IceEmpressEntity.MINION_KEY)) {
                continue;   // 自家召唤物不吃自己的爆炸
            }
            deal(living, owner);
        }

        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z,
                80, r * 0.5D, r * 0.35D, r * 0.5D, 0.12D);
        serverLevel.sendParticles(ParticleTypes.ITEM_SNOWBALL, center.x, center.y, center.z,
                30, r * 0.4D, r * 0.3D, r * 0.4D, 0.08D);
        serverLevel.playSound(null, center.x, center.y, center.z,
                SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 3.0F, 0.7F);
    }

    /** 结算一次最终伤害（有主走雪帝的统一口径，没主就兜一个魔法伤害）。 */
    private void deal(LivingEntity target, IceEmpressEntity owner) {
        if (!target.isAlive()) {
            return;
        }
        if (owner != null && owner.isAlive()) {
            owner.bossHit(target, HIT_MULTIPLIER);
        } else {
            target.hurt(this.damageSources().indirectMagic(this, this.getOwner()), 30.0F);
        }
    }

    private IceEmpressEntity owner() {
        Entity owner = this.getOwner();
        return owner instanceof IceEmpressEntity empress && empress.isAlive() ? empress : null;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}

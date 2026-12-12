package com.TovidY.kunluncontinent.entity.snowdemon;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.entity.Icecrysta.IceCrystalEntity;
import com.TovidY.kunluncontinent.item.ModItems;
import com.TovidY.kunluncontinent.worldgen.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.ForgeEventFactory;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.concurrent.atomic.AtomicReference;

public class SnowDemonEntity extends Monster implements GeoEntity {

    /** GeckoLib 的动画实例缓存：<b>每个实体一份</b>（不要做成 static，否则所有雪魔共享进度）。 */
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    public SnowDemonEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    // ==================================================================================
    //  GeckoLib 动画（idle / walk / attack 三个，名字与 animation.json 里完全一致）
    // ==================================================================================

    /**
     * 攻击动画的播放倍率。
     *
     * <p>基岩版导出的 attack 动画时长 1.55 秒（31 tick），而雪魔的实际攻速是
     * <b>近战 20 tick、冰球 21 tick（约 1.05 秒）</b> —— 1× 播的话动画永远播不完就被下一次攻击打断，
     * 看起来像「抬手一半就砍」。所以整体加速 1.5 倍：1.55 / 1.5 ≈ 1.03 秒 ≈ 20.6 tick，
     * 正好压在一次攻击周期内，动画能完整播完、下一击刚好接上。</p>
     */
    public static final double ATTACK_ANIM_SPEED = 1.5D;

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 基础层：站着播 idle、移动播 walk。transitionLength = 4 tick，切换不会硬跳。
        controllers.add(new AnimationController<>(this, "movement", 4, this::movementAnimation));
        // 攻击层：默认 STOP，靠 triggerAnim("attack", "attack") 播一次就停。
        // 两层叠加 → 走路的腿不动、上半身出拳，不会因为攻击把位移动画打断。
        // setAnimationSpeed：把 1.55 秒的攻击动画压到 ~1.03 秒，和攻速对齐（见 ATTACK_ANIM_SPEED）。
        controllers.add(new AnimationController<>(this, "attack", 2, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("attack"))
                .setAnimationSpeed(ATTACK_ANIM_SPEED));
    }

    private PlayState movementAnimation(AnimationState<SnowDemonEntity> state) {
        return state.setAndContinue(state.isMoving()
                ? RawAnimation.begin().thenLoop("walk")
                : RawAnimation.begin().thenLoop("idle"));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    // ==================================================================================
    //  年限 → 体型（越大年限的雪魔越大，上限 1.8 倍 = 旧模型的 8.5 格高）
    // ==================================================================================

    /** 体型下限：1 倍（模型实测 2.75 宽 × 2.88 高）。 */
    public static final float MIN_SCALE = 1.0F;
    /** 体型上限：1.8 倍（≈ 5.2 格高 × 4.95 格宽，已经是一只大 boss 的存在感，再大就笨重了）。 */
    public static final float MAX_SCALE = 1.8F;
    /** 年限区间，和 {@code MonsterYearConfig} 里雪魔的 10000~990000 对应。 */
    private static final long YEAR_MIN = 10_000L;
    private static final long YEAR_MAX = 990_000L;

    /**
     * 当前体型倍率：按魂环年限在 {@link #MIN_SCALE}~{@link #MAX_SCALE} 之间线性插值。
     *
     * <p>年限读不到时按 1 倍（宁可小一点也别突然巨大）。</p>
     */
    public float getDemonScale() {
        var optional = this.getCapability(MobAttributeCapabilityProvider.CAPABILITY);
        if (!optional.isPresent()) {
            return MIN_SCALE;
        }
        MobAttributeCapability capability = optional.orElse(null);
        if (capability == null) {
            return MIN_SCALE;
        }
        long years = capability.getNianxian();
        float t = Mth.clamp((float) (years - YEAR_MIN) / (float) (YEAR_MAX - YEAR_MIN), 0.0F, 1.0F);
        return MIN_SCALE + (MAX_SCALE - MIN_SCALE) * t;
    }

    /** 命中箱跟着体型一起放大 —— 和渲染器共用 {@link #getDemonScale()}，不会「看着大、打不着」。 */
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(this.getDemonScale());
    }

    /**
     * 任意同步数据变化时刷新一次命中箱。
     *
     * <p>客户端拿到魂环年限（{@code SPacketEntityAttribute}）后不会自动重算尺寸，
     * 这里兜底；{@code ClientPacketHandlers#entityAttribute} 也会直接刷一次。</p>
     */
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        this.refreshDimensions();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ARMOR, 9.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // ⚠️ 远程必须比近战<b>优先级高</b>（数字小）：
        //    MeleeAttackGoal 只要"有目标"就会一直 canUse（它会一直往玩家那边走），
        //    放在前面会把远程 Goal 整个挡住 → 玩家飞起来时雪魔永远只会干瞪眼。
        //    反过来：近战够得着时 IceBallAttackGoal.canUse() 返回 false，自然轮到近战。
        this.goalSelector.addGoal(1, new IceBallAttackGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }


    /**
     * 近战命中时触发普通攻击动画。
     * <p>GeckoLib 的 {@code triggerAnim} 自带同步：服务端调一次，所有追踪该实体的客户端都会播。</p>
     */
    @Override
    public boolean doHurtTarget(Entity target) {
        this.playAttackAnimation();
        return super.doHurtTarget(target);
    }

    /**
     * 播放一次攻击动画（1.55 秒，单次）。
     * <p>近战命中与<b>扔冰球</b>共用它 —— 远程技能在表现上就是「挥手 + 飞出冰球」。</p>
     */
    public void playAttackAnimation() {
        if (!this.level().isClientSide) {
            this.triggerAnim("attack", "attack");
        }
    }

    public static boolean checkSnowDemonSpawnRules(EntityType<SnowDemonEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!level.getBiome(pos).is(ModDimensions.POLAR_ICE_BIOME)) {
            return false;
        }
        int surfaceHeight = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        if (pos.getY() < surfaceHeight - 2) {
            return false;
        }
        return level.getBlockState(pos.below()).isValidSpawn(level, pos.below(), entityType)
                && level.getRawBrightness(pos, 0) >= 0;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
        if (this.random.nextFloat() < 0.1F) {
            this.spawnAtLocation(ModItems.RINSEI_INGOT.get());
        }
    }
}

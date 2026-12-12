package com.TovidY.kunluncontinent.entity.icempress;

import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.entity.EntityInit;
import com.TovidY.kunluncontinent.entity.Icecrysta.IceCrystalEntity;
import com.TovidY.kunluncontinent.entity.snowdemon.SnowDemonEntity;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.network.SynsAPI;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;


import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 雪帝 —— 极寒领域的敌对生物。
 *
 * <p><b>不会自然生成</b>：{@link #checkSpawnRules} 只允许刷怪蛋与指令，
 * 同时也<b>没有</b>注册 {@code SpawnPlacements}、没有进任何 biome 的 spawner 列表，
 * 三重保险。</p>
 *
 * <h3>动画（GeckoLib，名字与 {@code mob_148tpw.animation.json} 完全一致）</h3>
 * <ul>
 *   <li>{@code idle}（3.4s，loop）/ {@code walk}（1.36s，loop）—— {@code movement} 控制器按是否移动切换；</li>
 *   <li>{@code attack}（1.42s）—— {@code triggerAnim("attack", "attack")}，近战命中时播一次；</li>
 *   <li>{@code phase_two}（1.85s）—— 每次转场（{@link #startTransition()}）时播一次；</li>
 *   <li>{@code skill}（2.25s）—— 释放技能 / 转场收尾的冰爆时播一次。</li>
 * </ul>
 *
 * <h3>AI（三阶段）</h3>
 * <p><b>没有仇恨时站桩</b>：没有 {@code RandomStrollGoal}，只会转头（{@link RandomLookAroundGoal}）和看玩家。
 * 有目标后由 {@link IceEmpressAttackGoal} 接管：追到近战距离，并按阶段概率在「普攻 / 技能」之间轮盘。</p>
 *
 * <table border="1">
 *   <caption>阶段参数</caption>
 *   <tr><th>阶段</th><th>攻击间隔</th><th>普攻概率</th><th>普攻倍率</th><th>技能池</th></tr>
 *   <tr><td>一</td><td>1.5s</td><td>55%</td><td>×1.3</td><td>召唤冰晶 / 冻结 10 秒</td></tr>
 *   <tr><td>二</td><td>1.0s</td><td>50%</td><td>×2.0</td><td>+ 大冰球 / 召唤雪魔</td></tr>
 *   <tr><td>三</td><td>0.78s</td><td>35%</td><td>×2.4</td><td>+ 闪电 / 光圈爆发</td></tr>
 * </table>
 *
 * <h3>转场（一 / 二阶段打的剩 1% 血时）</h3>
 * <p>禁止移动 + 无敌 + 播 {@code phase_two}，{@link #TRANSITION_TICKS}（3 秒）后：
 * 爆炸把附近玩家推开、血量回满、进入下一阶段。第三阶段没有转场，血空即死。
 * 当前阶段写入 NBT（{@code Phase}），读档不会退回一阶段。</p>
 */
public class IceEmpressEntity extends Monster implements GeoEntity {

    /** GeckoLib 的动画实例缓存：<b>每个实体一份</b>（不要做成 static，否则所有雪帝共享进度）。 */
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    /**
     * 攻击动画播放倍率。
     *
     * <p>导出的 {@code attack} 是 1.42 秒（28.4 tick），而 {@code MeleeAttackGoal} 的默认攻击间隔是
     * 20 tick —— 1× 播的话每次都播不完就被下一次命中重新触发，看起来像「抬手一半又从头挥」。
     * 加速到 1.42 倍后约 20 tick，正好压在一次攻击周期内。</p>
     */
    public static final double ATTACK_ANIM_SPEED = 1.42D;

    // ==================================================================================
    //  三阶段
    // ==================================================================================

    /** 阶段总数（第三阶段没有转场，血空即死）。 */
    public static final int MAX_PHASE = 3;

    /** 每次进入转场的血量阈值：上限的 1%。 */
    public static final float TRANSITION_THRESHOLD = 0.01F;

    /** 转场持续 60 tick = 3 秒（phase_two 动画 1.85s 播完后由 skill 接上收尾）。 */
    private static final int TRANSITION_TICKS = 60;

    /** 进入新阶段时把玩家推开的半径（格）与力度。 */
    private static final double PUSH_RADIUS = 10.0D;
    private static final double PUSH_POWER = 1.8D;

    /** 小弟标记（写进 persistentData）：大冰球的范围爆炸不吃自家召唤物。 */
    public static final String MINION_KEY = "IceEmpressMinion";

    /** 阶段 → 攻击间隔（tick）：1.5 秒 / 1 秒 / 0.78 秒（15.6 取整 16）。 */
    private static final int[] PHASE_INTERVAL = {30, 20, 16};

    /** 阶段 → 普通攻击概率：55% / 50% / 35%。 */
    private static final float[] PHASE_MELEE_CHANCE = {0.55F, 0.50F, 0.35F};

    /** 阶段 → 普通攻击倍率：1.3 / 2.0 / 2.4。 */
    private static final float[] PHASE_MELEE_MULT = {1.3F, 2.0F, 2.4F};

    /** 技能作用半径（选目标用）。 */
    private static final double SKILL_RANGE = 32.0D;

    /** 冻结技能时长：10 秒。 */
    private static final int FREEZE_SKILL_TICKS = 100;

    /** 闪电技能半径：120 格。 */
    private static final double LIGHTNING_RANGE = 120.0D;

    /** 闪电附带的缓慢 I 时长：30 秒。 */
    private static final int LIGHTNING_SLOW_TICKS = 600;

    /** 光圈技能半径：60 格。 */
    private static final double NOVA_RANGE = 60.0D;

    /** 光圈扩散总时长（2 秒）。 */
    private static final int NOVA_TICKS = 40;

    /** 光圈伤害次数。 */
    private static final int NOVA_WAVES = 3;

    /** 光圈每次伤害倍率。 */
    private static final float NOVA_MULT = 3.0F;

    /** 闪电伤害倍率。 */
    private static final float LIGHTNING_MULT = 5.0F;

    /** 雪帝有仇恨时的禁飞半径（格）。 */
    public static final double FLIGHT_SUPPRESS_RADIUS = 150.0D;

    /**
     * 服务端存活中的雪帝（用于禁飞判定）。
     *
     * <p>用静态集合而不是每次 {@code getEntitiesOfClass} 扫 150 格：150 格 = 300×300 方块
     * ≈ 19×19 个区块，每 tick 每玩家扫一遍太贵；这里集合里通常只有 0~2 个元素，
     * 逐个比距离就够了。</p>
     *
     * <p>用 <b>WeakHashMap 支撑的 Set</b>：区块卸载走的是 {@code Entity#setRemoved}
     * （final，改不了），这时 {@link #remove(Entity.RemovalReason)} 不会触发，
     * 弱引用能保证没人再引用它时能正常被回收，不会因为区块卸载泄漏。</p>
     */
    private static final Set<IceEmpressEntity> SERVER_BOSSES =
            Collections.newSetFromMap(new WeakHashMap<>());

    /** 转场剩余 tick（>0 表示正在转场，站桩 + 无敌）。 */
    private int transitionTimer = 0;

    /** 当前阶段（1~{@link #MAX_PHASE}，持久化，读档后不会退回一阶段）。 */
    private int phase = 1;

    /** 光圈技能剩余 tick（>0 表示正在扩散）。 */
    private int novaTimer = 0;

    /** 光圈技能已经结算过的伤害波数。 */
    private int novaWavesDone = 0;

    /**
     * 血条名字的翻译键（同时也是「这根血条是谁的」的标记）。
     *
     * <h3>为什么不用实体显示名</h3>
     * <p>血条只能通过 {@code ClientboundBossEventPacket} 发到客户端，客户端还原出来的一律是
     * {@code LerpingBossEvent}，拿不到实体类型，也就 {@code instanceof} 不出来。
     * 于是固定用一个翻译键当标记：客户端渲染器（{@code IceEmpressBossBarRenderer}）
     * 比对 {@code getName()} 的 {@code TranslatableContents} 键即可精确识别。</p>
     *
     * <p>因此血条名字<b>不跟随命名牌</b>（名牌仍会显示玩家起的名字，血条始终是「雪帝」）。
     * 这是有意为之：一旦跟随改名，键就变成了字面量，自定义贴图会失效。</p>
     */
    public static final String BOSS_BAR_KEY = "boss.kunluncontinent.ice_empress";

    /**
     * BOSS 血条（服务端驱动，只在看得见本实体的玩家身上显示）。
     *
     * <p>与 {@code DemonWhaleEntity} 同一套写法：{@link #startSeenByPlayer} /
     * {@link #stopSeenByPlayer} 增删玩家，{@link #tick} 里刷进度。
     * {@code ServerBossEvent#setProgress} 内部会比对旧值，值没变不会发包，
     * 所以每 tick 调一次也不会刷屏。</p>
     *
     * <p>真正画出来的是客户端 {@code render/IceEmpressBossBarRenderer}（自定义贴图），
     * 原版那根由 {@code CustomizeGuiOverlayEvent.BossEventProgress} 取消掉。
     * 这里的颜色 / 遮罩只影响「是否压暗天空」等原版附带效果。</p>
     */
    private final ServerBossEvent bossEvent = (ServerBossEvent) new ServerBossEvent(
            Component.translatable(BOSS_BAR_KEY),
            BossEvent.BossBarColor.BLUE,
            BossEvent.BossBarOverlay.PROGRESS
    ).setDarkenScreen(true);

    public IceEmpressEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                // 真实血量由 MobAttributeCapability（年限 100万~999万）覆盖，这里只是兜底
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                // 速度略慢于僵尸（0.23）：Boss 靠技能施压，追人交给长距离 followRange
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ARMOR, 16.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));

        // 主 AI：追人 + 按阶段概率在「普攻 / 技能」之间轮盘（转场期间自动让位）
        this.goalSelector.addGoal(2, new IceEmpressAttackGoal(this));

        // ⚠️ 故意不加 RandomStrollGoal：没有仇恨时站桩不动（用户明确要求）。
        //    RandomLookAroundGoal 只转头、不位移，保留它避免站得像块木头。
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            // 客户端不需要做任何事：动画完全由 GeckoLib 控制器按 triggerAnim 的同步包驱动
            return;
        }

        // 注册到禁飞判定集合（只在真正 tick 时注册，避免 create 后立刻丢弃的实例泄漏）
        if (!SERVER_BOSSES.contains(this)) {
            SERVER_BOSSES.add(this);
        }

        // 兜底清目标：如果当前目标是自己召的小弟（被自家弹射物误伤触发 HurtByTargetGoal 时会这样），
        // 立刻放弃，避免「Boss 追着自己召唤物打」。
        if (isFriendlyToEmpress(this.getTarget())) {
            this.setTarget(null);
        }

        // 血条进度（setProgress 内部比对旧值，未变化不发包）
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        this.tickPhase();
        this.tickNova();
    }

    /**
     * 该实体是否属于「雪帝阵营」—— 雪帝本体，或带 {@link #MINION_KEY} 标签的召唤物。
     *
     * <p>雪帝<b>永不把这类实体当目标</b>（见 {@link #canAttack}），
     * 自家弹射物（冰晶的冰锥、雪魔的冰球）砸到它们也不结算伤害。</p>
     */
    public static boolean isFriendlyToEmpress(Entity entity) {
        return entity instanceof IceEmpressEntity
                || (entity != null && entity.getPersistentData().getBoolean(MINION_KEY));
    }

    /**
     * 索敌过滤：不给雪帝锁自家小弟。
     *
     * <p>{@code HurtByTargetGoal} / 其它目标 Goal 最终都会走这里
     * （{@code TargetGoal#canAttack} 的第一个 invoke 就是 {@code Mob.canAttack}）。
     * 不加这层的话，雪魔小弟的冰球偶尔砸到本体，雪帝就会把小弟当仇人追着打。</p>
     */
    @Override
    public boolean canAttack(LivingEntity target) {
        return !isFriendlyToEmpress(target) && super.canAttack(target);
    }

    // ==================== 阶段与转场 ====================

    /** 当前阶段（1~3）。 */
    public int getPhase() {
        return this.phase;
    }

    /** 转场中（站桩 + 无敌 + 不主动攻击）。 */
    public boolean isTransitioning() {
        return this.transitionTimer > 0;
    }

    private void tickPhase() {
        if (this.transitionTimer > 0) {
            if (--this.transitionTimer <= 0) {
                this.endTransition();
            } else {
                // 兜底：绕过 hurt 的扣血（比如直接 setHealth 的斩杀类技能）也抬回 1%
                float gate = this.getMaxHealth() * TRANSITION_THRESHOLD;
                if (this.getHealth() < gate) {
                    this.setHealth(gate);
                }

                // 站桩：清寻路 + 掐掉水平位移（垂直保留，免得卡在半空）
                this.getNavigation().stop();
                Vec3 motion = this.getDeltaMovement();
                if (motion.x != 0.0D || motion.z != 0.0D) {
                    this.setDeltaMovement(0.0D, motion.y, 0.0D);
                }
            }
            return;
        }

        // 第三阶段没有转场：血空就正常死
        if (this.phase >= MAX_PHASE) {
            return;
        }
        // 出生保护：刚生成时属性 / 最大生命还没同步完，血量可能暂时低于 1%，
        // 不挡的话会出现「一刷出来就转场回满血」。
        if (this.tickCount < 40) {
            return;
        }
        if (this.getHealth() <= this.getMaxHealth() * TRANSITION_THRESHOLD) {
            this.startTransition();
        }
    }

    private void startTransition() {
        this.transitionTimer = TRANSITION_TICKS;
        this.setInvulnerable(true);   // 免疫几乎全部伤害（BYPASSES_INVULNERABILITY 除外）

        // GeckoLib 的 triggerAnim 自带同步：服务端调一次，所有追踪它的客户端都会播
        this.triggerAnim(ANIM_PHASE_CONTROLLER, "phase_two");

        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        // 转场期间不打了（nova 也停掉）
        this.novaTimer = 0;

        this.playSound(SoundEvents.WITHER_SPAWN, 2.0F, 1.4F);
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 c = this.position();
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    c.x, c.y + this.getBbHeight() * 0.5D, c.z,
                    80, 1.6D, 1.2D, 1.6D, 0.05D);
        }
    }

    /**
     * 转场结束 = <b>进入下一阶段</b>：回满血、播冰爆、把附近玩家炸开（保留原设定）。
     */
    private void endTransition() {
        this.setInvulnerable(false);
        this.phase = Math.min(MAX_PHASE, this.phase + 1);
        this.setHealth(this.getMaxHealth());

        this.triggerAnim(ANIM_SKILL_CONTROLLER, "skill");

        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 c = this.position();
            double cy = c.y + this.getBbHeight() * 0.5D;

            // 粒子爆炸：只用粒子 + 音效，不生成 Explosion 实体（不破坏方块）
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, cy, c.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, c.x, cy, c.z, 120, 1.8D, 1.4D, 1.8D, 0.12D);
            serverLevel.sendParticles(ParticleTypes.END_ROD, c.x, cy, c.z, 60, 1.2D, 1.0D, 1.2D, 0.18D);

            // 把近处玩家往外推一下，纯粹是表现，不造成伤害（每次进入新阶段都有）
            for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(PUSH_RADIUS))) {
                Vec3 dir = player.position().subtract(c);
                if (dir.lengthSqr() < 1.0E-4D) {
                    dir = new Vec3(0.0D, 0.0D, 1.0D);
                }
                dir = dir.normalize();
                player.push(dir.x * PUSH_POWER, 0.6D, dir.z * PUSH_POWER);
                player.hurtMarked = true;

                player.displayClientMessage(
                        Component.literal("§b雪帝 §7· §f进入 §b第" + NO_PHASE[this.phase] + "阶段§f！"), false);
            }
        }

        this.playSound(SoundEvents.GENERIC_EXPLODE, 3.0F, 0.9F);
    }

    /** 阶段的中文数字（提示用）。 */
    private static final String[] NO_PHASE = {"", "一", "二", "三"};

    // ==================== 伤害拦截（锁血） ====================

    /**
     * 转场期间无敌。
     *
     * <h3>为什么只靠 {@code setInvulnerable(true)} 不够</h3>
     * <p>原版 {@code Entity#isInvulnerableTo} 的判定是</p>
     * <pre>
     *   invulnerable &amp;&amp; !source.is(BYPASSES_INVULNERABILITY) &amp;&amp; <b>!source.isCreativePlayer()</b>
     * </pre>
     * <p><b>创造模式玩家的攻击会直接绕过 invulnerable</b>。玩家在创造模式里测 BOSS 时
     * 一刀就能穿过去 —— 这就是"转场时依旧掉血"的原因。这里把创造模式那条也一起拦掉，
     * 只保留 {@code /kill} 这类 {@code BYPASSES_INVULNERABILITY} 的伤害能生效。</p>
     */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.isTransitioning() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    /**
     * 伤害入口：<b>只负责转场无敌</b>。
     *
     * <p>1% 锁血<b>不在这里</b>做 —— 这一层的 {@code amount} 还是原版攻击力（几到几十），
     * 本模组的最终伤害是 {@code CombatEventHandler} 在 {@code LivingHurtEvent} 里用
     * 「物攻 + 原版伤害」重算出来的（几百上千）。在这里判阈值永远判不到。锁血见 {@link #actuallyHurt}。</p>
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) {
            return super.hurt(source, amount);
        }

        // 转场：绝对锁血（连创造模式玩家的攻击也挡，见 isInvulnerableTo 的说明）
        if (this.isTransitioning() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }

        return super.hurt(source, amount);
    }

    /**
     * 1% 锁血：<b>先让伤害打实，扣完血再把血量抬回 1%</b>。
     *
     * <h3>为什么必须在这里</h3>
     * <p>{@code actuallyHurt} 是唯一拿得到"最终伤害"的地方：它内部依次执行
     * {@code LivingHurtEvent}（{@code CombatEventHandler} 在这里把伤害重算成最终值）
     * → 护甲吸收 → {@code LivingDamageEvent} → 最后才 {@code setHealth(getHealth() - f1)}。</p>
     *
     * <p>在 {@code super} 之后检查一次，可以同时满足两个要求：</p>
     * <ul>
     *   <li><b>伤害照常生效</b>：伤害数字、仇恨、击退、吸血、
     *       {@code CombatDamageBackupHandler} 兜底全部按全额走，不会显示一个被砍过的数字；</li>
     *   <li><b>血量不许跌破 1%</b>：抬回正好 1% 并立刻进入转场。</li>
     * </ul>
     *
     * <p>{@code LivingEntity#hurt} 是在调用完 {@code actuallyHurt} <b>之后</b>才判断
     * {@code isDeadOrDying()} 并触发 {@code die()}，所以哪怕这一击是致死量，
     * 也会被抬回 1% 而不是直接死亡 —— 一击秒杀同样跳不过转场。</p>
     *
     * <p>第三阶段（{@link #MAX_PHASE}）不锁血，正常被打死。</p>
     */
    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        float before = this.getHealth();
        super.actuallyHurt(source, amount);

        if (this.level().isClientSide || this.phase >= MAX_PHASE) {
            return;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;   // /kill、虚空等照常生效
        }

        float gate = this.getMaxHealth() * TRANSITION_THRESHOLD;
        if (before > gate && this.getHealth() <= gate) {
            this.setHealth(gate);   // 精确锁在 1%
            this.startTransition(); // 进入 3 秒无敌转场
        }
    }

    // ==================== 禁飞领域 ====================

    /**
     * 玩家是否处于「有仇恨的雪帝」的禁飞领域内（半径 {@link #FLIGHT_SUPPRESS_RADIUS}）。
     *
     * <p>由 {@code PWPlayerTickEvent#updatePlayerFly} 每 tick 调用。集合通常为空或一两个元素，
     * 只做一次距离平方比较，开销可以忽略；玩家离开范围后这里返回 {@code false}，
     * 原来的飞行判定（精神力 &gt; 5000 可飞）会自动把飞行权还回去。</p>
     *
     * <p>只有<b>有仇恨</b>（{@code getTarget() != null}）才生效 —— 没有目标的雪帝
     * 只是个站桩雕像，不该影响路过的人。</p>
     */
    public static boolean isFlightSuppressedNear(Player player) {
        if (player == null || player.level().isClientSide || SERVER_BOSSES.isEmpty()) {
            return false;
        }
        double maxDistSqr = FLIGHT_SUPPRESS_RADIUS * FLIGHT_SUPPRESS_RADIUS;
        for (IceEmpressEntity boss : SERVER_BOSSES) {
            if (boss.isRemoved() || !boss.isAlive()) continue;
            if (boss.level() != player.level()) continue;
            if (boss.getTarget() == null) continue;
            if (boss.distanceToSqr(player) <= maxDistSqr) {
                return true;
            }
        }
        return false;
    }

    /**
     * 死亡 / 丢弃 / 换维度时从禁飞集合里摘掉。
     *
     * <p>不能覆盖 {@code setRemoved} —— 它在 1.20.1 里是 {@code final}
     * （编译会报"无法覆盖 Entity 中的 setRemoved"）。区块卸载走的就是 {@code setRemoved}，
     * 那条路靠 WeakHashMap 兜底。</p>
     */
    @Override
    public void remove(Entity.RemovalReason reason) {
        super.remove(reason);
        SERVER_BOSSES.remove(this);
    }

    // ==================================================================================
    //  GeckoLib 动画（idle / walk / attack / skill / phase_two，名字与 animation.json 一致）
    // ==================================================================================

    /** 攻击层控制器名（{@code triggerAnim} 的第一个参数是<b>控制器名</b>，不是动画名）。 */
    public static final String ANIM_ATTACK_CONTROLLER = "attack";
    /** 转场层控制器名：只放 {@code phase_two}。 */
    public static final String ANIM_PHASE_CONTROLLER = "phase";
    /** 技能层控制器名：只放 {@code skill}（和转场分开，两条各自有独立的播放倍率）。 */
    public static final String ANIM_SKILL_CONTROLLER = "skill";

    /** {@code phase_two} 播放倍率：1.85s / 0.6 ≈ 3.1s，正好铺满 3 秒转场。 */
    public static final double PHASE_TWO_ANIM_SPEED = 0.6D;

    /** {@code skill} 播放倍率：2.25s / 2.0 ≈ 1.13s，三阶段 0.78 秒一次也能大体播完。 */
    public static final double SKILL_ANIM_SPEED = 2.0D;

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 基础层：站着播 idle、移动播 walk。transitionLength = 4 tick，切换不会硬跳。
        controllers.add(new AnimationController<>(this, "movement", 4, this::movementAnimation));

        // 攻击层：默认 STOP，靠 triggerAnim("attack", "attack") 播一次就停。
        // 与 movement 分开两层 → 走路时上半身照样挥剑，不会把位移动画打断。
        controllers.add(new AnimationController<>(this, ANIM_ATTACK_CONTROLLER, 2, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("attack"))
                .setAnimationSpeed(ATTACK_ANIM_SPEED));

        // 转场层：只播 phase_two（单次）。放慢到 0.6 倍 → 约 3.1 秒，正好铺满 3 秒转场。
        controllers.add(new AnimationController<>(this, ANIM_PHASE_CONTROLLER, 2, state -> PlayState.STOP)
                .triggerableAnim("phase_two", RawAnimation.begin().thenPlay("phase_two"))
                .setAnimationSpeed(PHASE_TWO_ANIM_SPEED));

        // 技能层：只播 skill（单次）。加速到 1.8 倍 → 约 1.25 秒，三阶段 1 秒一次也大体播得完。
        controllers.add(new AnimationController<>(this, ANIM_SKILL_CONTROLLER, 2, state -> PlayState.STOP)
                .triggerableAnim("skill", RawAnimation.begin().thenPlay("skill"))
                .setAnimationSpeed(SKILL_ANIM_SPEED));
    }

    private PlayState movementAnimation(AnimationState<IceEmpressEntity> state) {
        return state.setAndContinue(state.isMoving()
                ? RawAnimation.begin().thenLoop("walk")
                : RawAnimation.begin().thenLoop("idle"));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    /** 近战命中时触发攻击动画。 */
    @Override
    public boolean doHurtTarget(Entity target) {
        this.playAttackAnimation();
        return super.doHurtTarget(target);
    }

    /** 播放一次普通攻击（挥剑）动画；{@code triggerAnim} 自带同步，服务端调即可。 */
    public void playAttackAnimation() {
        if (!this.level().isClientSide) {
            this.triggerAnim(ANIM_ATTACK_CONTROLLER, "attack");
        }
    }

    /** 播放一次技能（冰爆）动画；{@code triggerAnim} 自带同步，服务端调即可。 */
    public void playSkillAnimation() {
        if (!this.level().isClientSide) {
            this.triggerAnim(ANIM_SKILL_CONTROLLER, "skill");
        }
    }

    // ==================================================================================
    //  攻击参数（给 IceEmpressAttackGoal 读）
    // ==================================================================================

    private int phaseIndex() {
        return Mth.clamp(this.phase - 1, 0, PHASE_INTERVAL.length - 1);
    }

    /** 当前阶段的攻击间隔（tick）：2s / 1.5s / 1s。 */
    public int attackInterval() {
        return PHASE_INTERVAL[this.phaseIndex()];
    }

    /** 当前阶段「这次尝试出普攻」的概率。 */
    public float meleeChance() {
        return PHASE_MELEE_CHANCE[this.phaseIndex()];
    }

    /** 当前阶段的普攻倍率。 */
    public float meleeMultiplier() {
        return PHASE_MELEE_MULT[this.phaseIndex()];
    }

    /** 近战够得着的距离（按双方碰撞箱算，避免「看着贴上却打空」）。 */
    public double meleeReach(LivingEntity target) {
        return this.getBbWidth() * 0.5D + 1.2D + target.getBbWidth() * 0.5D;
    }

    // ==================================================================================
    //  伤害口径
    // ==================================================================================

    /**
     * 雪帝所有伤害的唯一出口 —— 打出「最终伤害 × multiplier」。
     *
     * <h3>为什么要这么绕</h3>
     * <p>模组的 {@code CombatEventHandler} 会把生物攻击重算成
     * {@code (物攻 + 原始伤害) × 防御系数}（还会叠暴击 / 闪避）。直接
     * {@code hurt(source, N)} 拿到的是「N 加在物攻上」，不是倍率。</p>
     *
     * <p>这里把基数取成和普攻公式完全一致的 {@code 物攻 + 原版攻击力}，再交给
     * {@link BaseSkillItem#dealSkillDamage} —— 它会把目标标记成「技能伤害」，
     * 公式变成 {@code amount × 防御系数}，所以倍率是<b>精确</b>的
     * （暴击 / 闪避 / 护甲依旧照常参与，和普攻一致）。</p>
     */
    public void bossHit(LivingEntity target, float multiplier) {
        if (target == null || !target.isAlive() || this.level().isClientSide) {
            return;
        }
        float base = ModAttributeAPI.getGongji(this)
                + (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        BaseSkillItem.dealSkillDamage(target, base * multiplier, this.damageSources().mobAttack(this));
    }

    /** 一次普攻：挥剑动画 + 当前阶段倍率的伤害。 */
    public void bossMelee(LivingEntity target) {
        this.playAttackAnimation();
        this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.2F, 0.8F);
        this.bossHit(target, this.meleeMultiplier());
    }

    // ==================================================================================
    //  技能池
    // ==================================================================================

    private static final int SKILL_ICE_CRYSTAL = 1;
    private static final int SKILL_FREEZE = 2;
    private static final int SKILL_FROST_BALL = 3;
    private static final int SKILL_SNOW_DEMON = 4;
    private static final int SKILL_LIGHTNING = 5;
    private static final int SKILL_NOVA = 6;

    private static final int[] PHASE1_SKILLS = {SKILL_ICE_CRYSTAL, SKILL_FREEZE};
    private static final int[] PHASE2_SKILLS = {
            SKILL_ICE_CRYSTAL, SKILL_FREEZE, SKILL_FROST_BALL, SKILL_SNOW_DEMON};
    private static final int[] PHASE3_SKILLS = {
            SKILL_ICE_CRYSTAL, SKILL_FREEZE, SKILL_FROST_BALL, SKILL_SNOW_DEMON,
            SKILL_LIGHTNING, SKILL_NOVA};

    /**
     * 随机放一个当前阶段可用的技能。
     *
     * <p>「可用」= 有合法目标（冻结要附近有玩家、闪电要 120 格内有玩家…）。
     * 所以先打乱池子再逐个尝试：抽到不可用的就顺延下一个，全都不可用才返回
     * {@code false}（交给 Goal 不消耗冷却，下 tick 再试）。</p>
     */
    public boolean castRandomSkill(LivingEntity target) {
        int[] pool = this.phase >= 3 ? PHASE3_SKILLS
                : (this.phase == 2 ? PHASE2_SKILLS : PHASE1_SKILLS);
        int[] order = pool.clone();
        for (int i = order.length - 1; i > 0; i--) {
            int j = this.getRandom().nextInt(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }
        for (int skill : order) {
            if (this.castSkill(skill, target)) {
                return true;
            }
        }
        return false;
    }

    private boolean castSkill(int id, LivingEntity target) {
        boolean ok = switch (id) {
            case SKILL_ICE_CRYSTAL -> this.summonIceCrystal();
            case SKILL_FREEZE -> this.castFreeze();
            case SKILL_FROST_BALL -> this.castFrostBall(target);
            case SKILL_SNOW_DEMON -> this.summonSnowDemon();
            case SKILL_LIGHTNING -> this.castLightning();
            case SKILL_NOVA -> this.castNova();
            default -> false;
        };
        if (ok) {
            this.playSkillAnimation();
        }
        return ok;
    }

    // ── 技能一：召唤冰晶（无冷却、不限数量） ──
    private boolean summonIceCrystal() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        IceCrystalEntity crystal = EntityInit.ICE_CRYSTAL.get().create(serverLevel);
        if (crystal == null) {
            return false;
        }
        Vec3 pos = this.minionSpawnPos(4.0D);
        crystal.moveTo(pos.x, pos.y, pos.z, this.getRandom().nextFloat() * 360.0F, 0.0F);
        this.prepareMinion(crystal);
        serverLevel.addFreshEntity(crystal);
        SynsAPI.synsEntityAttribute(crystal);
        return true;
    }

    private boolean castFreeze() {
        Player player = this.nearestPlayer(SKILL_RANGE);
        if (player == null) {
            return false;
        }
        player.addEffect(new MobEffectInstance(ModEffects.FROZEN.get(), FREEZE_SKILL_TICKS, 0));

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 0.9D, player.getZ(),
                    40, 0.7D, 0.9D, 0.7D, 0.02D);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.6F, 1.6F);
        }
        return true;
    }

    // ── 技能三（二阶段）：大冰球 ──
    private boolean castFrostBall(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        Vec3 from = this.getEyePosition().add(0.0D, -0.8D, 0.0D);
        FrostCometEntity orb = new FrostCometEntity(serverLevel, this);
        orb.setPos(from.x, from.y, from.z);
        Vec3 dir = target.getEyePosition().subtract(from).normalize();
        orb.shoot(dir.x, dir.y, dir.z, 2.2F, 0.2F);
        serverLevel.addFreshEntity(orb);
        serverLevel.playSound(null, from.x, from.y, from.z,
                SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.8F, 0.6F);
        return true;
    }

    // ── 技能四（二阶段）：召唤雪魔小弟（无冷却、不限数量） ──
    private boolean summonSnowDemon() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        SnowDemonEntity demon = EntityInit.SNOW_DEMON.get().create(serverLevel);
        if (demon == null) {
            return false;
        }
        Vec3 pos = this.minionSpawnPos(5.0D);
        demon.moveTo(pos.x, pos.y, pos.z, this.getRandom().nextFloat() * 360.0F, 0.0F);
        this.prepareMinion(demon);
        serverLevel.addFreshEntity(demon);
        SynsAPI.synsEntityAttribute(demon);
        return true;
    }

    // ── 技能五（三阶段）：120 格内所有玩家吃闪电 ×5 + 缓慢 I 30 秒 ──
    private boolean castLightning() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        List<Player> targets = this.playersWithin(LIGHTNING_RANGE);
        if (targets.isEmpty()) {
            return false;
        }
        for (Player player : targets) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
            if (bolt != null) {
                bolt.moveTo(player.position());
                // 纯视觉：伤害由下面的 bossHit 统一结算，避免原版闪电再补一刀 + 点火
                bolt.setVisualOnly(true);
                if (player instanceof ServerPlayer serverPlayer) {
                    bolt.setCause(serverPlayer);
                }
                serverLevel.addFreshEntity(bolt);
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, LIGHTNING_SLOW_TICKS, 0));
            this.bossHit(player, LIGHTNING_MULT);
        }
        this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.8F);
        return true;
    }

    // ── 技能六（三阶段）：60 格光圈，3 次 ×3 倍伤害 ──
    private boolean castNova() {
        if (!(this.level() instanceof ServerLevel)) {
            return false;
        }
        this.novaTimer = NOVA_TICKS;
        this.novaWavesDone = 0;
        this.playSound(SoundEvents.WITHER_SHOOT, 2.2F, 0.5F);
        return true;
    }

    /** 光圈扩散的逐 tick 驱动：粒子 + 三波伤害。 */
    private void tickNova() {
        if (this.novaTimer <= 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.novaTimer--;
        int elapsed = NOVA_TICKS - this.novaTimer;

        // 伤害波：把 2 秒均分成 3 份，到点结算一次
        int step = NOVA_TICKS / NOVA_WAVES;
        if (this.novaWavesDone < NOVA_WAVES && elapsed >= (this.novaWavesDone + 1) * step) {
            this.novaWavesDone++;
            this.novaWave(serverLevel);
        }

        // 光圈粒子：每 3 tick 画一圈，半径 0 → 60
        if (elapsed % 3 == 0) {
            double radius = Math.max(0.6D, NOVA_RANGE * (elapsed / (double) NOVA_TICKS));
            int points = (int) Math.min(100L, Math.max(8L, Math.round(2.0D * Math.PI * radius / 1.6D)));
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2.0D * i / points;
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        this.getX() + Math.cos(angle) * radius,
                        this.getY() + 0.35D,
                        this.getZ() + Math.sin(angle) * radius,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private void novaWave(ServerLevel serverLevel) {
        for (Player player : this.playersWithin(NOVA_RANGE)) {
            this.bossHit(player, NOVA_MULT);
            Vec3 dir = player.position().subtract(this.position());
            if (dir.lengthSqr() > 1.0E-4D) {
                dir = dir.normalize();
                player.push(dir.x * 0.9D, 0.35D, dir.z * 0.9D);
                player.hurtMarked = true;
            }
        }
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                this.getX(), this.getY() + this.getBbHeight() * 0.4D, this.getZ(),
                3, 2.0D, 0.6D, 2.0D, 0.05D);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.6F);
    }

    // ==================================================================================
    //  小工具
    // ==================================================================================

    /** 附近范围内距离最近的玩家（跳过旁观者）。 */
    private Player nearestPlayer(double range) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Player best = null;
        double bestSqr = range * range;
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(range))) {
            if (player.isSpectator()) {
                continue;
            }
            double dist = this.distanceToSqr(player);
            if (dist <= bestSqr) {
                bestSqr = dist;
                best = player;
            }
        }
        return best;
    }

    /** 范围内所有玩家（跳过旁观者）。 */
    private List<Player> playersWithin(double range) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return List.of();
        }
        double rangeSqr = range * range;
        return serverLevel.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(range),
                player -> !player.isSpectator() && this.distanceToSqr(player) <= rangeSqr);
    }

    /** 小弟出生点：自身周围随机方向 {@code radius} 格。 */
    private Vec3 minionSpawnPos(double radius) {
        double angle = this.getRandom().nextDouble() * Math.PI * 2.0D;
        double dist = radius * (0.6D + this.getRandom().nextDouble() * 0.4D);
        return new Vec3(this.getX() + Math.cos(angle) * dist, this.getY(), this.getZ() + Math.sin(angle) * dist);
    }

    /**
     * 给小弟上属性 + 打标记。
     *
     * <p>程序化召唤<b>不走</b> {@code MobSpawnEvent.FinalizeSpawn}，所以年限 / 属性不会自动初始化
     * （默认只有 20 血）。这里照 {@code TowerSpawnerEngine} 的做法手动
     * {@code initNianxian} 再把最大生命同步进原版属性。</p>
     *
     * <p>年限取雪帝的 <b>1/10</b>（下限 1000 年）：小弟不至于和本体一样硬，但也不是纸糊的。</p>
     */
    private void prepareMinion(Mob mob) {
        long bossYears = this.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.getNianxian()).orElse(0L);
        long years = Math.max(1000L, bossYears / 10L);
        mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            cap.initNianxian(years);
            AttributeInstance healthAttr = mob.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttr != null) {
                float maxHealth = cap.getMaxshengming();
                healthAttr.setBaseValue(maxHealth);
                mob.setHealth(maxHealth);
            }
        });
        mob.getPersistentData().putBoolean(MINION_KEY, true);
        if (this.getTarget() != null) {
            mob.setTarget(this.getTarget());
        }
    }


    // ==================== 存档 ====================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", this.phase);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.phase = Mth.clamp(tag.getInt("Phase"), 1, MAX_PHASE);
        // 读档时血量会被 capability 重新拉满，转场状态一律复位，避免卡在无敌
        this.transitionTimer = 0;
        this.novaTimer = 0;
        this.novaWavesDone = 0;
    }

    // ==================== BOSS 血条：与玩家可见性绑定 ====================

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    // 注意：这里**故意不**覆盖 setCustomName —— 血条名字要一直保持 BOSS_BAR_KEY，
    // 否则玩家用命名牌改名后客户端的贴图识别会失效。名牌不受影响，仍显示自定义名。

    // ==================== 生成与音效 ====================

    /**
     * 不自然生成。
     *
     * <p>只放行刷怪蛋与 {@code /summon}；自然生成（{@code NATURAL}）与刷怪笼都会被拒绝。
     * 这比只依赖「不注册 SpawnPlacements」更保险 —— 后者在别的 mod 往 biome 里塞刷怪项时会被绕过。</p>
     */
    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return spawnType == MobSpawnType.SPAWN_EGG
                || spawnType == MobSpawnType.COMMAND
                || spawnType == MobSpawnType.MOB_SUMMONED;
    }

    /** 雪帝本身就是极寒生物，不会被细雪冻伤。 */
    @Override
    public boolean canFreeze() {
        return false;
    }

    /**
     * 死亡时清掉自己召唤的小弟。
     *
     * <p>技能是<b>无冷却、不限数量</b>的，不清理的话一场下来满地图都是冰晶和雪魔。
     * 只清带 {@link #MINION_KEY} 标记、且在 64 格内的（打上标记的只有它自己召的）。</p>
     */
    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            for (Mob minion : serverLevel.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(64.0D),
                    mob -> mob.getPersistentData().getBoolean(MINION_KEY))) {
                minion.discard();
            }
        }
        super.die(source);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PLAYER_HURT_FREEZE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT_FREEZE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.POWDER_SNOW_STEP, 0.15F, 1.0F);
    }

    @Override
    protected float getSoundVolume() {
        return 1.0F;
    }
}

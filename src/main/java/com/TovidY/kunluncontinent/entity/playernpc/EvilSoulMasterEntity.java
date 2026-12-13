package com.TovidY.kunluncontinent.entity.playernpc;

import com.TovidY.kunluncontinent.network.NetworkHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

/**
 * <b>邪魂师</b> —— {@link PlayerNpcEntity} 的敌对分支。
 *
 * <p>与普通 NPC（{@code kunluncontinent:player_npc}）的区别只有三点，其余
 * （等级/魂环/魂骨生成、属性汇总、魂技释放、死亡掉落判定）全部继承父类：</p>
 * <ol>
 *   <li><b>主动攻击玩家</b>：目标选择器是<b>无条件</b>的最近玩家（普通 NPC 只在切磋时才锁定人）；</li>
 *   <li><b>不可对话</b>：右键只给一句 actionBar 提示，交易/切磋/出售界面全都不开；</li>
 *   <li><b>不可加入同盟</b>：{@code FactionAPI#addMob} 里直接拒绝
 *       （皮肤同名普通 NPC 仍可结盟，只有这个实体类型被拒）。</li>
 * </ol>
 *
 * <p>⚠️ 切磋机制继承自父类但<b>永远不会触发</b> —— 唯一入口是对话菜单，
 * 而本类不开对话。</p>
 */
public class EvilSoulMasterEntity extends PlayerNpcEntity {

    public EvilSoulMasterEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    // ==================== 与普通 NPC 的三点区别 ====================

    /**
     * 目标选择器换成<b>无条件</b>攻击最近玩家（父类只有「切磋中」才允许锁定人）。
     * 其余普通目标（游走/闲看/魂技）保持父类注册。
     */
    @Override
    protected void registerGoals() {
        // 与父类相同的行为目标
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtDialogPlayerGoal(this));
        this.goalSelector.addGoal(2, new NpcSoulSkillGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // 🚨 敌对分支：主动攻击 16 格内玩家（父类的同类目标是「切磋条件」门控的）
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        // 🚨 也主动攻击普通 NPC；selector 挡掉同类邪魂师 —— 只猎杀「正常 NPC」
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, PlayerNpcEntity.class, 10,
                true, false, target -> !(target instanceof EvilSoulMasterEntity)));
        // 🚨 主动猎杀村民 / 流浪商人（它们不会反击，纯猎物）
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
    }

    /**
     * 不可对话：右键完全无反应（父类 {@code mobInteract} 会打开对话屏 ——
     * 交易/切磋/出售都在里面，必须拦掉；不给提示语，就是「理都不理你」）。
     */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /** 固定名号「邪魂师」（不随皮肤表走；以后换皮肤也不改名）。 */
    @Override
    public Component getName() {
        return Component.literal("邪魂师");
    }

    // ==================== 与普通 NPC 保持一致的部分 ====================

    /**
     * 等级 / 魂环 / 魂骨 / 属性汇总全部沿用父类（对 {@code soulCapability} 的整套初始化）。
     * 只是皮肤固定为本分支专用的第一张（{@code textures/entity/evil_npc/skin_0.png}），
     * 不从普通 NPC 的皮肤表里随机。
     */
    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData spawnData, net.minecraft.nbt.CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setSkinIndex(0);   // 邪魂师专用皮肤（渲染器按类型分支，不读普通皮肤表）
        return data;
    }

    /**
     * 敌对生物生成规则：地面可站 + 非和平难度。
     *
     * <p>照 {@code Monster#checkMonsterSpawnRules} 的口径拦掉和平难度 ——
     * 主动攻击玩家的生物不该出现在和平世界。
     * （⚠️ 方法名不能与父类 {@code checkSpawnRules} 相同：泛型参数 erasure 后
     * 两个 static 方法签名冲突，Java 不允许。）
     * </p>
     */
    public static boolean checkEvilSpawnRules(EntityType<EvilSoulMasterEntity> type, ServerLevelAccessor level,
                                              MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && level.getBlockState(pos.below()).isValidSpawn(level, pos.below(), type);
    }

    /**
     * 服务端时间步进：只保留父类的 dialogPlayer 清理逻辑是多余的（本类永远没有 dialogPlayer），
     * 所以什么都不用做；{@code super.aiStep()} 里的切磋分支同样不会触发。
     */
    @Override
    public void aiStep() {
        super.aiStep();
    }

    /** 存档兼容：读档时父类会从 NBT 恢复 SkinIndex，本类固定 0 即可（没有多皮肤可换）。 */
    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setSkinIndex(0);
    }
}

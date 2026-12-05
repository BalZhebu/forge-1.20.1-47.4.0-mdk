package com.TovidY.kunluncontinent.tower.skill;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Random;

/**
 * 把挑战塔的词条系统搬到<b>世界上自然生成的敌对生物</b>身上。
 *
 * <h3>规则</h3>
 * <ul>
 *   <li><b>触发概率</b>：按生物年限，从百年 0.5% 对数增长到百万年（及以上）5%；</li>
 *   <li><b>词条数量</b>：万年以内 1~3 个，万年以上 2~6 个；</li>
 *   <li><b>词条等级</b>：一律 1 级（{@code TowerSkillPool.applySkills} 里随机词条恒为 1 级）；</li>
 *   <li><b>词条池</b>：传 {@code floor = 9999} 让所有「随层解锁」的词条都进随机池，
 *       不然世界生物只能抽到 {@code getMinFloor() == 0} 的寥寥几条；</li>
 *   <li><b>带有词条的生物</b>掉落时：魂骨概率 +1 个百分点，内丹权重上移且数量 +1~4。</li>
 * </ul>
 *
 * <p>塔怪不会被重复处理：它们带着 {@code TowerSpawned} 标记，在入口直接跳过。</p>
 */
@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorldMobSkills {

    /** 最低年限（百年）才有机会。 */
    public static final long MIN_NIANXIAN = 100L;
    /** 达到这个年限就吃满概率。 */
    public static final long MAX_NIANXIAN = 1_000_000L;

    public static final float MIN_CHANCE = 0.008f;
    public static final float MAX_CHANCE = 0.1f;

    /** 全词条池的假层数：让所有 getMinFloor 限制都失效。 */
    private static final int ALL_FLOORS_OPEN = 9999;

    private static final String INJECTED_FLAG = "KunlunWorldSkill";
    private static final Random RANDOM = new Random();

    private WorldMobSkills() {
    }

    // ==================== 概率 / 数量 ====================

    /**
     * 按年限算触发概率（0.5% → 5%，对数映射）。
     *
     * <p>百年 = 0.5%，千年 ≈ 1.6%，万年 ≈ 2.7%，十万年 ≈ 3.9%，百万年及以上 = 5%。</p>
     */
    public static float chanceFor(long nianxian) {
        if (nianxian < MIN_NIANXIAN) {
            return 0f;
        }
        double t = Math.log10((double) nianxian / MIN_NIANXIAN)
                / Math.log10((double) MAX_NIANXIAN / MIN_NIANXIAN);
        t = Math.max(0.0, Math.min(1.0, t));
        return (float) (MIN_CHANCE + t * (MAX_CHANCE - MIN_CHANCE));
    }

    /** 按年限算词条数量：万年以内 1~3，万年以上 2~6。 */
    public static int skillCountFor(long nianxian) {
        if (nianxian >= 10_000L) {
            return 2 + RANDOM.nextInt(5);   // 2~6
        }
        return 1 + RANDOM.nextInt(3);       // 1~3
    }

    /** 这只生物身上是否已经有词条（看 persistentData 里的 Skill_*_Level）。 */
    public static boolean hasSkills(LivingEntity entity) {
        for (String key : entity.getPersistentData().getAllKeys()) {
            if (key.startsWith("Skill_") && key.endsWith("_Level")) {
                return true;
            }
        }
        return false;
    }

    // ==================== 生成时注入 ====================

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        // 只给敌对生物；玩家、动物、村民都不算
        if (!(mob instanceof Enemy)) {
            return;
        }
        // 塔怪自己有一套按层等级的词条，别重复处理
        if (mob.getPersistentData().getBoolean("TowerSpawned")) {
            return;
        }
        if (mob.getPersistentData().getBoolean(INJECTED_FLAG) || hasSkills(mob)) {
            return;
        }

        long nianxian = mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                .map(MobAttributeCapability::getNianxian)
                .orElse(0L);

        float chance = chanceFor(nianxian);
        if (chance <= 0f || RANDOM.nextFloat() >= chance) {
            return;
        }

        int count = skillCountFor(nianxian);
        applyCustom(mob, List.of(), count, 1);
        mob.getPersistentData().putBoolean(INJECTED_FLAG, true);
    }

    // ==================== 自定义入口 ====================

    /**
     * 给指定生物挂词条（<b>测试 / 脚本 / 指令专用</b>）。
     *
     * @param mob         目标生物
     * @param skillNames  强制指定的词条名（可带罗马数字后缀单独调级，如 {@code "狂暴 III"}）；
     *                    传空列表则全部随机
     * @param randomCount 额外随机抽取的数量（随机词条恒为 1 级）
     * @param level       指定词条的默认等级（1~10，仅对没写后缀的词条生效）
     */
    public static void applyCustom(Mob mob, List<String> skillNames, int randomCount, int level) {
        if (mob == null) {
            return;
        }
        TowerSkillPool.applySkills(mob, skillNames == null ? List.of() : skillNames,
                Math.max(0, randomCount), Math.max(1, Math.min(TowerSkillPool.MAX_LEVEL, level)),
                ALL_FLOORS_OPEN);
        mob.getPersistentData().putBoolean(INJECTED_FLAG, true);
    }
}

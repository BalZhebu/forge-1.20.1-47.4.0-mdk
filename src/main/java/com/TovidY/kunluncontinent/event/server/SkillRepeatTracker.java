package com.TovidY.kunluncontinent.event.server;

import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * <b>技能重复释放惩罚</b>（服务端权威，客户端不参与任何判定）。
 *
 * <h3>规则（用户定）</h3>
 * <ul>
 *   <li>窗口 <b>5 分钟</b>（6000 tick），<b>从首次释放算起</b>，过期后下一次释放重新从 1 开始；</li>
 *   <li>同一技能第 n 次释放：精神力 <b>×1.5^(n-1)</b>、冷却 <b>×2^(n-1)</b>；</li>
 *   <li><b>不设上限</b> —— 玩家付不起那点精神力，自然就不敢连点；</li>
 *   <li><b>开关类技能（{@code BaseZhenshenSkill} 及其子类）完全不追踪</b>；</li>
 *   <li>每个技能独立计时（key 用技能类名，跨武魂槽位共享同一份计数）。</li>
 * </ul>
 *
 * <h3>为什么分 peek / commit 两段</h3>
 * <p>{@code CPacketReleaseSkill#tryRelease} 的校验顺序是「先校验精神力 → 再校验冷却 →
 * 吟唱或直接释放」。惩罚倍率在校验时就得算进去（否则会先通过再被扣爆），
 * 但**只有真正释放成功**才该累加计数 —— 冷却中连点、精神力不足的尝试都不能算一次。
 * 所以拆成 {@link #peek}（只读，返回「本次将是第几次」）和 {@link #commit}（写入）。</p>
 *
 * <h3>为什么不用 tick 扫描</h3>
 * <p>整个机制 <b>零 tick 开销</b>：不注册任何 TickEvent，不遍历玩家列表。
 * 计数只在「释放技能」这一瞬间做 O(1) 的 NBT 读写；窗口过期靠「下次释放时对比时间戳」，
 * 不需要后台清理任务。</p>
 */
public final class SkillRepeatTracker {

    /** 惩罚窗口上限：5 分钟。 */
    public static final long WINDOW_TICKS = 6_000L;

    /**
     * 等级决定的<b>免罚次数</b>：前 N 次连续释放同一技能完全正常（不扣额外精神、不拉长冷却），
     * 第 N+1 次开始才算「惩罚第 1 档」。
     *
     * <table>
     *   <tr><th>玩家等级</th><th>免罚次数</th></tr>
     *   <tr><td>&lt; 30</td><td>4</td></tr>
     *   <tr><td>30 ~ 60</td><td>3</td></tr>
     *   <tr><td>&ge; 61</td><td>2</td></tr>
     * </table>
     *
     * <p>前期给生存空间：低等级玩家连放 4 次才吃惩罚，高等级压到 2 次。</p>
     */
    public static int freeTimes(Player player) {
        if (!(player instanceof ServerPlayer sp)) {
            return 2;
        }
        int lv = sp.getCapability(com.TovidY.kunluncontinent.capability.playerattributes
                .PlayerAttributeCapabilityProvider.CAPABILITY).map(c -> c.getDengji()).orElse(0);
        if (lv < 30) {
            return 4;
        }
        if (lv <= 60) {
            return 3;
        }
        return 2;
    }

    /**
     * 第 {@code count} 次释放对应的<b>惩罚档位</b>：{@code count - freeTimes}。
     * {@code <= 0} 表示还没进入惩罚（前 N 次免费）。
     */
    public static int penaltyStep(int count, int freeTimes) {
        return Math.max(0, count - freeTimes);
    }

    /**
     * 第 count 次释放之后，本次惩罚窗口多长（单位 tick）。
     *
     * <p><b>动态窗口</b>：第 1 次释放后 1 分钟、第 2 次后 2 分钟…… 每次重复都往上加，
     * 第 5 次起封顶 5 分钟。也就是说「第 n 次释放后」要在 <b>min(5, n) 分钟</b>内再放才算连发。</p>
     *
     * <pre>
     *   count=1 → 1 分钟   (首次释放，给他 1 分钟的反悔窗口)
     *   count=2 → 2 分钟
     *   count=3 → 3 分钟
     *   count=4 → 4 分钟
     *   count>=5 → 5 分钟  (封顶)
     * </pre>
     */
    /**
     * 第 count 次释放后的动态窗口：按<b>总次数</b>算（不是惩罚档位）。
     *
     * <p>1 次 → 1 分钟、2 次 → 2 分钟、… 5 次起 5 分钟封顶。免罚期内也要有窗口 ——
     * 否则"前 4 次免费"会用总次数=0 的窗口把每次释放都判成过期。</p>
     */
    public static long windowFor(int count) {
        int minutes = Math.max(1, Math.min(5, count));
        return minutes * 1_200L;   // 1 分钟 = 1200 tick
    }

    private static final String KEY_FIRST = "SkillRepFirst_";
    private static final String KEY_COUNT = "SkillRepCount_";

    private SkillRepeatTracker() {
    }

    /**
     * 这个技能是否参与重复惩罚。
     *
     * <p>开关型（武魂真身 BaseZhenshenSkill）不追踪 —— 它们是"按一下开、再按一下关"，
     * 不存在连点刷伤害的问题，惩罚开关技能只会让玩家关不掉。</p>
     */
    public static boolean isTracked(BaseSkillItem skill) {
        return skill != null
                && !(skill instanceof com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BaseZhenshenSkill);
    }

    /** 计数 key：技能类名。同一技能装在不同武魂槽位共享同一份计数。 */
    private static String keyOf(BaseSkillItem skill) {
        return skill.getClass().getName();
    }

    private static long now(ServerPlayer player) {
        return player.level().getGameTime();
    }

    // ==================== 读 / 写 ====================

    /**
     * 只读：本次释放<b>将是第几次</b>（窗口过期则返回 1）。
     *
     * <p>不写任何数据 —— 校验阶段调用，校验失败不会污染计数。</p>
     */
    public static int peek(ServerPlayer player, BaseSkillItem skill) {
        if (!isTracked(skill)) {
            return 1;
        }
        CompoundTag data = player.getPersistentData();
        String key = keyOf(skill);
        long first = data.getLong(KEY_FIRST + key);
        int count = data.getInt(KEY_COUNT + key);
        if (count <= 0 || now(player) - first > windowFor(count)) {
            return 1;   // 窗口过期 / 从未释放
        }
        return count + 1;
    }

    /**
     * 正式累加一次（<b>只在确认释放成功后调用</b>）。
     */
    public static void commit(ServerPlayer player, BaseSkillItem skill) {
        if (!isTracked(skill)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        String key = keyOf(skill);
        long t = now(player);
        long first = data.getLong(KEY_FIRST + key);
        int count = data.getInt(KEY_COUNT + key);
        if (count <= 0 || t - first > windowFor(count)) {
            // 新窗口（首次 / 过期）
            data.putLong(KEY_FIRST + key, t);
            data.putInt(KEY_COUNT + key, 1);
        } else {
            data.putInt(KEY_COUNT + key, count + 1);
        }
    }

    /**
     * 回滚一次已经 {@link #commit} 过的记录（{@code handleRelease} 最终返回 false 时用）。
     *
     * <p>commit 被提前到「校验全部通过、真正调用释放之前」—— 因为瞬发技能在
     * {@code handleRelease} 内部就扣精神力，那时如果还没 commit，扣费侧会读到上一次的计数，
     * 惩罚就会晚一档。但提前 commit 后如果释放失败（比如 {@code handleRelease} 返回 false），
     * 这次没真正放出来，不该算进惩罚里 → 用这个方法撤回。</p>
     */
    public static void rollback(ServerPlayer player, BaseSkillItem skill) {
        if (!isTracked(skill)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        String key = keyOf(skill);
        int count = data.getInt(KEY_COUNT + key);
        if (count <= 1) {
            data.remove(KEY_COUNT + key);
            data.remove(KEY_FIRST + key);
        } else {
            data.putInt(KEY_COUNT + key, count - 1);
        }
    }

    /**
     * 已记录到第几次（{@link #commit} 之后的实际次数），供扣费侧读取。
     * 窗口过期返回 0（等同"不惩罚"）。
     */
    public static int recordedCount(Player player, BaseSkillItem skill) {
        if (!isTracked(skill)) {
            return 0;
        }
        CompoundTag data = player.getPersistentData();
        String key = keyOf(skill);
        long first = data.getLong(KEY_FIRST + key);
        int count = data.getInt(KEY_COUNT + key);
        if (count <= 0 || player.level().getGameTime() - first
                > windowFor(count)) {
            return 0;
        }
        return count;
    }

    // ==================== 倍率 ====================

    /**
     * 精神力倍率：前 freeTimes 次 ×1，第 (freeTimes+k) 次 ×1.5^k。
     *
     * <p>{@code count} 是「第几次释放」，{@code freeTimes} 是免罚次数。
     * 注意：免罚段内返回 1.0（不是 count 本身），这才是"连续释放两个都正常"。</p>
     */
    public static float costMultiplier(int count, int freeTimes) {
        int step = penaltyStep(count, freeTimes);
        if (step <= 0) {
            return 1.0f;
        }
        return (float) Math.pow(1.5D, step);
    }

    /**
     * 第 n 次释放的冷却倍率：2^(n-1)。
     *
     * <p>用 {@code long} 相乘再夹到 {@code Integer.MAX_VALUE / 2} —— 指数增长很快
     * （第 32 次就是 2^31），直接 int 相乘会溢出成负数，让冷却反而变短。</p>
     */
    public static int applyCooldown(int baseCooldownTicks, int count, int freeTimes) {
        if (baseCooldownTicks <= 0) {
            return baseCooldownTicks;
        }
        int step = penaltyStep(count, freeTimes);
        if (step <= 0) {
            return baseCooldownTicks;
        }
        double mult = Math.pow(2.0D, step);
        long total = (long) ((double) baseCooldownTicks * mult);
        return (int) Math.min(Integer.MAX_VALUE / 2L, total);
    }

    /** 扣费侧：按已记录的释放次数得到精神力倍率（配合 {@link #recordedCount}）。 */
    public static float costMultiplierFor(Player player, BaseSkillItem skill) {
        return costMultiplier(recordedCount(player, skill), freeTimes(player));
    }
}

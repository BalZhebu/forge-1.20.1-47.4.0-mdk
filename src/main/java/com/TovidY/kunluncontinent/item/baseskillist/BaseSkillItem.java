package com.TovidY.kunluncontinent.item.baseskillist;

import com.TovidY.kunluncontinent.capability.ModAttributeAPI;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.List;

public abstract class BaseSkillItem extends Item {

    // ==================================================================================
    //  全局魂技数值 —— 改这两个常量即可对「全部魂技」生效
    // ==================================================================================

    /**
     * 所有魂技统一的冷却时间（tick）。{@code 60} = 3 秒。
     *
     * <p>⚠️ 冷却已经<b>锁定</b>在这里：{@link #getCooldownTicks()} 是 {@code final}，
     * 不要在子类里再覆盖 —— 那不会生效，只会误导后来的人。</p>
     */
    public static final int GLOBAL_COOLDOWN_TICKS = 60;

    /**
     * 精神力消耗的全局倍率。
     *
     * <p>实际消耗 = 各技能的 {@link #getBaseCost()} × 年限系数 × 本倍率。
     * 想整体调贵/调便宜只改这一个数，不用去动 37 个技能类里的基础值
     * （那些值是「设计基准」，保留着方便以后单独回调）。</p>
     */
    public static final float GLOBAL_COST_MULTIPLIER = 2.0f;

    /**
     * 魂技基底里「原版武器攻击」的折算系数。
     *
     * <p>技能伤害 = (点数型攻击力 + 原版 ATTACK_DAMAGE × 本系数) × 技能倍率 × 年限倍率。
     * 系数 {@code 1.0} = 全额并入；想压前期直接调小（0.6~0.8），<b>只改这一个数</b>。</p>
     */
    public static final float WEAPON_DAMAGE_WEIGHT = 1.0f;

    public BaseSkillItem() {
        super(new Item.Properties().stacksTo(1).fireResistant());
    }

    // ==================================================================================
    //  单体魂技锁定释放（V 键准心选中）
    // ==================================================================================

    /**
     * 单体魂技的「锁定选中距离」（格）。
     *
     * <p>客户端按准心方向在此距离内拾取目标（命中框放宽 0.6 格，不需要贴脸），
     * 服务端按同一距离 + 0.5 容差校验。想整体调远/调近只改这一个数。</p>
     */
    public static final float TARGETING_RANGE = 7.0f;

    /**
     * 这个魂技是不是<b>单体</b>魂技（只能作用于一个实体）。
     *
     * <p>返回 {@code true} 后，玩家按 V 键会进入「锁定释放」流程：</p>
     * <ul>
     *   <li>长按：准心对准的生物（{@link #TARGETING_RANGE} 格内）出现发光边框，
     *       松开 V 释放，技能直接命中那个生物；</li>
     *   <li>点按：立刻选中准心所指的生物释放。</li>
     * </ul>
     *
     * <p>服务端拿到目标后走 {@link #executeEffect(Level, Player, float, float, LivingEntity)}
     * 五参重载 —— 单体技能在那里<b>直接命中指定目标</b>，不受自身内部扫描范围限制
     * （解决「技能攻击距离短，目标在 7 格内但按玩家自身范围算打不到」的问题）。
     * 目标为 {@code null}（NPC 释放 / 没锁到人）时技能自己兜底扫描，行为与旧版一致。</p>
     */
    /**
     * 这个单体魂技的<b>锁定选中距离</b>（格）。
     *
     * <p>默认 {@link #TARGETING_RANGE}（7 格）。个别超远距离单体技（蓝银霸皇枪 100 格）
     * 覆盖本方法放大 —— 客户端准心拾取与服务端复验共用这一个值。</p>
     */
    public float getTargetingRange() {
        return TARGETING_RANGE;
    }

    public boolean isSingleTarget() {
        return false;
    }

    public abstract float getBaseCost();
    public abstract float getDamageMultiplier();
    public abstract int getCastTime();

    /**
     * 魂技冷却（tick）。
     *
     * <p>默认锁定为 {@link #GLOBAL_COOLDOWN_TICKS}（3 秒），<b>常规魂技不要动本方法</b>。
     * 只有「特殊魂技」（见 {@code com.TovidY.kunluncontinent.special} 包）才通过
     * {@link #getSpecialCooldownTicks()} 开口子 —— 这样「全局锁定」这条约定仍然守得住，
     * 又不必为个别娱乐技能把 37 个技能类全改一遍。</p>
     */
    public final int getCooldownTicks() {
        int special = getSpecialCooldownTicks();
        return special > 0 ? special : GLOBAL_COOLDOWN_TICKS;
    }

    /**
     * 「特殊魂技」的冷却覆盖点。
     *
     * <p>默认 {@code -1} = 不覆盖，用全局 3 秒锁定；返回 {@code > 0} 时以它为准。</p>
     */
    protected int getSpecialCooldownTicks() {
        return -1;
    }

    /**
     * 技能实际要扣的精神力。
     *
     * <p><b>所有消耗计算都必须走这里</b> —— 前置校验、扣费、tooltip 三处共用同一份公式，
     * 避免出现「tooltip 显示 1100 实际只扣 550」这类不一致。加全局倍率也只改这一处。</p>
     *
     * @param costMultiplier 年限系数，取自 {@link #getCostMultiplier(int)}
     */
    public final float getFinalCost(float costMultiplier) {
        float fixed = getSpecialFixedCost();
        return fixed >= 0.0F ? fixed : getBaseCost() * costMultiplier * GLOBAL_COST_MULTIPLIER;
    }

    /**
     * 带<b>技能调参</b>的实际消耗（玩家侧所有地方都必须走这个重载）。
     *
     * <p>= {@link #getFinalCost(float)} × {@link SkillTuning#costFactor(Player, BaseSkillItem)}。
     * 调参系数由「伤害倍率」和「范围倍率」各自的
     * {@link SkillTuning#manaFactor(float)} <b>相乘</b>得到：
     * 调低略便宜，调高按四次方暴涨（3 倍 = 81 倍消耗）。</p>
     *
     * <p>特殊固定消耗（{@link #getSpecialFixedCost()}）不吃调参 —— 那些是娱乐技能，
     * 本来就不在「技能编辑」里开放。</p>
     */
    public final float getFinalCost(Player player, float costMultiplier) {
        float base = getFinalCost(costMultiplier);
        if (player == null || getSpecialFixedCost() >= 0.0F) {
            return base;
        }
        float cost = base * SkillTuning.costFactor(player, this);
        // 七宝琉璃塔·七宝真身：所有魂技的精神力消耗 −30%（含七宝自己的其它技能）。
        // 放在 tooltip / 前置校验 / 实扣共用的这条链路里，三处天然一致。
        if (com.TovidY.kunluncontinent.item.baseskillist.zhenshen.ZhenshenState.isQibaoliuliZhenshen(player)) {
            cost *= 0.70f;
        }
        return cost;
    }

    /**
     * 「特殊魂技」的消耗覆盖点。
     *
     * <p>默认 {@code -1} = 不覆盖，走「基础值 × 年限系数 × 全局倍率」；
     * 返回 {@code >= 0} 时直接当作最终消耗（既不吃年限系数，也不吃全局倍率）。</p>
     */
    protected float getSpecialFixedCost() {
        return -1.0F;
    }

    /**
     * 这个技能的消耗是否吃「技能编辑」的倍率惩罚。
     *
     * <p>{@code false} = 固定消耗的娱乐类技能，面板里就不该按倍率去预览精神力，
     * 否则会显示一个实际上不会被扣掉的数字。</p>
     */
    public final boolean isCostTunable() {
        return getSpecialFixedCost() < 0.0F;
    }

    /**
     * 诊断：把一次技能释放的伤害链路逐项打印出来。
     *
     * <p>用于定位「技能伤害远低于普攻」这类问题 —— 光看代码算不出偏差在哪一环，
     * 直接把 {@code gongji} / 武器攻击 / 基底 / 技能倍率 / 年限倍率 / 最终值 打出来最快。</p>
     */
    public void debugDamage(Player player, long nianxian) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer sp)) {
            return;
        }
        float gongji = com.TovidY.kunluncontinent.capability.ModAttributeAPI.getGongji(player);
        float weapon = (float) player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        float base = getSkillBaseDamage(player);
        float dmgMul = getDamageMultiplier();
        float powerMul = getPowerMultiplier(nianxian);
        float finalDamage = base * dmgMul * powerMul;

        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal("§6===== 技能伤害诊断 ====="));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7技能: §f" + getName(net.minecraft.world.item.ItemStack.EMPTY).getString()));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7魂环年限: §f" + String.format("%,d", nianxian)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7gongji(自定义属性): §e" + String.format("%.1f", gongji)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7ATTACK_DAMAGE(原版): §e" + String.format("%.1f", weapon)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7技能基底 getSkillBaseDamage: §b" + String.format("%.1f", base)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7技能倍率 getDamageMultiplier: §a×" + String.format("%.2f", dmgMul)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§7年限倍率 getPowerMultiplier: §a×" + String.format("%.2f", powerMul)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§6最终伤害(未过防御): §c" + String.format("%.1f", finalDamage)));
        sp.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§8（实际扣血还要 × 目标防御系数 / 暴击 / 词条减伤等）"));
    }

    /**
     * ⚠️ <b>旧接口，别再重写它</b> —— 释放链（{@code handleRelease} / 吟唱结算 / NPC 释放）
     * 全部只调 {@link #executeEffect(Level, Player, float, float)}，重写三参版本
     * <b>永远不会被执行</b>。
     *
     * <p>历史上 {@code SkillPanshijuyuan1}、{@code SkillLeijinhu1} 就是踩了这个坑：
     * 技能能放出去、精神力照扣，但伤害/特效/减速全无 —— 因为调用的是四参空实现。
     * 两个技能已改成四参，这里保留三参只做兼容调用。</p>
     */
    public void executeEffect(Level level, Player player, float powerMultiplier) {
        if (!level.isClientSide) {
            float finalDamage = getSkillBaseDamage(player) * getDamageMultiplier() * powerMultiplier
                    * SkillTuning.damageScale(player, this);

            this.executeEffect(level, player, powerMultiplier, finalDamage);
        }
    }

    /**
     * <b>魂技伤害的基底</b> —— 所有「按攻击力算伤害」的魂技都必须从这里取，不要各自写
     * {@code ModAttributeAPI.getGongji(player)}。
     *
     * <p><b>为什么要加原版武器攻击：</b>{@link ModAttributeAPI#getGongji} 只聚合
     * 「自定义剑的 {@code gongji} 属性 + 加点 + 武魂 + 魂骨 + 永久属性」，<b>不含</b>
     * 原版 {@code ATTACK_DAMAGE}（空手 1 / 铁剑 6 / 下界合金 7 / 锋利附魔）。
     * 而普攻的伤害是 {@code (gongji + 原版伤害)} —— 于是魂技先天少了普攻的那块基底：</p>
     * <ul>
     *   <li>前期 {@code gongji} 只有 1~2.5（初始 1.0，强攻满 99 点也才 2.485），
     *       魂技只有普攻的 60%~90%，还额外吃 3 秒冷却与精神力消耗 —— 玩家反馈的
     *       「技能打不死怪」就出在这里；</li>
     *   <li>后期 {@code gongji} 上万后，补的这几点武器伤害可以忽略，不影响魂骨期的平衡。</li>
     * </ul>
     *
     * <p>按 {@link #WEAPON_DAMAGE_WEIGHT} 折算，想让前期弱一点就调小那个常量。</p>
     */
    public static float getSkillBaseDamage(Player player) {
        float gongji = ModAttributeAPI.getGongji(player);
        if (player == null) {
            return gongji;
        }
        float weapon = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (!Float.isFinite(weapon) || weapon < 0.0F) {
            weapon = 0.0F;
        }
        return gongji + weapon * WEAPON_DAMAGE_WEIGHT;
    }

    /**
     * NPC 释放技能专属入口（利用 FakePlayer 完美兼容现有 27 个技能类）
     */
    public void executeEffectForNpc(ServerLevel serverLevel, PlayerNpcEntity npc, float powerMultiplier, float finalDamage) {
        var fakePlayer = FakePlayerFactory.getMinecraft(serverLevel);
        // ⚠️ FakePlayer 的默认名字是 "[Minecraft]"，技能击杀玩家时死亡消息会显示
        //    「Dev被[Minecraft]用[七杀剑]杀死了」。挂上 NPC 自己的名字就不会了
        //    （Entity#getDisplayName 优先读 CustomName）。
        fakePlayer.setCustomName(npc.getName());
        fakePlayer.setCustomNameVisible(false);
        fakePlayer.setPos(npc.getX(), npc.getY(), npc.getZ());
        fakePlayer.setXRot(npc.getXRot());
        fakePlayer.setYRot(npc.getYRot());
        var atkAttr = fakePlayer.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.setBaseValue(npc.getAttributeValue(Attributes.ATTACK_DAMAGE));
        }
        // 🚨 把 NPC 的魂师数据（武魂名 / 魂环 / 属性 / 调参）整份同步进假玩家：
        //    FakePlayer 是 Player → attach 了 PlayerAttributeCapability，但那是「全新空实例」——
        //    技能内部凡是读「施法者 capability」的逻辑（武魂真身判断、蓝银缠绕的武魂名、
        //    SkillTuning 调参等）拿到空数据就会走空分支甚至提前 return，
        //    观感就是「NPC 放了技能但什么都没发生」。
        fakePlayer.getCapability(com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider.CAPABILITY)
                .ifPresent(fakeCap -> fakeCap.deserializeNBT(npc.getSoulCapability().serializeNBT()));
        this.executeEffect(serverLevel, fakePlayer, powerMultiplier, finalDamage);
    }

    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage) {

    }

    /**
     * 带<b>锁定目标</b>的释放入口（单体魂技走这里）。
     *
     * <p>默认实现忽略目标、直接回落到四参版本 —— 所以普通（非单体）技能
     * 不需要关心这个方法。单体技能覆盖它：目标非空时直接结算那个目标，
     * <b>不要</b>再按玩家自身范围扫描（否则目标离得稍远就打不到）。</p>
     *
     * @param designatedTarget 锁定目标。{@code null} = 没锁到人（NPC 释放 /
     *                         客户端没选中），技能自行兜底
     */
    public void executeEffect(Level level, Player player, float powerMultiplier, float finalDamage,
                              LivingEntity designatedTarget) {
        this.executeEffect(level, player, powerMultiplier, finalDamage);
    }

    public String getDescriptionKey() {
        return this.getDescriptionId() + ".description";
    }

    public Component getDynamicDescription(float costMultiplier) {
        float finalCost = getFinalCost(costMultiplier);
        return Component.translatable(getDescriptionKey(), String.format("%.1f", finalCost));
    }

    /** 带调参的消耗描述（面板 tooltip 用；客户端也能算，因为调参数据随属性包同步）。 */
    public Component getDynamicDescription(Player player, float costMultiplier) {
        float finalCost = getFinalCost(player, costMultiplier);
        return Component.translatable(getDescriptionKey(), String.format("%.1f", finalCost));
    }

    public float getPowerMultiplier(long nianxian) {
        if (nianxian >= 100000000) return 50.0f;
        if (nianxian >= 10000000) return 25.0f;
        if (nianxian >= 1000000) return 15.0f;
        if (nianxian >= 100000) return 8.0f;
        if (nianxian >= 10000) return 4.0f;
        if (nianxian >= 1000) return 2.5f;
        if (nianxian >= 100) return 1.5f;
        return 1.0f;
    }

    public float getCostMultiplier(int nianxian) {
        if (nianxian <= 100) return 1.0f;
        float costFactor = (float) (1.0 + Math.log10(nianxian / 10.0) * 0.4);
        return Math.min(3.5f, costFactor);
    }

    public void applyPenalty(Player player, float costMultiplier) {
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            // 重复释放惩罚：按「已经 commit 过的次数」放大精神力消耗（1.5^(n-1)）
            float repeatMul = com.TovidY.kunluncontinent.event.server.SkillRepeatTracker
                    .costMultiplierFor(player, this);
            float finalCost = getFinalCost(player, costMultiplier) * repeatMul;
            cap.setJingshenli(Math.max(0, cap.getJingshenli() - finalCost));
        });
    }

    /**
     * 释放前是否要校验并<b>一次性</b>扣除 {@code getBaseCost() × 年限系数}。
     *
     * <p>开关型技能（武魂真身，见 {@code BaseZhenshenSkill}）返回 {@code false}：
     * 它们的成本体现在「开启期间每 20 tick 扣 10 倍武魂维持费」，
     * 而不是释放瞬间扣一次。所以 {@code CPacketReleaseSkill} 会跳过
     * 「精神力是否够一次消耗」的前置校验。</p>
     */
    public boolean hasUpfrontCost() {
        return true;
    }

    /**
     * 开关型技能的「已开启时再按 = 关闭」机会。
     *
     * <p>调用点在 {@code CPacketReleaseSkill} 里、<b>所有校验之前</b> ——
     * 因为开启后立刻处于冷却中，若走正常流程关闭会被冷却拦住。</p>
     *
     * @return {@code true} 表示本次释放已被消费（只做了关闭），调用方应立刻结束，
     *         既不再做精神力校验，也不刷新冷却时间戳
     */
    public boolean tryToggleOff(ServerPlayer player) {
        return false;
    }

    /**
     * 释放这个技能。
     *
     * @return 本次释放是否真的生效。{@code false} 表示没做事
     *         （精神力不足 / 冷却中 / 只是关闭动作），调用方据此决定
     *         要不要刷新冷却时间戳
     */
    /**
     * 释放这个技能。
     *
     * <p>⚠️ <b>本方法是"无锁定目标"的唯一实现</b>，子类（尤其是开关型真身
     * {@code BaseZhenshenSkill}）重写的都是<b>这个三参版本</b>。
     * 四参版本在没锁目标时回落这里 —— <b>千万不要在这里再回调四参</b>，
     * 两个版本互相委托会无限递归直接 StackOverflow（2026-11-28 踩过：
     * 瞬发的缠绕 / 穿刺表现为"完全放不出来"，异常被包处理层吞掉、无崩溃报告）。</p>
     *
     * @return 本次释放是否真的生效。{@code false} 表示没做事
     *         （精神力不足 / 冷却中 / 只是关闭动作），调用方据此决定
     *         要不要刷新冷却时间戳
     */
    public boolean handleRelease(Level level, Player player, int nianxian) {
        float costMultiplier = getCostMultiplier(nianxian);
        float finalCost = getFinalCost(player, costMultiplier);

        boolean[] cast = {false};
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            if (cap.getJingshenli() >= finalCost && !player.getCooldowns().isOnCooldown(this)) {
                float powerMultiplier = getPowerMultiplier(nianxian);
                float finalDamage = getSkillBaseDamage(player) * getDamageMultiplier() * powerMultiplier
                        * SkillTuning.damageScale(player, this);
                // 范围调参上下文：技能内部所有 inflate(SkillTuning.range(x)) 都靠它
                SkillTuning.push(player, this);
                try {
                    executeEffect(level, player, powerMultiplier, finalDamage);
                } finally {
                    SkillTuning.pop();
                }

                applyPenalty(player, costMultiplier);
                player.getCooldowns().addCooldown(this, getCooldownTicks());
                SynsAPI.synsPlayerAttribute(player);
                cast[0] = true;
            }
        });
        return cast[0];
    }

    /**
     * 带<b>锁定目标</b>的释放（单体魂技锁定释放路径）。
     *
     * <p>⚠️ 没锁目标时必须回落到三参 {@link #handleRelease(Level, Player, int)} ——
     * 那是<b>子类真正重写的那个方法</b>（开关型真身 {@code BaseZhenshenSkill#handleRelease}
     * 是 {@code final} 覆盖的三参版本）。四参版本自己再写一份校验/扣费会把真身的
     * 开/关状态机整个绕过（2026-11-28 实测：第七魂技变成一次性贴 800 tick 增益）。</p>
     */
    public boolean handleRelease(Level level, Player player, int nianxian, LivingEntity designatedTarget) {
        if (designatedTarget == null) {
            return handleRelease(level, player, nianxian);
        }
        float costMultiplier = getCostMultiplier(nianxian);
        float finalCost = getFinalCost(player, costMultiplier);

        boolean[] cast = {false};
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            if (cap.getJingshenli() >= finalCost && !player.getCooldowns().isOnCooldown(this)) {
                float powerMultiplier = getPowerMultiplier(nianxian);
                float finalDamage = getSkillBaseDamage(player) * getDamageMultiplier() * powerMultiplier
                        * SkillTuning.damageScale(player, this);
                SkillTuning.push(player, this);
                try {
                    executeEffect(level, player, powerMultiplier, finalDamage, designatedTarget);
                } finally {
                    SkillTuning.pop();
                }

                applyPenalty(player, costMultiplier);
                player.getCooldowns().addCooldown(this, getCooldownTicks());
                SynsAPI.synsPlayerAttribute(player);
                cast[0] = true;
            }
        });
        return cast[0];
    }

    // ==================================================================================
    //  ⚠️ 魂技伤害的统一入口 —— 务必用这个，不要直接调 target.hurt(...)
    // ==================================================================================

    /**
     * 标记技能伤害的 NBT 键。由 {@link #dealSkillDamage} 写入，
     * {@code CombatEventHandler} 读取它来判断「这次伤害来自魂技、不要再叠加攻击力」。
     *
     * <p>用完立刻 {@link #clearSkillDamageMark} 清除 —— 因为 {@code hurt()} 是<b>同步</b>执行
     * {@code LivingHurtEvent} 的，事件返回后这个标记就必须复原，
     * 否则同一 tick 内的普攻会被误判成魂技伤害。</p>
     */
    public static final String SKILL_DAMAGE_MARK = "KL_SkillDamage";

    /**
     * 造成一次<b>魂技伤害</b>。
     *
     * <p><b>为什么不直接用 {@code target.hurt(source, finalDamage)}</b>：
     * 那样做会让 {@code CombatEventHandler} 把 {@code finalDamage} 当成
     * 「原版算出的武器基础伤害」，执行</p>
     * <pre>{@code baseDamage = (gongji + event.getAmount()) * reductionFactor;}</pre>
     * 于是<b>攻击力被重复加了一次</b>（{@code finalDamage} 里本来就含 gongji），
     * 玩家攻击力越高，技能倍率与年限倍率就相对越弱。</p>
     *
     * @param finalDamage 已算好的伤害（= gongji × 技能倍率 × 年限倍率）
     */
    public static void dealSkillDamage(LivingEntity target, float finalDamage,
                                        net.minecraft.world.damagesource.DamageSource source) {
        if (target == null || finalDamage <= 0.0f) return;
        target.getPersistentData().putBoolean(SKILL_DAMAGE_MARK, true);
        try {
            target.hurt(source, finalDamage);
        } finally {
            // 必须用 finally：hurt 内部若抛异常，标记也要复原，否则目标会一直带着它
            clearSkillDamageMark(target);
        }
    }

    /** 清除魂技伤害标记（供 handler 内部调用；技能侧一般不需要手动调）。 */
    public static void clearSkillDamageMark(LivingEntity target) {
        target.getPersistentData().remove(SKILL_DAMAGE_MARK);
    }

    /** 判断这次伤害是否来自魂技。由 {@code CombatEventHandler} 使用。 */
    public static boolean isSkillDamage(LivingEntity target) {
        return target != null && target.getPersistentData().getBoolean(SKILL_DAMAGE_MARK);
    }
}
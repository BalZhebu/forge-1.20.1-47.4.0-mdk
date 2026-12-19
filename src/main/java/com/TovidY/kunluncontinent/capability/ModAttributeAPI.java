package com.TovidY.kunluncontinent.capability;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.AttributePointSpec;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.item.tool.ModSwordBaseItem;
import com.TovidY.kunluncontinent.potion.ModEffects;
import com.TovidY.kunluncontinent.item.armor.ModArmorBaseItem;
import com.TovidY.kunluncontinent.potion.PotionAttribute;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;

import java.util.Map;

import static com.TovidY.kunluncontinent.capability.hunhuanattributes.HunhuanAttributeHelper.getWuhunBonus;
import static com.TovidY.kunluncontinent.item.armor.ModArmorBaseItem.getLowTaozhuang;

/**
 * 统一属性 API，用于获取任何实体的属性
 * 整合了玩家属性和怪物属性逻辑
 */

public class ModAttributeAPI {

    /**
     * 取"玩家裸值 + 属性点加成"。
     *
     * <p><b>⚠️ 必须夹在裸值上、在其它加成相加之前调用</b>，不能在 getter 结尾对总和乘算 ——
     * 属性点是玩家自身修炼的收益，武魂 / 魂骨 / 装备 / 药水那些加成<b>不该被一起放大</b>。
     * 放到最后等于"开武魂后同样的 99 点收益翻十几倍"，实测 99 级 + 9 枚十万年魂环
     * 攻击力会从 66,123 变成 157,053。</p>
     *
     * <p>非玩家实体（怪物）原样返回，怪物的加点表不存在。</p>
     */
    private static float withPoints(Entity entity, String key, float nakedValue) {
        float value = AttributePointSpec.applyBonusByKey(key, nakedValue, entity);
        // 自创神位：全属性 ×1.8，作用范围是「基础值 + 加点」，不含魂骨/护甲/药水
        if (entity instanceof net.minecraft.world.entity.player.Player p) {
            value *= eggGodScale(p);
        }
        return value;
    }

    /**
     * 自创神位的属性倍率。
     *
     * <p>只在「基础 + 加点」和「魂环加成」两处相乘 —— 魂骨、护甲、药水、永久加成
     * 都<b>不</b>受这 1.8 影响（用户明确要求只要基础+魂环）。</p>
     *
     * <p>判断依据是「已封神 + 神位 id 是 custom」，所以走九考的正常神位不会吃到这个倍率。</p>
     */
    private static float eggGodScale(net.minecraft.world.entity.player.Player player) {
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.isGod()
                        && com.TovidY.kunluncontinent.godclass.egg.EggGodPath.CUSTOM_GOD_ID
                                .equals(cap.getGodName()) ? 1.8f : 1f)
                .orElse(1f);
    }

    /**
     * 手持剑（{@link ModSwordBaseItem}）的自定义属性值。
     *
     * <p><b>单位约定（改武器数值前务必看）：</b></p>
     * <ul>
     *   <li>{@code gongji} —— 点数，并入攻击力；</li>
     *   <li>{@code wuchuan} —— 点数，战斗里是「目标防御 − 穿透」的减防，<b>不是百分比</b>；</li>
     *   <li>{@code xixue} —— 点数，实际吸血率 = {@code x / (x + 100)}；</li>
     *   <li>{@code baojilv} —— 百分点；</li>
     *   <li>{@code baojishanghai} —— 百分点，100 = 1.0 倍。</li>
     * </ul>
     *
     * <p>耐久只剩 1 点时视为失效（与原实现一致）。目前只有玩家会持剑：
     * NPC 走 {@code npcAttr} 提前返回，不会走到这里。</p>
     */
    private static float mainHandSwordAttr(LivingEntity living, String key) {
        ItemStack mainHand = living.getMainHandItem();
        if (mainHand.isEmpty() || !(mainHand.getItem() instanceof ModSwordBaseItem sword)) return 0f;
        if (mainHand.getMaxDamage() - mainHand.getDamageValue() <= 1) return 0f;
        return switch (key) {
            case "gongji" -> sword.getGongji(mainHand);
            case "wuchuan" -> sword.getWuchuan(mainHand);
            case "xixue" -> sword.getXixue(mainHand);
            case "baojilv" -> sword.getBaoji(mainHand);
            case "baojishanghai" -> sword.getBaojiShanghai(mainHand);
            default -> 0f;
        };
    }

    private static float getBoneBonus(Player player, String key) {
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.getBoneOnlyStats().getOrDefault(key, 0f))
                .orElse(0f);
    }

    /**
     * 取"武魂永久基础属性"（关武魂后依然生效的那部分）。
     *
     * <p>与魂骨一样按能力取，NPC 没有这个概念 → 返回 0。</p>
     */
    private static float getPermanentBonus(Player player, String key) {
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.getWuhunPermanentStats().getOrDefault(key, 0f))
                .orElse(0f);
    }

    /**
     * NPC 的属性统一入口。
     *
     * <p><b>为什么 NPC 要单独一条路</b>：{@code PlayerNpcEntity} 继承的是 {@code PathfinderMob}，
     * 所以下面 11 个 getter 的 {@code instanceof Mob} 分支全都会命中它 →
     * 去读 {@link MobAttributeCapability}。但 NPC 的属性其实存在
     * {@code soulCapability}（{@link PlayerAttributeCapability}，和玩家同一个类）里，
     * <b>从不写MobAttributeCapability</b> → 战斗里 NPC 的攻防暴闪全读成 0。</p>
     *
     * <p>所以这里在Mob 分支<b>之前</b>拦一道：命中 NPC 就直接返回
     * 「soulCapability 裸值 + 魂骨加成」，武魂加成走原魂环链路自动生效。</p>
     *
     * @param key裸值 getter（"gongji" / "fangyu" / …）
     * @param boneKey 魂骨加成在 {@code boneOnlyStats} 里的键（一般与 key 相同）
     * @return 命中的话返回 NPC 属性；<b>没命中返回 {@link #NO_NPC}</b> 让调用方继续原逻辑
     */
    private static final float NO_NPC = Float.NaN;

    private static float npcAttr(Entity entity, String key,
                                 java.util.function.Function<PlayerAttributeCapability, Float> rawGetter,
                                 String boneKey) {
        if (!(entity instanceof com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity npc)) {
            return NO_NPC;
        }
        PlayerAttributeCapability soul = npc.getSoulCapability();
        float raw = rawGetter.apply(soul);
        float bone = soul.getBoneOnlyStats().getOrDefault(boneKey, 0f);
        return raw + bone;
    }

    public static float getShengming(Entity entity) {
        float value = 0;
        if (entity instanceof Player player) {
            value += player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getShengming).orElse(0f);
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getShengming).orElse(0f);
        }
        return value;
    }

    /**
     * 取"属性面板上显示的那个数值"。
     *
     * <p>面板（{@code AttributeScreen}）里除了生命之外，用的都是本类下面那些聚合 getter；
     * 而**生命一栏显示的就是 {@code player.getMaxHealth()}** —— 即
     * {@link #getMaxshengming(Entity)} 的结果同步进原版 MAX_HEALTH 之后、
     * 再叠上原版属性修正的最终值。</p>
     *
     * <p>⚠️ 数值类考核（神考）必须用这个方法，**不要**用
     * {@code PlayerAttributeCapability.getMaxshengming()}：
     * 那只是玩家自身的裸值，不含魂环 / 魂骨 / 装备 / 药水等外部加成，
     * 会导致"面板上明明达标了却过不了考核"。</p>
     *
     * @param attrKey 与神考任务里写的属性键一致：maxshengming / gongji / fangyu / ...
     */
    public static float getPanelAttributeValue(Player player, String attrKey) {
        if (player == null || attrKey == null) {
            return 0f;
        }
        // 生命：面板显示的就是 MAX_HEALTH 的最终值（含一切加成）
        if ("maxshengming".equals(attrKey)) {
            return player.getMaxHealth();
        }
        return switch (attrKey) {
            case "gongji" -> getGongji(player);
            case "fangyu" -> getFangyu(player);
            case "baojilv" -> getBaojilv(player);
            case "baojishanghai" -> getBaojishanghai(player);
            case "shengminghuifu" -> getShengminghuifu(player);
            case "xixue" -> getXixue(player);
            case "shanbi" -> getShanbi(player);
            case "mingzhong" -> getMingzhong(player);
            case "wuchuan" -> getWuchuan(player);
            case "kangbao" -> getKangbao(player);
            case "kangdapan" -> getKangdapan(player);
            default -> 0f;
        };
    }

    public static float getMaxshengming(Entity entity) {
        float npc = npcAttr(entity, "maxshengming",
                PlayerAttributeCapability::getMaxshengming, "maxshengming");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            value += withPoints(entity, "maxshengming", player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getMaxshengming).orElse(0f));

            value += (getWuhunBonus(player, MobAttributeCapability::getMaxshengming) * eggGodScale(player));

            value += getBoneBonus(player, "maxshengming");
            value += getPermanentBonus(player, "maxshengming");
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getMaxshengming).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getMaxshengming(livingEntity, entry, value);
                }
            }
            Iterable<ItemStack> armorSlots = livingEntity.getArmorSlots();
            if(armorSlots!=null) {
                Boolean istaozhuang = true;
                for (ItemStack armorSlot : armorSlots) {
                    if (!armorSlot.isEmpty() && armorSlot.getItem() instanceof ModArmorBaseItem shArmorBaseItem && armorSlot.getMaxDamage() - armorSlot.getDamageValue() > 1) {
                        value += shArmorBaseItem.setMaxshengming(armorSlot, value);
                    } else {
                        istaozhuang = false;
                    }
                }
                if (istaozhuang) {
                    ItemStack itemBySlot = getLowTaozhuang(armorSlots);
                    if (!itemBySlot.isEmpty() && itemBySlot.getItem() instanceof ModArmorBaseItem shArmorBaseItem) {
                        value += shArmorBaseItem.setMaxshengmingTaozhuang(itemBySlot, value);
                    }
                }
            }
        }
        return value;

    }

    public static float getGongji(Entity entity) {
        float npc = npcAttr(entity, "gongji",
                PlayerAttributeCapability::getGongji, "gongji");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            // ⚠️ 武器攻击必须并入「加点乘算」的基数：
            //    原实现是先 withPoints(裸基础值)，之后才 += 武器攻击，
            //    于是 99 点强攻（+148.5%）只放大了几十~几百的裸基础，剑上的 +60~1100 一点没吃到。
            float baseGongji = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getGongji).orElse(0f);
            baseGongji += mainHandSwordAttr(player, "gongji");
            value += withPoints(entity, "gongji", baseGongji);

            value += (getWuhunBonus(player, MobAttributeCapability::getGongji) * eggGodScale(player));
            value += getBoneBonus(player, "gongji");
            value += getPermanentBonus(player, "gongji");
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getGongji).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                MobEffect effect = entry.getKey();
                if (effect instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getWugong(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getFangyu(Entity entity) {
        float npc = npcAttr(entity, "fangyu",
                PlayerAttributeCapability::getFangyu, "fangyu");
        if (!Float.isNaN(npc)) return npc;

        if (!(entity instanceof LivingEntity living)) return 0f;

        // 七宝琉璃塔·九宝无敌神光（第九魂技）：神光期间防御力**整体清零**
        // （含魂环/魂骨/护甲），本体攻击增幅按施放瞬间的防御快照结算（见 QibaoInvincibleEffect）。
        if (living.hasEffect(ModEffects.QIBAO_INVINCIBLE.get())) {
            return 0f;
        }

        float baseFangyu = 0f;

        if (living instanceof Player player) {
            baseFangyu = withPoints(living, "fangyu", player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getFangyu)
                    .orElse(0f));

            baseFangyu += (getWuhunBonus(player, MobAttributeCapability::getFangyu) * eggGodScale(player));
            baseFangyu += getBoneBonus(player, "fangyu");
            baseFangyu += getPermanentBonus(player, "fangyu");

        } else if (living instanceof Mob mob) {
            baseFangyu = mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getFangyu)
                    .orElse(0f);
        }

        if (living.hasEffect(ModEffects.ARMOR_PIERCING.get())) {
            baseFangyu *= 0.7f;
        }

        Map<MobEffect, MobEffectInstance> activeEffectsMap =
                living.getActiveEffectsMap();

        for (Map.Entry<MobEffect, MobEffectInstance> entry
                : activeEffectsMap.entrySet()) {

            if (entry.getKey() instanceof PotionAttribute potionAttribute) {
                baseFangyu += potionAttribute.getWufang(
                        living,
                        entry,
                        baseFangyu
                );
            }
        }

        Iterable<ItemStack> armorSlots = living.getArmorSlots();

        if (armorSlots != null) {
            boolean isFullArmor = true;

            for (ItemStack armorSlot : armorSlots) {
                if (armorSlot.isEmpty()
                        || !(armorSlot.getItem() instanceof ModArmorBaseItem armorItem)
                        || armorSlot.getMaxDamage() - armorSlot.getDamageValue() <= 1) {

                    isFullArmor = false;
                    break;
                }

                // 单件防御：剩余耐久 × 0.01。
                // ⚠️ 这里曾经漏掉 —— ModArmorBaseItem#setWufang 写好了却没有任何调用点，
                //    于是 tooltip 上写着「防御力：+16」，实际防御聚合里根本没有这一项。
                //    与 getMaxshengming 的单件循环保持对称：每件独立生效，不要求成套。
                baseFangyu += armorItem.setWufang(armorSlot, baseFangyu);
            }

            if (isFullArmor) {
                ItemStack lowArmor = getLowTaozhuang(armorSlots);

                if (!lowArmor.isEmpty()
                        && lowArmor.getItem() instanceof ModArmorBaseItem shArmorBaseItem) {

                    baseFangyu += shArmorBaseItem.setWufangTaozhuang(
                            lowArmor,
                            baseFangyu
                    );
                }
            }
        }

        return baseFangyu;
    }

    public static float getShengminghuifu(Entity entity) {
        float npc = npcAttr(entity, "shengminghuifu",
                PlayerAttributeCapability::getShengmingHuifu, "shengminghuifu");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            value += withPoints(entity, "shengminghuifu", player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getShengmingHuifu).orElse(0f));
            value += getBoneBonus(player, "shengminghuifu");
            value += getPermanentBonus(player, "shengminghuifu");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getShengminghuifu) * eggGodScale(player));
        }

        if(entity instanceof LivingEntity livingEntity){
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> mobEffectMobEffectInstanceEntry : activeEffectsMap.entrySet()) {
                if(mobEffectMobEffectInstanceEntry.getKey() instanceof PotionAttribute potionAttribute){
                    value += potionAttribute.getShengminghuifu(livingEntity,mobEffectMobEffectInstanceEntry,value);
                }
            }
            Iterable<ItemStack> armorSlots = livingEntity.getArmorSlots();
            if(armorSlots!=null){
                Boolean istaozhuang = true;
                for (ItemStack armorSlot : armorSlots) {
                    if(!armorSlot.isEmpty() && armorSlot.getItem() instanceof ModArmorBaseItem shArmorBaseItem && armorSlot.getMaxDamage()-armorSlot.getDamageValue()>1){
                    }else {
                        istaozhuang = false;
                    }
                }
                if(istaozhuang){
                    ItemStack itemBySlot = getLowTaozhuang(armorSlots);
                    if(!itemBySlot.isEmpty() && itemBySlot.getItem() instanceof ModArmorBaseItem shArmorBaseItem){
                        value +=shArmorBaseItem.setShengminghuifuTaozhuang(itemBySlot , value);
                    }
                }
            }
        }

        return value;
    }


    public static float getJingshenli(Entity entity) {
        if (entity instanceof Player player) {
            return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getJingshenli).orElse(0f);
        }
        return 0f;
    }

    public static float getMaxjingshenli(Player player) {
        float value = 0;
        com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability capObj = null;
        LazyOptional<PlayerAttributeCapability> capability = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY);
        if (capability.isPresent()) {
            capObj = capability.orElseThrow(RuntimeException::new);
            value += capObj.getMaxjingshenli();
        }
        // ⚠️ 这里原本**漏了 applyBonus** —— "凝神"点了几十点却毫无效果。
        //    精神力是技能吟唱的燃料，必须和其他 11 条一样走统一结算。
        value = AttributePointSpec.applyBonusByKey("maxjingshenli", value, player);

        // 增幅「最大精神力上限」的效果（七宝琉璃塔·三曰魂）：与其它 11 条的
        // PotionAttribute 扫描同语义 —— 返回值直接加在当前聚合值上。
        Map<MobEffect, MobEffectInstance> effects = player.getActiveEffectsMap();
        for (Map.Entry<MobEffect, MobEffectInstance> entry : effects.entrySet()) {
            if (entry.getKey() instanceof com.TovidY.kunluncontinent.potion.JingshenliAttribute jingshenliAttr) {
                value += jingshenliAttr.getMaxjingshenli(player, entry, value);
            }
        }
        // 功法系统：玄灵凝识录（放入修炼槽才生效；初习/娴熟 +300/+500，精通起 ×1.8~×3.0）
        value = com.TovidY.kunluncontinent.gongfa.GongfaAPI.applyMaxJingshenli(capObj, value);
        return value;
    }

    /**
     * ⭐ 抗打断几率（<b>返回值是 0~1 的概率</b>，1 = 必定不被打断）。
     *
     * <p><b>构成</b>：</p>
     * <pre>
     *   最终抗打断 = min(0.99, 点数加成 + 等级加成)
     *   点数加成 = 0.8% × 已加点数 / 100   （"定魂"属性，max 99 点 → 0.792）
     *   等级加成 = min(0.15, 等级 × 0.0015)（99 级 → +0.1485）
     * </pre>
     *
     * <p>⚠️ <b>单位坑（2026-11-12 修）</b>：{@code AttributePointSpec#applyBonusByKey}
     * 走 FLAT 模式时返回的是<b>百分点</b>（{@code 0.8 × 点数}，满点 = 79.2），
     * 和暴击率 / 命中 / 闪避是同一套口径（面板也是按 {@code %.1f%%} 直接打印的）。
     * 而本方法要的是 0~1 的概率 —— 以前的写法直接把 79.2 当概率塞进
     * {@code player.getRandom().nextFloat() < 79.2}：
     * <ul>
     *   <li>加 <b>1 点</b>定魂 → {@code 0.8 + 0.15 = 0.95}，<b>95% 抗打断</b>；</li>
     *   <li>加 <b>2 点</b> → 撞上限 {@code 0.99}，<b>此后任何一次吟唱都打不断</b>。</li>
     * </ul>
     * 于是「受击打断吟唱」这条老规则被彻底架空 —— 面板写着 79.2%，
     * 实际两点就满免疫。现在先把点数部分 {@code /100} 转成概率再相加。</p>
     *
     * <p><b>掷骰时机：一次吟唱只掷一次</b>（在吟唱开始的那一刻，见
     * {@code CPacketReleaseSkill}）。掷中 → 整段吟唱全程打不断；掷不中 → 任意一次
     * 实打实的命中都能打断。</p>
     *
     * <p><b>为什么不做成「每次受击掷一次」</b>：那样长吟唱几乎必断。以 3 秒吟唱被怪每
     * 0.5 秒打一次为例 = 6 次命中，单次 94%（满点 + 满级）也只有
     * {@code 0.94^6 ≈ 69%} 放得出来，而没投定魂的玩家（14.85%）是 {@code 0.15^6 ≈ 0%} ——
     * 属性等于形同虚设。改成开局掷一次后，抗打断的数值就是「能放出来的比例」，直观可预期。</p>
     *
     * <p><b>为什么封顶 0.99 而不是 1.0</b>：留 1% 概率让"绝对打断"机制
     * （如封魔类技能）永远存在，避免出现不可控的完全无敌吟唱。</p>
     *
     * @return 0 = 一定会被打断；0.99 = 99% 的吟唱能顺利放出来
     */
    public static float getKangdapan(Entity entity) {
        if (!(entity instanceof Player player)) return 0f;

        // ⚠️ applyBonusByKey 返回的是**百分点**（0.8 × 已加点数，最多 79.2），
        //    必须 /100 换成 0~1 的概率，否则 1 点就是 80% 抗打断（详见方法注释）。
        float pointPercent = AttributePointSpec.applyBonusByKey("kangdapan", 0f, player);
        float pointChance = Math.max(0.0f, pointPercent) / 100.0f;

        // 等级加成：线性但封顶 15%，保证低等级也能感知到差异
        int level = getDengji(player);
        float levelBonus = Math.min(0.15f, level * 0.0015f);

        return Math.min(0.99f, pointChance + levelBonus);
    }

    public static float getMingzhong(Entity entity) {
        float npc = npcAttr(entity, "mingzhong",
                PlayerAttributeCapability::getMingzhong, "mingzhong");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            value += withPoints(entity, "mingzhong", player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getMingzhong).orElse(0f));
            value += getBoneBonus(player, "mingzhong");
            value += getPermanentBonus(player, "mingzhong");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getMingzhong) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getMingzhong).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getMinghzong(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getBaojilv(Entity entity) {
        float npc = npcAttr(entity, "baojilv",
                PlayerAttributeCapability::getBaojilv, "baojilv");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            float baseBaojilv = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getBaojilv).orElse(0f);
            baseBaojilv += mainHandSwordAttr(player, "baojilv");
            value += withPoints(entity, "baojilv", baseBaojilv);
            value += getBoneBonus(player, "baojilv");
            value += getPermanentBonus(player, "baojilv");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getBaojilv) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getBaojilv).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getBaojilv(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getBaojishanghai(Entity entity) {
        float npc = npcAttr(entity, "baojishanghai",
                PlayerAttributeCapability::getBaojishanghai, "baojishanghai");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            float baseBaojishanghai = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getBaojishanghai).orElse(0f);
            baseBaojishanghai += mainHandSwordAttr(player, "baojishanghai");
            value += withPoints(entity, "baojishanghai", baseBaojishanghai);
            value += getBoneBonus(player, "baojishanghai");
            value += getPermanentBonus(player, "baojishanghai");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getBaojishanghai) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getBaojishanghai).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getBaojishanghai(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getXixue(Entity entity) {
        float npc = npcAttr(entity, "xixue",
                PlayerAttributeCapability::getXixue, "xixue");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            float baseXixue = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getXixue).orElse(0f);
            baseXixue += mainHandSwordAttr(player, "xixue");
            value += withPoints(entity, "xixue", baseXixue);
            value += getBoneBonus(player, "xixue");
            value += getPermanentBonus(player, "xixue");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getXixue) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getXixue).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getXixue(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getWuchuan(Entity entity) {
        float npc = npcAttr(entity, "wuchuan",
                PlayerAttributeCapability::getWuchuan, "wuchuan");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            float baseWuchuan = player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getWuchuan).orElse(0f);
            baseWuchuan += mainHandSwordAttr(player, "wuchuan");
            value += withPoints(entity, "wuchuan", baseWuchuan);
            value += getBoneBonus(player, "wuchuan");
            value += getPermanentBonus(player, "wuchuan");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getWuchuan) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getWuchuan).orElse(0f);
        }

        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getWuchuan(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getShanbi(Entity entity) {
        float npc = npcAttr(entity, "shanbi",
                PlayerAttributeCapability::getShanbi, "shanbi");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            value += withPoints(entity, "shanbi", player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getShanbi).orElse(0f));
            value += getBoneBonus(player, "shanbi");
            value += getPermanentBonus(player, "shanbi");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getShanbi) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getShanbi).orElse(0f);
        }
        
        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getShanbi(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getKangbao(Entity entity) {
        float npc = npcAttr(entity, "kangbao",
                PlayerAttributeCapability::getKangbao, "kangbao");
        if (!Float.isNaN(npc)) return npc;

        float value = 0;
        if (entity instanceof Player player) {
            value += withPoints(entity, "kangbao", player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getKangbao).orElse(0f));
            value += getBoneBonus(player, "kangbao");
            value += getPermanentBonus(player, "kangbao");
            // 魂环加成：之前只补了生命/攻击/防御，其余属性漏了 —— 面板显示有、实际不生效
            value += (getWuhunBonus(player, MobAttributeCapability::getKangbao) * eggGodScale(player));
        }
        if (entity instanceof Mob mob) {
            value += mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY)
                    .map(MobAttributeCapability::getKangbao).orElse(0f);
        }
        
        if (entity instanceof LivingEntity livingEntity) {
            Map<MobEffect, MobEffectInstance> activeEffectsMap = livingEntity.getActiveEffectsMap();
            for (Map.Entry<MobEffect, MobEffectInstance> entry : activeEffectsMap.entrySet()) {
                if (entry.getKey() instanceof PotionAttribute potionAttr) {
                    value += potionAttr.getKangbao(livingEntity, entry, value);
                }
            }
        }
        return value;
    }

    public static float getJingyan(Entity entity) {
        if (entity instanceof Player player) {
            return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getJingyan).orElse(0f);
        }
        // 玩家专属属性，怪物不适用
        return 0f;
    }

    public static int getDengji(Entity entity) {
        if (entity instanceof Player player) {
            return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getDengji).orElse(0);
        }
        // 玩家专属属性，怪物不适用
        return 0;
    }

    public static float getMaxjingyan(Entity entity) {
        if (entity instanceof Player player) {
            return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getMaxjingyan).orElse(0f);
        }
        // 玩家专属属性，怪物不适用
        return 0f;
    }

    public static float getTupochenggonglv(Entity entity) {
        if (entity instanceof Player player) {
            return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .map(PlayerAttributeCapability::getTupochenggonglv).orElse(50.0f);
        }
        // 玩家专属属性，怪物不适用
        return 50.0f;
    }

    public static void setTupochenggonglv(Entity entity, float value) {
        if (entity instanceof Player player) {
            player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                    .ifPresent(cap -> cap.setTupochenggonglv(value));
        }
        // 玩家专属属性，怪物不适用
    }
    
    /**
     * 获取<b>未考虑攻击者穿透</b>的防御力。
     *
     * <p>⚠️ 名字容易误解：这里返回的仍是「目标自身的防御」，<b>不扣穿透</b>。
     * 穿透属于「攻击者 × 目标」的配对计算，只在
     * {@code CombatEventHandler#onLivingHurt} 里结算
     * （{@code applyPierce} / {@code getOverflowDamageMultiplier}），
     * 因为只有在那一步才同时拿得到攻击者与目标。</p>
     *
     * <p>给 UI / 怪物面板显示防御时用它；算伤害时不要直接拿它当"已扣穿透的防御"。</p>
     */
    public static float getEffectiveFangyu(LivingEntity entity) {
        return getFangyu(entity);
    }
}

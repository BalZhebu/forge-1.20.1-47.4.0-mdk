package com.TovidY.kunluncontinent.entity.playernpc;

import com.TovidY.kunluncontinent.capability.mobattributes.HunhuanWeakener;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NpcSoulGenerator {

    private static final Random RANDOM = new Random();

    private static final long[][] RING_YEAR_RANGES = {
            {1, 3000},          // 第1魂环
            {100, 8000},        // 第2魂环
            {1000, 30000},      // 第3魂环
            {10000, 50000},     // 第4魂环
            {40000, 80000},     // 第5魂环
            {70000, 200000},    // 第6魂环
            {80000, 500000},    // 第7魂环
            {90000, 800000},    // 第8魂环
            {100000, 2000000}   // 第9魂环
    };

    /**
     * <b>NPC / 邪魂师的武魂排除表</b> —— 在这个集合里的武魂永远不会随机分配给 NPC。
     *
     * <p>目前只有「天使」：它是玩家专属的独立抽签武魂（{@code TianshiWuhun#tryIndependentAwaken}），
     * 给 NPC 既破坏稀有度、也放不出对应技能。</p>
     *
     * <p>📌 <b>预留扩展点</b>：以后要排除新的武魂，直接往这里加显示名
     * （照 {@code Wuhunname} 的常量抄），候选池取的是
     * {@link com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry#all()} ——
     * <b>新武魂在 {@code ModItems} 里声明式注册后自动进入 NPC 随机池</b>，这里不用动。</p>
     */
    private static final java.util.Set<String> NPC_EXCLUDED_WUHUNS = java.util.Set.of(
            Wuhunname.tianshi,
            // 七宝琉璃塔：纯辅助（全是自我增幅，NPC 用不上）
            Wuhunname.qibaoliulita
    );

    /**
     * 为 NPC 随机初始化魂师属性（武魂、等级、成长基础属性、魂环）
     */
    public static void initNpcSoulData(PlayerAttributeCapability npcCap, int level) {
        int finalLevel = Math.min(99, Math.max(1, level));
        npcCap.setDengji(finalLevel);
        applyNpcLevelGrowth(npcCap, finalLevel);

        // 候选池 = 声明式注册表（ModItems 里 WuhunRegistry.define 的全部武魂，新增自动进池）
        //          减去排除表（天使等玩家专属武魂）。注册表异常为空时退回旧的手工列表。
        List<String> candidates = new ArrayList<>();
        try {
            for (com.TovidY.kunluncontinent.item.wuhun.WuhunDef def :
                    com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry.all()) {
                if (!NPC_EXCLUDED_WUHUNS.contains(def.displayName())) {
                    candidates.add(def.displayName());
                }
            }
        } catch (Exception ignored) {
        }
        if (candidates.isEmpty()) {
            List<String> allWuhuns = PlayerAttributeCapability.wuhunListsnameall;
            if (allWuhuns != null) {
                for (String name : allWuhuns) {
                    if (!NPC_EXCLUDED_WUHUNS.contains(name)) {
                        candidates.add(name);
                    }
                }
            }
        }
        if (!candidates.isEmpty()) {
            String chosenWuhun = candidates.get(RANDOM.nextInt(candidates.size()));
            npcCap.getMonsterCapabilityLists().put(chosenWuhun, new ArrayList<>());
            npcCap.getWuhunListsname().add(chosenWuhun);
            npcCap.setHunhuankuaiguan(0);

            int ringCount = Math.min(9, finalLevel / 10);
            List<MobAttributeCapability> npcRings = npcCap.getMonsterCapabilityLists().get(chosenWuhun);

            for (int i = 0; i < ringCount; i++) {
                long minYear = RING_YEAR_RANGES[i][0];
                long maxYear = RING_YEAR_RANGES[i][1];
                long nianxian = minYear + (long) (RANDOM.nextDouble() * (maxYear - minYear));

                MobAttributeCapability rawRingCap = createBaseRingCapability(nianxian);

                MobAttributeCapability weakenedRing = HunhuanWeakener.weaken(rawRingCap);
                // NPC 的环同样吃武魂特色配比（与玩家同一条规则，避免"NPC 的环没特色"）
                com.TovidY.kunluncontinent.capability.hunhuanattributes.WuhunAttributeProfile
                        .apply(weakenedRing, chosenWuhun);
                npcRings.add(weakenedRing);
            }

            recalculateNpcTotalStats(npcCap, chosenWuhun);
        }

        npcCap.setInitialized(true);
    }

    /**
     * 完美模拟 PlayerUpgradeSystem 的属性成长机制（裸体基础属性）
     */
    private static void applyNpcLevelGrowth(PlayerAttributeCapability cap, int targetLevel) {

        float hp = 100.0f;
        float atk = 15.0f;
        float def = 5.0f;
        float maxSpiritual = 100.0f;

        for (int lvl = 1; lvl <= targetLevel; lvl++) {
            hp += (lvl * 1.4f) * 0.7f;
            def += (lvl * 0.3f) * 0.7f;
            atk += (lvl * 0.5f) * 0.65f;
            maxSpiritual += (lvl * 2f) * 1.2f;
        }

        cap.setMaxshengming(hp);
        cap.setShengming(hp);
        cap.setGongji(atk);
        cap.setFangyu(def);
        cap.setMaxjingshenli(maxSpiritual);
        cap.setJingshenli(maxSpiritual);
    }

    /**
     * 依据年限构建真正的魂兽原生属性值（通过 initNianxian 触发官方公式）
     */
    private static MobAttributeCapability createBaseRingCapability(long nianxian) {
        MobAttributeCapability cap = new MobAttributeCapability();
        cap.initNianxian(nianxian);
        return cap;
    }

    /**
     * 【关键补充】：重新汇总 NPC 的“裸体基础属性 + 所有魂环附加属性”
     */
    private static void recalculateNpcTotalStats(PlayerAttributeCapability npcCap, String wuhunName) {
        List<MobAttributeCapability> rings = npcCap.getMonsterCapabilityLists().get(wuhunName);
        if (rings == null || rings.isEmpty()) return;

        // 以当前的裸体基础属性为基准
        float totalHp = npcCap.getMaxshengming();
        float totalAtk = npcCap.getGongji();
        float totalDef = npcCap.getFangyu();
        float totalBaojilv = npcCap.getBaojilv();
        float totalBaojishanghai = npcCap.getBaojishanghai();
        float totalKangbao = npcCap.getKangbao();
        float totalXixue = npcCap.getXixue();
        float totalMingzhong = npcCap.getMingzhong();
        float totalShanbi = npcCap.getShanbi();
        float totalWuchuan = npcCap.getWuchuan();

        // 遍历所有已装备的魂环，逐项累加属性
        for (MobAttributeCapability ring : rings) {
            totalHp += ring.getMaxshengming();
            totalAtk += ring.getGongji();
            totalDef += ring.getFangyu();
            totalBaojilv += ring.getBaojilv();
            totalBaojishanghai += ring.getBaojishanghai();
            totalKangbao += ring.getKangbao();
            totalXixue += ring.getXixue();
            totalMingzhong += ring.getMingzhong();
            totalShanbi += ring.getShanbi();
            totalWuchuan += ring.getWuchuan();
        }

        npcCap.setMaxshengming(totalHp);
        npcCap.setShengming(totalHp);
        npcCap.setGongji(totalAtk);
        npcCap.setFangyu(totalDef);
        npcCap.setBaojilv(totalBaojilv);
        npcCap.setBaojishanghai(totalBaojishanghai);
        npcCap.setKangbao(totalKangbao);
        npcCap.setXixue(totalXixue);
        npcCap.setMingzhong(totalMingzhong);
        npcCap.setShanbi(totalShanbi);
        npcCap.setWuchuan(totalWuchuan);
    }
}
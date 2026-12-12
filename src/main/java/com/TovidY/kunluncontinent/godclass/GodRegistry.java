package com.TovidY.kunluncontinent.godclass;

import com.TovidY.kunluncontinent.godclass.interfac.GodInfo;
import com.TovidY.kunluncontinent.godclass.interfac.GodTaskType;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

public class GodRegistry {
    public static final Map<String, GodInfo> GODS = new HashMap<>();

    public static void init() {
        // ============================================================
        // 例子 1：海神 (Sea God) - 线性解锁，随考随给奖励
        // ============================================================
        register("sea_god", "海神")
                .setCumulative(true)

                .addTask(1, GodTaskType.ITEM_CONSUME, "minecraft:heart_of_the_sea", 15, "第一考：提交海洋之心（证明你对海洋的敬畏）")
                .addAttrReward(1, "maxshengming", 50000,"§b最大生命值提高：50000点")

                .addTask(2, GodTaskType.KILL, "minecraft:elder_guardian", 10, "第二考：击杀远古守卫者10只")
                .addAttrReward(2, "baojishanghai", 100,"§b暴击伤害提升100%")

                .addTask(3, GodTaskType.KILL, "minecraft:ender_dragon", 5, "第三考：击杀5只末影龙")
                .addAttrReward(3, "maxshengming", 85000.0f,"§b最大生命值提升：85000点")

                .addTask(4, GodTaskType.HUNHUAN_NIANXIAN, "any", 950000, "第五考：拥有一枚95万年以上魂环")
                .addAttrReward(4, "maxjingshenli", 3000.0f,"§b最大精神力提升：3000点")

                .addTask(5, GodTaskType.ATTRIBUTE, "maxshengming", 3500000, "第四考：最大生命值达到3500000以上")
                .addAttrReward(5, "dengji", 1,"§b当前等级+1")

                .addTask(6, GodTaskType.KILL, "kunluncontinent:demon_whale", 1, "第六考：击杀1只魔鲸")
                .addAttrReward(6, "gongji", 1500.0f,"§b攻击力提升：1500点")

                .addTask(7, GodTaskType.ITEM_CONSUME, "kunluncontinent:demon_whale_medal", 1, "第七考：提交一个深海勋章")
                .addAttrReward(7, "fangyu", 3000.0f,"§b防御提升：3000点")

                .addTask(8, GodTaskType.HUNHUAN_NIANXIAN, "any", 4000000, "第八考：拥有一枚400万年以上魂环")
                .addAttrReward(8, "maxshengming", 1000000.0f,"§b最大生命值提升：1000000点")

                .addTask(9, GodTaskType.ATTRIBUTE, "maxshengming", 8000000, "第九考：最大生命值达到8000000以上")
                .addAttrReward(9, "baojishanghai", 200,"§b暴击伤害提升：200%")

                .addFinalAttrReward("dengji",1f,"§b神位奖励：百级")
                .addFinalAttrReward("maxshengming", 1000000f, "§b神位奖励：生命值+100万")
                .addFinalAttrReward("fangyu", 5000f, "§b神位奖励：防御+5000点")
                .addFinalAttrReward("baojishanghai", 200f, "§b神位奖励：暴击伤害+200%")

        ;


        // ============================================================
        // 例子 2：修罗神 (Asura God) - 杀戮意志
        // ============================================================
        register("asura_god", "修罗神")

                .addTask(1, GodTaskType.KILL, "kunluncontinent:ice_crystal", 100, "第一考：击杀100只冰晶")
                .addAttrReward(1, "gongji", 1200.0f,"攻击力提升：1200")

                .addTask(2, GodTaskType.KILL, "kunluncontinent:snow_demon", 300, "第二考：击杀300只雪魔")
                .addAttrReward(2, "maxshengming", 15000.0f,"最大生命值提升：15000")

                .addTask(3, GodTaskType.KILL, "minecraft:warden", 30, "第三考：击杀30只循声守卫Boss")
                .addAttrReward(3, "gongji", 1800.0f,"攻击力提升：1800")

                .addTask(4, GodTaskType.KILL, "minecraft:wither", 20, "第四考：击杀20只凋灵Boss")
                .addAttrReward(4, "dengji", 1.0f,"等级提升：1")

                .addTask(5, GodTaskType.KILL, "minecraft:ender_dragon", 10, "第五考：击杀10只末影龙")
                .addAttrReward(5, "maxshengming", 2000.0f,"最大生命值提升：2000")

                .addTask(6, GodTaskType.KILL, "kunluncontinent:demon_whale", 1, "第六考：击杀1只魔鲸")
                .addAttrReward(6, "maxjingshenli", 2000.0f,"最大精神力提升：2000")

                .addTask(7, GodTaskType.HUNHUAN_NIANXIAN, "any", 950000, "第七考：拥有一枚95,0000年以上魂环")
                .addAttrReward(7, "baojishanghai", 100.0f,"暴击伤害提升：100%")

                .addTask(8, GodTaskType.HUNHUAN_NIANXIAN, "any", 5000000, "第八考：拥有一枚500,0000年以上魂环")
                .addAttrReward(8, "gongji", 10000.0f,"攻击力提升：10000")

                .addTask(9, GodTaskType.ATTRIBUTE, "gongji", 400000, "第九考：攻击力提升到40,0000以上")
                .addAttrReward(9, "baojishanghai", 300f,"§c暴击伤害提升：300%")

                .addFinalAttrReward("dengji",1f,"§c神位奖励：百级")
                .addFinalAttrReward("gongji", 80000f, "§c神位奖励：攻击力+8万")
                .addFinalAttrReward("fangyu", 3000f, "§c神位奖励：防御+3000点")
                .addFinalAttrReward("baojishanghai", 500f, "§c神位奖励：暴击伤害+500%")

        ;

        // ============================================================
        // 例子 3：天使神 (Angel God) - 神圣试炼，侧重属性提升
        // ============================================================
        register("angel_god", "天使神")
                // 第一考：神圣洗礼（随机任务池）
                .addTask(1, GodTaskType.ITEM_CHECK, "minecraft:golden_apple", 60, "第一考：提交60个金苹果")
//                .addTask(1, GodTaskType.ITEM_CHECK, "minecraft:golden_carrot", 1, "第一考：持有金胡萝卜（感悟光明）")
                .addAttrReward(1, "maxshengming", 100000.0f,"最大生命值提升：100000点")

                .addTask(2, GodTaskType.ITEM_CHECK, "minecraft:enchanted_golden_apple", 15, "第二考：提交15个附魔金苹果")
                .addAttrReward(2, "maxshengming", 100000.0f,"最大生命值提升：100000点")

                .addTask(3, GodTaskType.ATTRIBUTE, "maxshengming", 2000000, "第三考：最大生命值达到2000000以上")
                .addAttrReward(3, "gongji", 800.0f,"攻击力提升：800点")

                .addTask(4, GodTaskType.KILL, "minecraft:warden", 30, "第四考：击杀30只循声守卫（监守者）")
                .addItemReward(4, Items.ENCHANTED_GOLDEN_APPLE, 20,"§b附魔金苹果 x20")

                .addTask(5, GodTaskType.KILL, "minecraft:wither", 10, "第五考：击杀10只凋灵Boss")
                .addAttrReward(5, "maxjingshenli", 2500.0f,"最大精神力提升：2500")

                .addTask(6, GodTaskType.HUNHUAN_NIANXIAN, "any", 850000, "第六考：拥有一枚850000年以上魂环")
                .addAttrReward(6, "maxshengming", 500000.0f,"最大生命值提升：500000点")

                .addTask(7, GodTaskType.KILL, "kunluncontinent:demon_whale", 1, "第七考：击杀1只魔鲸")
                .addAttrReward(7, "maxjingshenli", 2500.0f,"最大精神力提升：2500点")

                .addTask(8, GodTaskType.HUNHUAN_NIANXIAN, "any", 3500000, "第八考：拥有一枚3500000年以上魂环")
                .addAttrReward(8, "baojishanghai", 200.0f,"暴击伤害提升：200%")

                .addTask(9, GodTaskType.ATTRIBUTE, "maxshengming", 8880000, "第九考：最大生命值达到888,0000以上")
                .addAttrReward(9, "gongji", 5000.0f,"攻击力提升：5000点")

                .addFinalAttrReward("dengji",1f,"§b神位奖励：百级")
                .addFinalAttrReward("maxshengming", 800000f, "§b神位奖励：生命值+80万")
                .addFinalAttrReward("fangyu", 5500f, "§b神位奖励：防御+5500点")
                .addFinalAttrReward("baojishanghai", 300.0f, "§b神位奖励：暴击伤害+300%")

                ;

        register("luosha_god", "罗刹神")

                .addTask(1, GodTaskType.ITEM_CHECK, "minecraft:wither_skeleton_skull", 30, "第一考：献上30个凋灵骷髅头")
                .addAttrReward(1, "gongji", 1000.0f, "§4攻击力提升：1000点")

                .addTask(2, GodTaskType.KILL, "kunluncontinent:ice_crystal", 30, "第二考：击杀30只冰晶")
                .addAttrReward(2, "maxshengming", 20000.0f, "§4最大生命值提升：20000点")

                .addTask(3, GodTaskType.KILL, "minecraft:warden", 20, "第三考：击杀20只循声守卫（坚守者）")
                .addAttrReward(3, "baojishanghai", 100.0f, "§4暴击伤害提升：100%")

                .addTask(4, GodTaskType.ATTRIBUTE, "gongji", 200000, "第四考：攻击力达到200000以上")
                .addAttrReward(4, "dengji", 1.0f, "§4等级提升：1")

                .addTask(5, GodTaskType.KILL, "minecraft:wither", 15, "第五考：击杀15只凋灵")
                .addAttrReward(5, "maxjingshenli", 2500.0f, "§4最大精神力提升：2500点")

                .addTask(6, GodTaskType.KILL, "kunluncontinent:snow_demon", 150, "第六考：击杀150只雪魔")
                .addAttrReward(6, "gongji", 5000.0f, "§4攻击力提升：5000点")

                .addTask(7, GodTaskType.HUNHUAN_NIANXIAN, "any", 1000000, "第七考：拥有一枚100万年以上魂环")
                .addAttrReward(7, "fangyu", 2500.0f, "§4防御提升：2500点")

                .addTask(8, GodTaskType.HUNHUAN_NIANXIAN, "any", 4000000, "第八考：拥有一枚400万年以上魂环")
                .addAttrReward(8, "baojishanghai", 200.0f, "§4暴击伤害提升：200%")

                .addTask(9, GodTaskType.ATTRIBUTE, "gongji", 600000, "第九考：攻击力达到600000以上")
                .addAttrReward(9, "baojishanghai", 250.0f, "§4暴击伤害提升：250%")

                .addFinalAttrReward("dengji", 1f, "§4神位奖励：百级")
                .addFinalAttrReward("gongji", 60000f, "§4神位奖励：攻击力+6万")
                .addFinalAttrReward("maxshengming", 600000f, "§4神位奖励：生命值+60万")
                .addFinalAttrReward("fangyu", 4000f, "§4神位奖励：防御+4000点")
                .addFinalAttrReward("baojishanghai", 400f, "§4神位奖励：暴击伤害+400%")

                ;

        // ============================================================
        // 极冰神 (Ice God) - 极寒冰域的冰寒之道
        //
        // ⚠️ 神考内容目前是占位草稿（任务 / 奖励数值都先随便写），后续按需改这里即可；
        //    九考结构、奖励类型、最终神位奖励与其它神位完全一致。
        // ============================================================
        register("ice_god", "极冰神")

                .addTask(1, GodTaskType.ITEM_CONSUME, "minecraft:blue_ice", 999, "第一考：献上999块蓝冰")
                .addAttrReward(1, "fangyu", 1000.0f, "§3防御提升：1000点")

                .addTask(2, GodTaskType.KILL, "kunluncontinent:ice_crystal", 150, "第二考：击杀150只冰晶")
                .addAttrReward(2, "maxjingshenli", 1500.0f, "§3最大精神力提升：1500点")

                .addTask(3, GodTaskType.KILL, "kunluncontinent:snow_demon", 300, "第三考：击杀300只雪魔")
                .addAttrReward(3, "maxshengming", 100000.0f, "§3最大生命值提升：100000点")

                .addTask(4, GodTaskType.HUNHUAN_NIANXIAN, "any", 500000, "第四考：拥有一枚50万年以上魂环")
                .addAttrReward(4, "baojishanghai", 100.0f, "§3暴击伤害提升：100%")

                .addTask(5, GodTaskType.ATTRIBUTE, "maxshengming", 3000000, "第五考：最大生命值达到3000000以上")
                .addAttrReward(5, "baojilv", 20.0f, "§3暴击率提升：20%")

                .addTask(6, GodTaskType.KILL, "kunluncontinent:snow_demon", 5, "第六考：击杀5只雪帝")
                .addAttrReward(6, "maxjingshenli", 5000.0f, "§3最大精神力提升：5000点")

                .addTask(7, GodTaskType.ITEM_CONSUME, "kunluncontinent:demon_whale_medal", 1, "第七考：献上1个深海勋章")
                .addAttrReward(7, "fangyu", 3000.0f, "§3防御提升：10000点")

                .addTask(8, GodTaskType.HUNHUAN_NIANXIAN, "any", 3000000, "第八考：拥有一枚300万年以上魂环")
                .addAttrReward(8, "maxshengming", 500000.0f, "§3最大生命值提升：500000点")

                .addTask(9, GodTaskType.ATTRIBUTE, "fangyu", 400000, "第九考：防御力达到400000以上")
                .addAttrReward(9, "baojishanghai", 300.0f, "§3暴击伤害提升：300%")

                .addFinalAttrReward("dengji", 1f, "§3神位奖励：百级")
                .addFinalAttrReward("maxshengming", 500000f, "§3神位奖励：生命值+50万")
                .addFinalAttrReward("fangyu", 40000f, "§3神位奖励：防御+4万")
                .addFinalAttrReward("maxjingshenli", 10000f, "§3神位奖励：精神力+10000")
                ;

        //孤竹神
        String[] cn = {"", "一", "二", "三", "四", "五", "六", "七", "八"};
        GodInfo loneBamboo = register(LoneBambooGodPath.GOD_ID, LoneBambooGodPath.GOD_NAME);
        for (int stage = 1; stage <= 8; stage++) {
            loneBamboo
                    .addTask(stage, GodTaskType.TRIAL, "any", 1,
                            "第" + cn[stage] + "考：吸收第 " + (stage + 1) + " 枚孤竹魂环")
                    .addItemReward(stage, Items.BAMBOO, 1, "§a竹子 x1");
        }
        loneBamboo
                .addTask(9, GodTaskType.TRIAL, "any", 1,
                        "第九考：跳上神界 —— 在 Y ≤ -60 处以孤竹之力升至 Y ≥ 500（面板点「开启试炼考核」）")
                .addFinalAttrReward("maxshengming", 400000f, "§2神位奖励：生命值+40万")
                .addFinalAttrReward("maxjingshenli", 30000f, "§2神位奖励：精神力+30000")
                .addFinalAttrReward("dengji", 1f, "§2神位奖励：百级");
    }



    private static GodInfo register(String id, String name) {
        GodInfo info = new GodInfo(id, name);
        GODS.put(id, info);
        return info;
    }
}
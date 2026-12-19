package com.TovidY.kunluncontinent.item;

import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.one.SkillQibao1;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.two.SkillQibao2;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.three.SkillQibao3;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.four.SkillQibao4;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.five.SkillQibao5;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.six.SkillQibao6;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.seven.SkillQibao7;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.eight.SkillQibao8;
import com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita.nine.SkillQibao9;
import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.block.ModBlocks;
import com.TovidY.kunluncontinent.capability.playerattributes.Wuhunname;
import com.TovidY.kunluncontinent.entity.EntityInit;
import com.TovidY.kunluncontinent.item.armor.ModArmorBaseItem;
import com.TovidY.kunluncontinent.item.armor.ModArmorMaterials;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.nine.SkillBahuang9;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.nine.SkillPanshijuyuan9;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.nine.SkillLeijinhu9;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.eight.SkillPohun8;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.five.SkillBahuang5;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.six.SkillBahuang6;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.eight.SkillBahuang8;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.five.SkillPanshijuyuan5;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.six.SkillPanshijuyuan6;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.eight.SkillLeijinhu8;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.five.SkillLeijinhu5;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.six.SkillLeijinhu6;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.eight.SkillPanshijuyuan8;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.five.SkillPohun5;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.four.SkillBahuang4;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.one.BahuangjiItem;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.one.SkillBahuang1;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.treen.SkillBahuang3;
import com.TovidY.kunluncontinent.item.baseskillist.bahuangji.two.SkillBahuang2;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.one.QishajianItem;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.one.SkillQisha1;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.two.SkillQisha2;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.three.SkillQisha3;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.four.SkillQisha4;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.five.SkillQisha5;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.six.SkillQisha6;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.seven.SkillQisha7;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.eight.SkillQisha8;
import com.TovidY.kunluncontinent.item.baseskillist.qishajian.nine.SkillQisha9;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.four.SkillPanshijuyuan4;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.one.SkillPanshijuyuan1;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.treen.SkillPanshijuyuan3;
import com.TovidY.kunluncontinent.item.baseskillist.juyuan.two.SkillPanshijuyuan2;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.four.SkillLeijinhu4;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.one.SkillLeijinhu1;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.treen.SkillLeijinhu3;
import com.TovidY.kunluncontinent.item.baseskillist.liejinhu.two.SkillLeijinhu2;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.four.SkillPohun4;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.nine.SkillPohun9;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.one.PohunqiangItem;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.one.SkillPohun1;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.six.SkillPohun6;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.treen.SkillPohun3;
import com.TovidY.kunluncontinent.item.baseskillist.pohunqiang.two.SkillPohun2;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.item.baseskillist.LambdaSkillItem;
import com.TovidY.kunluncontinent.item.baseskillist.SkillSpec;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.SkillBahuang7;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.SkillLeijinhu7;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.SkillPanshijuyuan7;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.SkillPohun7;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.one.SkillTianshi1;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.two.SkillTianshi2;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.three.SkillTianshi3;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.four.SkillTianshi4;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.five.SkillTianshi5;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.six.SkillTianshi6;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.seven.SkillTianshi7;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.eight.SkillTianshi8;
import com.TovidY.kunluncontinent.item.baseskillist.tianshi.nine.SkillTianshi9;
import com.TovidY.kunluncontinent.special.lonebamboo.SkillPoleVault;
import com.TovidY.kunluncontinent.effect.ParticleFx;
import com.TovidY.kunluncontinent.item.hungu.BoneItem;
import com.TovidY.kunluncontinent.item.klitem.*;
import com.TovidY.kunluncontinent.item.spiritstone.SpiritStoneItem;
import com.TovidY.kunluncontinent.item.neidanitems.NeidanItem;
import com.TovidY.kunluncontinent.item.testitemblock.InstantKillSwordItem;
import com.TovidY.kunluncontinent.item.testitemblock.TestLevelUp;
import com.TovidY.kunluncontinent.item.tool.DecompositionItem;
import com.TovidY.kunluncontinent.item.tool.ModSwordBaseItem;
import com.TovidY.kunluncontinent.item.tool.ModToolTiers;
import com.TovidY.kunluncontinent.item.tool.SoulGatheringBottleItem;
import com.TovidY.kunluncontinent.potion.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

//物品注册
public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KlMain.MOD_ID);

    //功法
        //玄灵凝识录
    public static final RegistryObject<Item> XUANLING_NINGSHILU = ITEMS.register("xuanling_ningshilu",
            () -> new com.TovidY.kunluncontinent.item.gongfa.GongfaItem(
                    new Item.Properties().stacksTo(1), com.TovidY.kunluncontinent.gongfa.GongfaRegistry.XUANLING_NINGSHILU));
        //炸环夺力诀
    public static final RegistryObject<Item> ZHAHUAN_DUOLIJUE = ITEMS.register("zhaohuan_duolijue",
            () -> new com.TovidY.kunluncontinent.item.gongfa.GongfaItem(
                    new Item.Properties().stacksTo(1), com.TovidY.kunluncontinent.gongfa.GongfaRegistry.ZHAOHUAN_DUOLIJUE));
        //蛮荒诀
    public static final RegistryObject<Item> MANHUANGJUE = ITEMS.register("manhuangjue",
            () -> new com.TovidY.kunluncontinent.item.gongfa.GongfaItem(
                    new Item.Properties().stacksTo(1), com.TovidY.kunluncontinent.gongfa.GongfaRegistry.MANHUANGJUE));

    /** 功法物品列表（创造物品栏 / 物品模型生成共用）。 */
    public static final ArrayList<RegistryObject<Item>> GONGFALIST = new ArrayList<>();
    static {
        GONGFALIST.add(XUANLING_NINGSHILU);
        GONGFALIST.add(ZHAHUAN_DUOLIJUE);
        GONGFALIST.add(MANHUANGJUE);
    }

    //测试物品
    public static final RegistryObject<Item> DANYAO_TEST = ITEMS.register("danyao_test",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(999999).setMinLevel(999));
    public static final RegistryObject<Item> DANYAO_JINGSHENLI = ITEMS.register("danyao_jingshenli",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingshenlibaifenbi(100).setMinLevel(999));
    public static final RegistryObject<Item> TEST_SWORD = ITEMS.register("test_sword",()->new ModSwordBaseItem(ModToolTiers.TEST_ITEM,3,-1.8F,new Item.Properties()));
    public static final RegistryObject<Item> DANYAO_DENGJI_JIA = ITEMS.register("danyao_dengji_jia", () -> new TestLevelUp(new Item.Properties().stacksTo(1), 1));
    public static final RegistryObject<Item> DANYAO_DENGJI_JIAN = ITEMS.register("danyao_dengji_jian", () -> new TestLevelUp(new Item.Properties().stacksTo(1), -1));
    public static final RegistryObject<Item> TEST_ZHUANSHENG = ITEMS.register("test_zhuansheng", () -> new ZhuanShengTestItem(new Item.Properties().stacksTo(1)));
    //测试剑
    public static final RegistryObject<Item> INSTANT_KILL_SWORD =
            ITEMS.register("instant_kill_sword", InstantKillSwordItem::new);

    //沉银王冠
    public static final RegistryObject<Item> SUNKEN_SILVER_EMPRESS_CROWN = ITEMS.register("sunken_silver_empress_crown", () -> new Item(new Item.Properties().stacksTo(1)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.sunken_silver_empress_crown.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    //冰封王冠
    public static final RegistryObject<Item> ICE_EMPRESS_CROWN = ITEMS.register("ice_empress_crown", () -> new Item(new Item.Properties().stacksTo(1)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.ice_empress_crown.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    //蕴灵石
    public static final RegistryObject<Item> FEIQI_SPIRIT_STONE = ITEMS.register("feiqi_spirit_stone",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.feiqi_spirit_stone.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });
    public static final RegistryObject<Item> FIRST_SPIRIT_STONE = ITEMS.register("first_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),1));
    public static final RegistryObject<Item> TWO_SPIRIT_STONE = ITEMS.register("two_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),2));
    public static final RegistryObject<Item> THREE_SPIRIT_STONE = ITEMS.register("three_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),3));
    public static final RegistryObject<Item> FOUR_SPIRIT_STONE = ITEMS.register("four_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),4));
    public static final RegistryObject<Item> FIVE_SPIRIT_STONE = ITEMS.register("five_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),5));
    public static final RegistryObject<Item> SIX_SPIRIT_STONE = ITEMS.register("six_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),6));
    public static final RegistryObject<Item> SEVEN_SPIRIT_STONE = ITEMS.register("seven_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),7));
    public static final RegistryObject<Item> EIGHT_SPIRIT_STONE = ITEMS.register("eight_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),8));
    public static final RegistryObject<Item> NINE_SPIRIT_STONE = ITEMS.register("nine_spirit_stone",()->new SpiritStoneItem(new Item.Properties(),9));

    //升级模版
    public static final RegistryObject<Item> RINSEI_FORGING_TEMPLATE = ITEMS.register("rinsei_forging_template",()->new Item(new Item.Properties().stacksTo(16)));

    //药草种子
    public static final RegistryObject<Item> RED_SPIDER_SEEDS = ITEMS.register("red_spider_seeds",
            () -> new ItemNameBlockItem(ModBlocks.RED_SPIDER_LILY_BLOCK.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("item.red_spider_seeds.tooltip"));
                }
            });

    //固元草种子
    public static final RegistryObject<Item> GUYUANCAO_SEEDS = ITEMS.register("guyuancao_seeds",
            () -> new ItemNameBlockItem(ModBlocks.GUYUANCAO_BLOCK.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("item.guyuancao_seeds.tooltip").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("item.guyuancao_seeds.tooltip1").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("item.guyuancao_seeds.tooltip2").withStyle(ChatFormatting.GRAY));
                }
            });

    //返气草
    public static final RegistryObject<Item> FANQICAO_SEEDS = ITEMS.register("fanqicao_seeds",
            () -> new ItemNameBlockItem(ModBlocks.FANQICAO_BLOCK.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
                    pTooltip.add(Component.translatable("item.guyuancao_seeds.tooltip").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("item.fanqicao_seeds.tooltip").withStyle(ChatFormatting.GRAY));
                    pTooltip.add(Component.translatable("item.guyuancao_seeds.tooltip2").withStyle(ChatFormatting.GRAY));
                }
            });

    //草药物品
    public static final RegistryObject<Item> RED_SPIDER_LILY_ITEM = ITEMS.register("red_spider_lily_item",
            () -> new Item(new Item.Properties()));

    //固元草
    public static final RegistryObject<Item> GUYUANCAO_ITEM = ITEMS.register("guyuancao_item",
            () -> new Item(new Item.Properties()));

    //返气草
    public static final RegistryObject<Item> FANQICAO_ITEM = ITEMS.register("fanqicao_item",
            () -> new Item(new Item.Properties()));

    //药水
    public static final RegistryObject<Item> RED_SPIDER_LILY_POTION = ITEMS.register("red_spider_lily_potion",
            () -> new Item(new Item.Properties()
                    .stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .alwaysEat()
                            .nutrition(0)
                            .saturationMod(0)
                            .effect(() -> new MobEffectInstance(ModEffects.RED_SPIDER_LILY_POTION.get(), 600, 0), 1.0F)
                            .build())){
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
                    pTooltipComponents.add(Component.translatable("item.red_spider_lily_potion.tooltip").withStyle(ChatFormatting.GRAY));
                }
            });

    public static final RegistryObject<Item> STRONG_POTION = ITEMS.register("strong_potion",
            () -> new Item(new Item.Properties()
                    .stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .alwaysEat()
                            .nutrition(0)
                            .saturationMod(0)
                            .effect(() -> new MobEffectInstance(ModEffects.STRONG_SOUL.get(), 300, 0), 1.0F)
                            .build())){
                @Override
                public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
                    pTooltipComponents.add(Component.translatable("item.strong_potion.tooltip").withStyle(ChatFormatting.GRAY));
                    pTooltipComponents.add(Component.translatable("item.strong_potion.tooltip1").withStyle(ChatFormatting.GRAY));
                    pTooltipComponents.add(Component.translatable("item.strong_potion.tooltip2").withStyle(ChatFormatting.GRAY));
                }
            });

    //传送门
    public static final RegistryObject<Item> EXTREME_COLD_SNOWFLAKE = ITEMS.register("extreme_cold_snowflake",()->new EngravingKnifeItem(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("tooltip.kunluncontinent.extreme_cold_snowflake1").withStyle(ChatFormatting.DARK_GRAY));
        }
    });

    public static final RegistryObject<Item> THUNDERREALM_SNOWFLAKE = ITEMS.register("thunderrealm_snowflake",()->new EngravingKnifeItem(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("tooltip.kunluncontinent.extreme_cold_snowflake1").withStyle(ChatFormatting.DARK_GRAY));
        }
    });

    //武魂果实
    public static final RegistryObject<Item> GUOSHI_POHUNQIANG = ITEMS.register("guoshi_pohunqiang",()->new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.pohunqiang));
    public static final RegistryObject<Item> GUOSHI_BAHUANGJI = ITEMS.register("guoshi_bahuangji",()->new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.bahuangji));
    public static final RegistryObject<Item> GUOSHI_QISHAJIAN = ITEMS.register("guoshi_qishajian",()->new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.qishajian));
    public static final RegistryObject<Item> GUOSHI_LEIJINHU = ITEMS.register("guoshi_leijinhu",()->new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.liejinhu));
    public static final RegistryObject<Item> GUOSHI_PANSHIJUYUAN = ITEMS.register("guoshi_panshijuyuan",()->new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.panshijuyuan));
    public static final RegistryObject<Item> GUOSHI_LANYINHUANG = ITEMS.register("guoshi_lanyinhuang",()->new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.lanyinhuang));

    public static final RegistryObject<Item> GUOSHI_TIANSHI = ITEMS.register("guoshi_tianshi", ()-> new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.tianshi));
    public static final RegistryObject<Item> GUOSHI_QIBAOLIULITA = ITEMS.register("guoshi_qibaoliulita", ()-> new WuhunguoshiItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build()).stacksTo(1)).setWuhunname(Wuhunname.qibaoliulita));

    //材料物品（普通物品）
    public static final RegistryObject<Item> EXTREME_COLD_SNOWFLAKE_FRAGMENT = ITEMS.register("extreme_cold_snowflake_fragment",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.extreme_cold_snowflake_fragment.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    //绮罗郁金香
    public static final RegistryObject<Item> QILUO_TULIP = ITEMS.register("qiluo_tulip",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.qiluo_tulip.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    //未知物品
    public static final RegistryObject<Item> UNKNOWN_ITEM = ITEMS.register("unknown_item",()->new Item(new Item.Properties()));

    //海洋之心
    public static final RegistryObject<Item> OCEAN_HEART = ITEMS.register("ocean_heart",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.ocean_heart.tooltip").withStyle(ChatFormatting.DARK_GRAY));
        }
    });

    public static final RegistryObject<Item> ICE_EMPRESS_HEART = ITEMS.register("ice_empress_heart",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.ice_empress_heart.tooltip").withStyle(ChatFormatting.DARK_GRAY));
        }
    });

    public static final RegistryObject<Item> EXTREME_COLD_ESSENCE = ITEMS.register("extreme_cold_essence",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.extreme_cold_essence.tooltip").withStyle(ChatFormatting.DARK_GRAY));
        }
    });

    public static final RegistryObject<Item> RESET_SCROLL = ITEMS.register("reset_scroll",
            () -> new ResetScrollItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GUIDE_BOOK = ITEMS.register("guide_book",()->new GuideBookItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> EXTREME_COLD = ITEMS.register("extreme_cold",()->new Item(new Item.Properties()));

    public static final RegistryObject<Item> DEMON_WHALE_MEDAL = ITEMS.register("demon_whale_medal",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.demon_whale_medal.tooltip").withStyle(ChatFormatting.DARK_GRAY));
        }
    });
    public static final RegistryObject<Item> DEMON_WHALE_BADGE = ITEMS.register("demon_whale_badge",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.demon_whale_badge.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    public static final RegistryObject<Item> LIGHTNING_FRAGMENTS = ITEMS.register("lightning_fragments",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.lightning_fragments.tooltip").withStyle(ChatFormatting.GRAY));
            pTooltipComponents.add(Component.translatable("item.lightning_fragments.tooltip2").withStyle(ChatFormatting.GRAY));
            pTooltipComponents.add(Component.translatable("item.lightning_fragments.tooltip3").withStyle(ChatFormatting.GRAY));
        }
    });

    public static final RegistryObject<Item> DEEPSEA_JINGHUA = ITEMS.register("deepsea_jinghua",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.deepsea_jinghua.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    public static final RegistryObject<Item> EYE_TRANSFORMATION  = ITEMS.register("eye_transformation",()->new EyeTransformationItem(new Item.Properties().stacksTo(1)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.eye_transformation.tooltip").withStyle(ChatFormatting.GRAY));
            pTooltipComponents.add(Component.translatable("item.eye_transformation.tooltip1").withStyle(ChatFormatting.GRAY));
        }
    });

    public static final RegistryObject<Item> EYE_DEEP_SEA = ITEMS.register("eye_deep_sea",()->new EyeDeepSeaItem(new Item.Properties().stacksTo(1)){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.eye_deep_sea.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    public static final RegistryObject<Item> DEEP_SEA_OFFERINGS = ITEMS.register("deep_sea_offerings",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item_deep_sea_offerings_tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    //御寒魂导器
    public static final RegistryObject<Item> LOW_COLD_PROTECTION = ITEMS.register("low_cold_protection",()->new ThermalAmuletItem(new Item.Properties().stacksTo(1).durability(3000),false));
    public static final RegistryObject<Item> MID_COLD_PROTECTION = ITEMS.register("mid_cold_protection",()->new ThermalAmuletItem(new Item.Properties().stacksTo(1).durability(8999),false));
    public static final RegistryObject<Item> HIGH_COLD_PROTECTION = ITEMS.register("high_cold_protection",()->new ThermalAmuletItem(new Item.Properties().stacksTo(1).durability(35888).fireResistant(),false));
    public static final RegistryObject<Item> TOP_COLD_PROTECTION = ITEMS.register("top_cold_protection",()->new ThermalAmuletItem(new Item.Properties().stacksTo(1).fireResistant(),true));

    //魂骨
    public static final RegistryObject<Item> SOUL_BEAST_SKULL = ITEMS.register("soul_beast_skull",()->new BoneItem(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BEAST_BREASTBONE = ITEMS.register("soul_beast_breastbone",()->new BoneItem(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BEAST_LEFT_HAND_BONE = ITEMS.register("soul_beast_left_hand_bone",()->new BoneItem(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BEAST_RIGHT_HAND_BONE = ITEMS.register("soul_beast_right_hand_bone",()->new BoneItem(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BEAST_LEFT_LEG_BONE = ITEMS.register("soul_beast_left_leg_bone",()->new BoneItem(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BEAST_RIGHT_LEG_BONE = ITEMS.register("soul_beast_right_leg_bone",()->new BoneItem(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BEAST_EXTERNAL_APPENDAGES = ITEMS.register("soul_beast_external_appendages",()->new BoneItem(new Item.Properties()));

    //内丹
    public static final RegistryObject<Item> NEIDAN1 = ITEMS.register("neidan1",()->new NeidanItem(new Item.Properties(),1));
    public static final RegistryObject<Item> NEIDAN2 = ITEMS.register("neidan2",()->new NeidanItem(new Item.Properties(),2));
    public static final RegistryObject<Item> NEIDAN3 = ITEMS.register("neidan3",()->new NeidanItem(new Item.Properties(),3));
    public static final RegistryObject<Item> NEIDAN4 = ITEMS.register("neidan4",()->new NeidanItem(new Item.Properties(),4));
    public static final RegistryObject<Item> NEIDAN5 = ITEMS.register("neidan5",()->new NeidanItem(new Item.Properties(),5));
    public static final RegistryObject<Item> NEIDAN6 = ITEMS.register("neidan6",()->new NeidanItem(new Item.Properties(),6));
    public static final RegistryObject<Item> NEIDAN7 = ITEMS.register("neidan7",()->new NeidanItem(new Item.Properties(),7));
    public static final RegistryObject<Item> NEIDAN8 = ITEMS.register("neidan8",()->new NeidanItem(new Item.Properties(),8));
    public static final RegistryObject<Item> NEIDAN9 = ITEMS.register("neidan9",()->new NeidanItem(new Item.Properties(),9));

    //生物蛋
    public static final RegistryObject<Item> ICE_CRYSTAL_SPAWN_EGG = ITEMS.register("ice_crystal_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.ICE_CRYSTAL, 0xD9F3FF, 0x32A4FF, new Item.Properties()));
    public static final RegistryObject<Item> SNOW_DEMON_SPAWN_EGG = ITEMS.register("snow_demon_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.SNOW_DEMON, 0x000000, 0xFFFFFF, new Item.Properties()));
    public static final RegistryObject<Item> DEMONWHALE_SPAWN_EGG = ITEMS.register("demonwhale_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.DEMON_WHALE, 0xB80505, 0x79400B, new Item.Properties()));
    public static final RegistryObject<Item> NPCSOUL_SPAWN_EGG = ITEMS.register("npcsoul_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.PLAYER_NPC, 0xB70565, 0x79454B, new Item.Properties()));
    public static final RegistryObject<Item> EVIL_SOUL_MASTER_EGG = ITEMS.register("evil_soul_master", () -> new ForgeSpawnEggItem(EntityInit.EVIL_SOUL_MASTER, 0xB70565, 0x79454B, new Item.Properties()));
    public static final RegistryObject<Item> LONE_BAMBOO_SPAWN_EGG = ITEMS.register("lone_bamboo_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.LONE_BAMBOO, 0x6A8C3A, 0xC8D9A0, new Item.Properties()));
    public static final RegistryObject<Item> ICE_EMPRESS_SPAWN_EGG = ITEMS.register("ice_empress_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.ICE_EMPRESS, 0xBFE8FF, 0x3A6EA5, new Item.Properties()));

    public static final RegistryObject<Item> THRONE_OF_FROZEN_STONE = ITEMS.register("throne_of_frozen_stone",
            () -> new RecordItem(13, com.TovidY.kunluncontinent.Init.ModSounds.MUSIC_DISC_THRONE_OF_FROZEN_STONE,
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 2000));

    //矿石宝石
    public static final RegistryObject<Item> GRAY_IRON_INGOT = ITEMS.register("gray_iron_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_INGOT = ITEMS.register("cloud_patterned_bronze_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_INGOT = ITEMS.register("red_fire_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_INGOT = ITEMS.register("sunken_silver_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_INGOT = ITEMS.register("cold_hearted_steel_ingot",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_INGOT = ITEMS.register("rinsei_ingot",()->new Item(new Item.Properties()){
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("item.rinsei_ingot.tooltip").withStyle(ChatFormatting.GRAY));
        }
    });

    public static final RegistryObject<Item> RUBY = ITEMS.register("ruby",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> AMETHYST = ITEMS.register("amethyst",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SAPPHIRE = ITEMS.register("sapphire",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> STARLIGHT_STONE = ITEMS.register("starlight_stone",()->new Item(new Item.Properties()));

    //装备
    public static final RegistryObject<Item> GRAY_IRON_HELMET = ITEMS.register("gray_iron_helmet",()->new ModArmorBaseItem(ModArmorMaterials.GRAY_IRON,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_CHESTPLATE = ITEMS.register("gray_iron_chestplate",()->new ModArmorBaseItem(ModArmorMaterials.GRAY_IRON,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_LEGGINGS = ITEMS.register("gray_iron_leggings",()->new ModArmorBaseItem(ModArmorMaterials.GRAY_IRON,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_BOOTS = ITEMS.register("gray_iron_boots",()->new ModArmorBaseItem(ModArmorMaterials.GRAY_IRON,ArmorItem.Type.BOOTS,new Item.Properties()));

    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_HELMET = ITEMS.register("cloud_patterned_bronze_helmet",()->new ModArmorBaseItem(ModArmorMaterials.CLOUD_PATTERNED_BRONZE,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_CHESTPLATE = ITEMS.register("cloud_patterned_bronze_chestplate",()->new ModArmorBaseItem(ModArmorMaterials.CLOUD_PATTERNED_BRONZE,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_LEGGINGS = ITEMS.register("cloud_patterned_bronze_leggings",()->new ModArmorBaseItem(ModArmorMaterials.CLOUD_PATTERNED_BRONZE,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_BOOTS = ITEMS.register("cloud_patterned_bronze_boots",()->new ModArmorBaseItem(ModArmorMaterials.CLOUD_PATTERNED_BRONZE,ArmorItem.Type.BOOTS,new Item.Properties()));

    public static final RegistryObject<Item> RED_FIRE_HELMET = ITEMS.register("red_fire_helmet",()->new ModArmorBaseItem(ModArmorMaterials.RED_FIRE,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_CHESTPLATE = ITEMS.register("red_fire_chestplate",()->new ModArmorBaseItem(ModArmorMaterials.RED_FIRE,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_LEGGINGS = ITEMS.register("red_fire_leggings",()->new ModArmorBaseItem(ModArmorMaterials.RED_FIRE,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_BOOTS = ITEMS.register("red_fire_boots",()->new ModArmorBaseItem(ModArmorMaterials.RED_FIRE,ArmorItem.Type.BOOTS,new Item.Properties()));

    public static final RegistryObject<Item> SUNKEN_SILVER_HELMET = ITEMS.register("sunken_silver_helmet",()->new ModArmorBaseItem(ModArmorMaterials.SUNKEN_SILVER,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_CHESTPLATE = ITEMS.register("sunken_silver_chestplate",()->new ModArmorBaseItem(ModArmorMaterials.SUNKEN_SILVER,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_LEGGINGS = ITEMS.register("sunken_silver_leggings",()->new ModArmorBaseItem(ModArmorMaterials.SUNKEN_SILVER,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_BOOTS = ITEMS.register("sunken_silver_boots",()->new ModArmorBaseItem(ModArmorMaterials.SUNKEN_SILVER,ArmorItem.Type.BOOTS,new Item.Properties()));

    public static final RegistryObject<Item> COLD_HEARTED_STEEL_HELMET = ITEMS.register("cold_hearted_steel_helmet",()->new ModArmorBaseItem(ModArmorMaterials.COLD_HEARTED_STEEL,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_CHESTPLATE = ITEMS.register("cold_hearted_steel_chestplate",()->new ModArmorBaseItem(ModArmorMaterials.COLD_HEARTED_STEEL,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_LEGGINGS = ITEMS.register("cold_hearted_steel_leggings",()->new ModArmorBaseItem(ModArmorMaterials.COLD_HEARTED_STEEL,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_BOOTS = ITEMS.register("cold_hearted_steel_boots",()->new ModArmorBaseItem(ModArmorMaterials.COLD_HEARTED_STEEL,ArmorItem.Type.BOOTS,new Item.Properties()));

    public static final RegistryObject<Item> RINSEI_HELMET = ITEMS.register("rinsei_helmet",()->new ModArmorBaseItem(ModArmorMaterials.RINSEI,ArmorItem.Type.HELMET,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_CHESTPLATE = ITEMS.register("rinsei_chestplate",()->new ModArmorBaseItem(ModArmorMaterials.RINSEI,ArmorItem.Type.CHESTPLATE,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_LEGGINGS = ITEMS.register("rinsei_leggings",()->new ModArmorBaseItem(ModArmorMaterials.RINSEI,ArmorItem.Type.LEGGINGS,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_BOOTS = ITEMS.register("rinsei_boots",()->new ModArmorBaseItem(ModArmorMaterials.RINSEI,ArmorItem.Type.BOOTS,new Item.Properties()));

    //工具
    //武魂武器
    public static final RegistryObject<Item> POHUNQIANG = ITEMS.register("pohunqiang", PohunqiangItem::new);
    public static final RegistryObject<Item> BAHUANGJI = ITEMS.register("bahuangji", BahuangjiItem::new);
    public static final RegistryObject<Item> QISHAJIAN = ITEMS.register("qishajian", QishajianItem::new);

    public static final RegistryObject<Item> GRAY_IRON_SWORD = ITEMS.register("gray_iron_sword",()->new ModSwordBaseItem(ModToolTiers.GRAY_IRON,3,-1.8F,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_PICKAXE = ITEMS.register("gray_iron_pickaxe",()->new PickaxeItem(ModToolTiers.GRAY_IRON,1, -2.0F,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_AXE = ITEMS.register("gray_iron_axe",()->new AxeItem(ModToolTiers.GRAY_IRON,8.0F, -3.0F,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_SHOVEL = ITEMS.register("gray_iron_shovel",()->new ShovelItem(ModToolTiers.GRAY_IRON,1.6F, -2.0F,new Item.Properties()));
    public static final RegistryObject<Item> GRAY_IRON_HOE = ITEMS.register("gray_iron_hoe",()->new HoeItem(ModToolTiers.GRAY_IRON,-2, 0.5F,new Item.Properties()));

    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_SWORD = ITEMS.register("cloud_patterned_bronze_sword",()->new ModSwordBaseItem(ModToolTiers.CLOUD_PATTERNED_BRONZE,5,-1.3F,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_PICKAXE = ITEMS.register("cloud_patterned_bronze_pickaxe",()->new PickaxeItem(ModToolTiers.CLOUD_PATTERNED_BRONZE,4, -1.5F,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_AXE = ITEMS.register("cloud_patterned_bronze_axe",()->new AxeItem(ModToolTiers.CLOUD_PATTERNED_BRONZE,10.0F, -1.9F,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_SHOVEL = ITEMS.register("cloud_patterned_bronze_shovel",()->new ShovelItem(ModToolTiers.CLOUD_PATTERNED_BRONZE,2.8F, -0.8F,new Item.Properties()));
    public static final RegistryObject<Item> CLOUD_PATTERNED_BRONZE_HOE = ITEMS.register("cloud_patterned_bronze_hoe",()->new HoeItem(ModToolTiers.CLOUD_PATTERNED_BRONZE,-1, 1.0F,new Item.Properties()));

    public static final RegistryObject<Item> RED_FIRE_SWORD = ITEMS.register("red_fire_sword",()->new ModSwordBaseItem(ModToolTiers.RED_FIRE,6,-1.0F,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_PICKAXE = ITEMS.register("red_fire_pickaxe",()->new PickaxeItem(ModToolTiers.RED_FIRE,4, -1.1F,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_AXE = ITEMS.register("red_fire_axe",()->new AxeItem(ModToolTiers.RED_FIRE,12.0F, -3.0F,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_SHOVEL = ITEMS.register("red_fire_shovel",()->new ShovelItem(ModToolTiers.RED_FIRE,2.6F, -2.0F,new Item.Properties()));
    public static final RegistryObject<Item> RED_FIRE_HOE = ITEMS.register("red_fire_hoe",()->new HoeItem(ModToolTiers.RED_FIRE,-1, 1.0F,new Item.Properties()));

    public static final RegistryObject<Item> SUNKEN_SILVER_SWORD = ITEMS.register("sunken_silver_sword",()->new ModSwordBaseItem(ModToolTiers.SUNKEN_SILVER,4,-1.5F,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_PICKAXE = ITEMS.register("sunken_silver_pickaxe",()->new PickaxeItem(ModToolTiers.SUNKEN_SILVER,4, -2.0F,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_AXE = ITEMS.register("sunken_silver_axe",()->new AxeItem(ModToolTiers.SUNKEN_SILVER,8.0F, -3.0F,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_SHOVEL = ITEMS.register("sunken_silver_shovel",()->new ShovelItem(ModToolTiers.SUNKEN_SILVER,1.6F, -2.0F,new Item.Properties()));
    public static final RegistryObject<Item> SUNKEN_SILVER_HOE = ITEMS.register("sunken_silver_hoe",()->new HoeItem(ModToolTiers.SUNKEN_SILVER,-2, 0.5F,new Item.Properties()));

    public static final RegistryObject<Item> COLD_HEARTED_STEEL_SWORD = ITEMS.register("cold_hearted_steel_sword",()->new ModSwordBaseItem(ModToolTiers.COLD_HEARTED_STEEL,7,-1.2F,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_PICKAXE = ITEMS.register("cold_hearted_steel_pickaxe",()->new PickaxeItem(ModToolTiers.COLD_HEARTED_STEEL,4, -1.5F,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_AXE = ITEMS.register("cold_hearted_steel_axe",()->new AxeItem(ModToolTiers.COLD_HEARTED_STEEL,10.0F, -1.9F,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_SHOVEL = ITEMS.register("cold_hearted_steel_shovel",()->new ShovelItem(ModToolTiers.COLD_HEARTED_STEEL,2.8F, -0.8F,new Item.Properties()));
    public static final RegistryObject<Item> COLD_HEARTED_STEEL_HOE = ITEMS.register("cold_hearted_steel_hoe",()->new HoeItem(ModToolTiers.COLD_HEARTED_STEEL,-1, 1.0F,new Item.Properties()));

    public static final RegistryObject<Item> RINSEI_SWORD = ITEMS.register("rinsei_sword",()->new ModSwordBaseItem(ModToolTiers.RINSEI,8,-1.0F,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_PICKAXE = ITEMS.register("rinsei_pickaxe",()->new PickaxeItem(ModToolTiers.RINSEI,4, -1.1F,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_AXE = ITEMS.register("rinsei_axe",()->new AxeItem(ModToolTiers.RINSEI,12.0F, -3.0F,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_SHOVEL = ITEMS.register("rinsei_shovel",()->new ShovelItem(ModToolTiers.RINSEI,2.6F, -2.0F,new Item.Properties()));
    public static final RegistryObject<Item> RINSEI_HOE = ITEMS.register("rinsei_hoe",()->new HoeItem(ModToolTiers.RINSEI,-1, 1.0F,new Item.Properties()));

    //丹药类
    public static final RegistryObject<Item> CHUYUAN_DAN = ITEMS.register("chuyuan_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(16).setMinLevel(1).setTier(1));
    public static final RegistryObject<Item> BAICAOLING_DAN = ITEMS.register("baicaoling_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(56).setMinLevel(10).setTier(2));
    public static final RegistryObject<Item> QIANHUABAO_DAN = ITEMS.register("qianhuabao_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(112).setMinLevel(20).setTier(3));
    public static final RegistryObject<Item> WANPOXUAN_DAN = ITEMS.register("wanpoxuan_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(256).setMinLevel(30).setTier(4));
    public static final RegistryObject<Item> SHIFANGJIE_DAN = ITEMS.register("shifangjie_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(512).setMinLevel(40).setTier(5));
    public static final RegistryObject<Item> HUANYUANYIQI_DAN = ITEMS.register("huanyuanyiqi_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(2026).setMinLevel(50).setTier(6));
    public static final RegistryObject<Item> TAIXUPOWANG_DAN = ITEMS.register("taixupowang_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(4096).setMinLevel(60).setTier(7));
    public static final RegistryObject<Item> QIANWANXINGCHEN_DAN = ITEMS.register("qianwanxingchen_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(8192).setMinLevel(70).setTier(8));
    public static final RegistryObject<Item> YIZAICHUANGSHENG_DAN = ITEMS.register("yizhaichuangsheng_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingyan(16384).setMinLevel(80).setTier(9));
    public static final RegistryObject<Item> GUYUAN_DAN = ITEMS.register("guyuan_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setMaxjingshenli(100));
    public static final RegistryObject<Item> FANQI_DAN = ITEMS.register("fanqi_dan",()->new DanYaoItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().build())).setJingshenlibaifenbi(5));

    public static final RegistryObject<Item> DROSS = ITEMS.register("dross",()->new Item(new Item.Properties()));

    //刻刀类
    public static final RegistryObject<Item> IRON_ENGRAVING_KNIFE = ITEMS.register("iron_engravings_knife",()->new EngravingKnifeItem(new Item.Properties().durability(30)));
    public static final RegistryObject<Item> DIAMOND_ENGRAVING_KNIFE = ITEMS.register("diamond_engravings_knife",()->new EngravingKnifeItem(new Item.Properties().durability(100)));

    //丹炉核心
    public static final RegistryObject<Item> LOW_LEVEL_HEXIN = ITEMS.register("low_level_hexin",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> MIDDLE_LEVEL_HEXIN = ITEMS.register("middle_level_hexin",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> HIGH_LEVEL_HEXIN = ITEMS.register("high_level_hexin",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> TOP_LEVEL_HEXIN = ITEMS.register("top_level_hexin",()->new Item(new Item.Properties()));

    //魂环储存器核心
    public static final RegistryObject<Item> LOW_HUNHUAN_STORAGE_CORE = ITEMS.register("low_hunhuan_storage_core",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> MIDDLE_HUNHUAN_STORAGE_CORE = ITEMS.register("middle_hunhuan_storage_core",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> HIGH_HUNHUAN_STORAGE_CORE = ITEMS.register("high_hunhuan_storage_core",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> TOP_HUNHUAN_STORAGE_CORE = ITEMS.register("top_hunhuan_storage_core",()->new Item(new Item.Properties()));

    // 魂环储存器
    public static final RegistryObject<Item> HUNHUAN_STORAGE_ONE = ITEMS.register("hunhuan_storage_one",
            () -> new HunHuanStorageItem(new Item.Properties().stacksTo(1).fireResistant(), 1, 16666));

    public static final RegistryObject<Item> HUNHUAN_STORAGE_TWO = ITEMS.register("hunhuan_storage_two",
            () -> new HunHuanStorageItem(new Item.Properties().stacksTo(1).fireResistant(), 1, 150000));

    public static final RegistryObject<Item> HUNHUAN_STORAGE_THREE = ITEMS.register("hunhuan_storage_three",
            () -> new HunHuanStorageItem(new Item.Properties().stacksTo(1).fireResistant(), 1, 1900000));

    public static final RegistryObject<Item> HUNHUAN_STORAGE_FOUR = ITEMS.register("hunhuan_storage_four",
            () -> new HunHuanStorageItem(new Item.Properties().stacksTo(1).fireResistant(), 1, 33000000));

    public static final RegistryObject<Item> HUNHUAN_STORAGE_FIVE = ITEMS.register("hunhuan_storage_five",
            () -> new HunHuanStorageItem(new Item.Properties().stacksTo(1).fireResistant(), 1, 120000000));


    //聚魂瓶
    public static final RegistryObject<Item> SOUL_GATHERING_BOTTLE_0 = ITEMS.register("soul_gathering_bottle_0",
            () -> new SoulGatheringBottleItem(new Item.Properties().stacksTo(1),1).setMaxnengliang(1024));

    public static final RegistryObject<Item> SOUL_GATHERING_BOTTLE_1 = ITEMS.register("soul_gathering_bottle_1",
            () -> new SoulGatheringBottleItem(new Item.Properties().stacksTo(1),2).setMaxnengliang(2048));

    public static final RegistryObject<Item> SOUL_GATHERING_BOTTLE_2 = ITEMS.register("soul_gathering_bottle_2",
            () -> new SoulGatheringBottleItem(new Item.Properties().stacksTo(1),3).setMaxnengliang(4096));

    public static final RegistryObject<Item> SOUL_GATHERING_BOTTLE_3 = ITEMS.register("soul_gathering_bottle_3",
            () -> new SoulGatheringBottleItem(new Item.Properties().stacksTo(1),4).setMaxnengliang(8192));

    public static final RegistryObject<Item> SOUL_GATHERING_BOTTLE_4 = ITEMS. register("soul_gathering_bottle_4",
            () -> new SoulGatheringBottleItem(new Item.Properties().stacksTo(1),5).setMaxnengliang(16384));

    public static final RegistryObject<Item> FIRST_DECOMPOSITION_GOSSIP      = ITEMS.register("first_decomposition_gossip", () -> new DecompositionItem(new Item.Properties().fireResistant().stacksTo(1),1));
    public static final RegistryObject<Item> TWO_DECOMPOSITION_GOSSIP      = ITEMS.register("two_decomposition_gossip", () -> new DecompositionItem(new Item.Properties().fireResistant().stacksTo(1),2));
    public static final RegistryObject<Item> THREE_DECOMPOSITION_GOSSIP      = ITEMS.register("three_decomposition_gossip", () -> new DecompositionItem(new Item.Properties().fireResistant().stacksTo(1),3));
    public static final RegistryObject<Item> FOUR_DECOMPOSITION_GOSSIP      = ITEMS.register("four_decomposition_gossip", () -> new DecompositionItem(new Item.Properties().fireResistant().stacksTo(1),4));
    public static final RegistryObject<Item> FIVE_DECOMPOSITION_GOSSIP      = ITEMS.register("five_decomposition_gossip", () -> new DecompositionItem(new Item.Properties().fireResistant().stacksTo(1),5));

    public static final RegistryObject<Item> FANGSHANHUNDAOQI_1 = ITEMS.register("fangshanhundaoqi_1",
            () -> new ThunderProtectionItem(new Item.Properties().durability(256).fireResistant(), 1));

    public static final RegistryObject<Item> FANGSHANHUNDAOQI_2 = ITEMS.register("fangshanhundaoqi_2",
            () -> new ThunderProtectionItem(new Item.Properties().durability(512).fireResistant(), 2));

    public static final RegistryObject<Item> FANGSHANHUNDAOQI_3 = ITEMS.register("fangshanhundaoqi_3",
            () -> new ThunderProtectionItem(new Item.Properties().durability(1024).fireResistant(), 3));

    public static final RegistryObject<Item> FANGSHANHUNDAOQI_4 = ITEMS.register("fangshanhundaoqi_4",
            () -> new ThunderProtectionItem(new Item.Properties().durability(2048).fireResistant(), 4));

    public static final RegistryObject<Item> FANGSHANHUNDAOQI_5 = ITEMS.register("fangshanhundaoqi_5",
            () -> new ThunderProtectionItem(new Item.Properties().durability(4096).fireResistant(), 5));

    //魂技
    //破魂枪
    //八荒戟
    //裂金虎
    public static final RegistryObject<SkillLeijinhu1> SKILL_LEIJINHU_1 = ITEMS.register("skill_leijinhu_1", SkillLeijinhu1::new);
    //磐石巨猿
    public static final RegistryObject<SkillPanshijuyuan1> SKILL_PANSHIJUYUAN_1 = ITEMS.register("skill_panshijuyuan_1", SkillPanshijuyuan1::new);

    public static final RegistryObject<SkillPoleVault> SKILL_POLE_VAULT =
            ITEMS.register("skill_pole_vault", SkillPoleVault::new);

    // ==================================================================================
    //  【新式·声明式武魂】天使
    //
    //  这一个块 = 以前散在 5 个地方的 36 行样板：
    //    · 9 个 ITEMS.register(...) 字段
    //    · HUNJILIST 的 9 行 add
    //    · SkillLibrary 的 9 行 register
    //    · 觉醒池 wuhunListsnameall（天使本来就不进池，这里不需要）
    //    · 语言文件的 9 行技能名
    //  新增武魂照抄这一段即可，具体见 WuhunDef / WuhunRegistry 的类注释。
    // ==================================================================================
    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_TIANSHI =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("tianshi", Wuhunname.tianshi,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.SPECIAL, "§e")
                    .skill(1, "圣光斩", SkillTianshi1::new)
                    .skill(2, "天使之翼", SkillTianshi2::new)
                    .skill(3, "圣愈之光", SkillTianshi3::new)
                    .skill(4, "审判之矛", SkillTianshi4::new)
                    .skill(5, "神圣庇护", SkillTianshi5::new)
                    .skill(6, "圣光锁链", SkillTianshi6::new)
                    .skill(7, "武魂真身", SkillTianshi7::new)
                    .skill(8, "圣裁之域", SkillTianshi8::new)
                    .skill(9, "终焉救赎", SkillTianshi9::new)
                    // 天使走自己的 10% 独立觉醒，不进普通池（否则等于抽两次）
                    .independentAwaken()
                    .build();

    // ==================================================================================
    //  【新式·声明式武魂】七宝琉璃塔 —— 第一个纯辅助武魂
    //
    //  · 获取与普通武魂一致（普通觉醒池 + 武魂精华），不走 independentAwaken；
    //  · 特殊成长机制（吸环属性大幅削减 → 折算最大精神力返还 / 等级死锁 79 级）
    //    见 QibaoliuliWuhun；
    //  · 开启武魂时背后渲染宝塔虚影（QibaoliulitaPhantomRenderer，GeckoLib 3D 模型）。
    // ==================================================================================
    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_QIBAOLIULITA =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("qibaoliulita", Wuhunname.qibaoliulita,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.SUPPORT, "§b")
                    .skill(1, "一曰力", SkillQibao1::new)
                    .skill(2, "二曰速", SkillQibao2::new)
                    .skill(3, "三曰魂", SkillQibao3::new)
                    .skill(4, "四曰防", SkillQibao4::new)
                    .skill(5, "五曰攻", SkillQibao5::new)
                    .skill(6, "六曰增", SkillQibao6::new)
                    .skill(7, "七宝真身", SkillQibao7::new)
                    .skill(8, "九宝神光护体", SkillQibao8::new)
                    .skill(9, "九宝无敌神光", SkillQibao9::new)
                    .build();

    public record SkillVariantEntry(RegistryObject<? extends BaseSkillItem> skill,
                                    RegistryObject<? extends BaseSkillItem> iconSource) {}

    public static final ArrayList<SkillVariantEntry> SKILL_VARIANTS = new ArrayList<>();

    private static RegistryObject<BaseSkillItem> skillVariant(String id,
                                                              RegistryObject<? extends BaseSkillItem> iconSource,
                                                              SkillSpec spec) {
        RegistryObject<BaseSkillItem> reg = ITEMS.register(id, () -> new LambdaSkillItem(spec));
        SKILL_VARIANTS.add(new SkillVariantEntry(reg, iconSource));
        return reg;
    }

    // ---- 裂金虎 · 第一魂技（金色/雷光/虎爪系） ----
    /** 金牙连斩：对面前最近的敌人连续撕抓三下（瞬发，短冷却）。 */
    public static final RegistryObject<BaseSkillItem> SKILL_LEIJINHU_1B = skillVariant("skill_leijinhu_1b", SKILL_LEIJINHU_1,
            new SkillSpec("skill.leijinhu.one.b.description", 90f, 1.1f, 0, 120,
                    (level, player, power, dmg) -> {
                        Vec3 look = player.getLookAngle();
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(5.0)),
                                e -> e != player && e.isAlive()
                                        && e.position().subtract(player.position()).normalize().dot(look) > 0.2);
                        if (targets.isEmpty()) return;
                        targets.sort(Comparator.comparingDouble(player::distanceToSqr));
                        LivingEntity target = targets.get(0);

                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.6;
                        if (fx != null) {
                            fx.budget(900);
                            Vec3 origin = player.getEyePosition().add(0, -0.3, 0);
                            Vec3 right = ParticleFx.ortho(look);
                            for (int i = 0; i < 3; i++) {
                                Vec3 c = origin.add(look.scale(0.8 + i * 0.55));
                                fx.slash(ParticleTypes.CRIT, c, look, right, 1.6, 120, 3, rot + i * 0.35);
                                fx.slash(ParticleTypes.ELECTRIC_SPARK, c, look, right, 1.4, 120, 2, rot + i * 0.35);
                            }
                            fx.burst(ParticleTypes.WAX_ON,
                                    target.position().add(0, target.getBbHeight() * 0.5, 0), 20, 0.7, true);
                        }
                        for (int i = 0; i < 3; i++) {
                            target.hurt(player.damageSources().playerAttack(player), dmg * 0.4f);
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.3f);
                    }));

    /** 虎跃：向视线方向猛扑，对沿途敌人造成伤害并击退。 */
    public static final RegistryObject<BaseSkillItem> SKILL_LEIJINHU_1C = skillVariant("skill_leijinhu_1c", SKILL_LEIJINHU_1,
            new SkillSpec("skill.leijinhu.one.c.description", 110f, 1.5f, 0, 200,
                    (level, player, power, dmg) -> {
                        Vec3 look = player.getLookAngle();
                        player.setDeltaMovement(look.x * 1.7, 0.28, look.z * 1.7);
                        player.hurtMarked = true;

                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.5;
                        Vec3 origin = player.getEyePosition().add(0, -0.3, 0);
                        if (fx != null) {
                            fx.budget(900);
                            fx.spiralAround(ParticleTypes.WAX_ON, origin, look, 0.3, 1.1, 6.0, 2.0, rot, 60, 0.05);
                            fx.burst(ParticleTypes.GLOW, origin.add(look.scale(2.0)), 24, 0.8, true);
                        }
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(3.0)).expandTowards(look.scale(3.0)),
                                e -> e != player && e.isAlive() && player.distanceTo(e) <= 5.0);
                        for (LivingEntity t : targets) {
                            t.hurt(player.damageSources().playerAttack(player), dmg);
                            t.knockback(0.6, player.getX() - t.getX(), player.getZ() - t.getZ());
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0f, 1.4f);
                    }));

    /** 噬金：扑咬最近的敌人，造成伤害并按伤害的一半回复自身生命。 */
    public static final RegistryObject<BaseSkillItem> SKILL_LEIJINHU_1D = skillVariant("skill_leijinhu_1d", SKILL_LEIJINHU_1,
            new SkillSpec("skill.leijinhu.one.d.description", 120f, 1.2f, 10, 240,
                    (level, player, power, dmg) -> {
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(3.5)),
                                e -> e != player && e.isAlive());
                        if (targets.isEmpty()) return;
                        targets.sort(Comparator.comparingDouble(player::distanceToSqr));
                        LivingEntity target = targets.get(0);

                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.4;
                        if (fx != null) {
                            fx.budget(700);
                            fx.spiral(ParticleTypes.WAX_ON, target.position(), ParticleFx.Axis.Y,
                                    0.4, 0.2, target.getBbHeight(), 1.5, rot, 30, 0.03);
                            fx.line(ParticleTypes.GLOW,
                                    target.position().add(0, target.getBbHeight() * 0.5, 0),
                                    player.getEyePosition(), 0.35, 0.05, 0.12, Vec3.ZERO);
                            fx.burst(ParticleTypes.CRIT,
                                    target.position().add(0, target.getBbHeight() * 0.5, 0), 18, 0.7, true);
                        }
                        target.hurt(player.damageSources().playerAttack(player), dmg);
                        player.heal(dmg * 0.5f);
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.FOX_BITE, SoundSource.PLAYERS, 1.1f, 0.9f);
                    }));

    /** 虎爪裂地：向面前连续撕出三道裂地爪痕，对正面扇形敌人造成伤害并短暂减速。 */
    public static final RegistryObject<BaseSkillItem> SKILL_LEIJINHU_1E = skillVariant("skill_leijinhu_1e", SKILL_LEIJINHU_1,
            new SkillSpec("skill.leijinhu.one.e.description", 130f, 1.7f, 20, 260,
                    (level, player, power, dmg) -> {
                        Vec3 look = player.getLookAngle();
                        Vec3 origin = player.position().add(0, 0.15, 0);
                        Vec3 right = ParticleFx.ortho(look);
                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.4;
                        if (fx != null) {
                            fx.budget(1300);
                            for (int i = 0; i < 3; i++) {
                                Vec3 c = origin.add(look.scale(1.4 + i * 1.3));
                                fx.slash(ParticleTypes.CRIT, c, look, right, 2.2, 140, 3, rot + i * 0.3);
                                fx.slash(ParticleTypes.ELECTRIC_SPARK, c, look, right, 2.0, 140, 2, rot + i * 0.3);
                            }
                            fx.line(ParticleTypes.WAX_ON, origin, origin.add(look.scale(5.0)), 0.4, 0.08, 0.1, Vec3.ZERO);
                            fx.bloom(ParticleTypes.GLOW, origin.add(look.scale(4.0)), 18, 1.2, 0.1);
                        }
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(4.0)).expandTowards(look.scale(3.0)),
                                e -> e != player && e.isAlive()
                                        && e.position().subtract(player.position()).normalize().dot(look) > 0.3);
                        for (LivingEntity t : targets) {
                            t.hurt(player.damageSources().playerAttack(player), dmg);
                            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.2f, 0.8f);
                    }));

    // ---- 磐石巨猿 · 第一魂技（岩土/巨力系） ----

    /** 崩拳：对面前最近的敌人打出一记重拳，造成高额伤害并猛击退。 */
    public static final RegistryObject<BaseSkillItem> SKILL_PANSHIJUYUAN_1B = skillVariant("skill_panshijuyuan_1b", SKILL_PANSHIJUYUAN_1,
            new SkillSpec("skill.panshijuyuan.one.b.description", 100f, 1.6f, 0, 140,
                    (level, player, power, dmg) -> {
                        Vec3 look = player.getLookAngle();
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(3.5)),
                                e -> e != player && e.isAlive()
                                        && e.position().subtract(player.position()).normalize().dot(look) > 0.2);
                        BlockParticleOption stone = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.45;
                        Vec3 origin = player.getEyePosition().add(0, -0.35, 0);
                        if (fx != null) {
                            fx.budget(800);
                            fx.slash(stone, origin.add(look.scale(1.2)), look, ParticleFx.ortho(look), 1.8, 130, 3, rot);
                            fx.slash(ParticleTypes.CAMPFIRE_COSY_SMOKE, origin.add(look.scale(1.2)), look,
                                    ParticleFx.ortho(look), 1.6, 130, 2, rot + 0.2);
                        }
                        if (!targets.isEmpty()) {
                            targets.sort(Comparator.comparingDouble(player::distanceToSqr));
                            LivingEntity target = targets.get(0);
                            target.hurt(player.damageSources().playerAttack(player), dmg);
                            target.push(look.x * 1.1, 0.35, look.z * 1.1);
                            target.hurtMarked = true;
                            if (fx != null) {
                                fx.burst(stone, target.position().add(0, target.getBbHeight() * 0.5, 0), 22, 0.8, true);
                                fx.shockRing(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.position(), 2.2, 0.4, 26);
                            }
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.2f, 0.7f);
                    }));

    /** 石刺：在面前唤出成排石刺，对直线上的敌人造成伤害并大幅减速。 */
    public static final RegistryObject<BaseSkillItem> SKILL_PANSHIJUYUAN_1C = skillVariant("skill_panshijuyuan_1c", SKILL_PANSHIJUYUAN_1,
            new SkillSpec("skill.panshijuyuan.one.c.description", 115f, 1.5f, 20, 220,
                    (level, player, power, dmg) -> {
                        Vec3 look = player.getLookAngle();
                        Vec3 origin = player.position().add(0, 0.1, 0);
                        BlockParticleOption stone = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.5;
                        if (fx != null) {
                            fx.budget(1400);
                            for (int row = 1; row <= 3; row++) {
                                Vec3 c = origin.add(look.scale(row * 1.8));
                                fx.pillars(stone, c, 1.6, 3, 1.8 + row * 0.3, rot + row * 0.4);
                            }
                            fx.circle(stone, origin, ParticleFx.Axis.Y, 1.2, 14, rot, 0.04);
                        }
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(3.0)).expandTowards(look.scale(6.0)),
                                e -> e != player && e.isAlive()
                                        && e.position().subtract(player.position()).normalize().dot(look) > 0.35);
                        for (LivingEntity t : targets) {
                            t.hurt(player.damageSources().playerAttack(player), dmg);
                            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.2f, 0.7f);
                    }));

    /** 石波：向面前推出一道石浪，对宽 3 格长 7 格内的敌人造成伤害并击退。 */
    public static final RegistryObject<BaseSkillItem> SKILL_PANSHIJUYUAN_1D = skillVariant("skill_panshijuyuan_1d", SKILL_PANSHIJUYUAN_1,
            new SkillSpec("skill.panshijuyuan.one.d.description", 125f, 1.4f, 30, 260,
                    (level, player, power, dmg) -> {
                        Vec3 look = player.getLookAngle();
                        Vec3 side = ParticleFx.ortho(look);
                        Vec3 origin = player.position().add(0, 0.25, 0);
                        BlockParticleOption stone = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState());
                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.5;
                        if (fx != null) {
                            fx.budget(1500);
                            fx.wave(stone, origin, look, side, 7.0, 0.9, 1.5, rot, 80, 0.15);
                            fx.wave(ParticleTypes.CAMPFIRE_COSY_SMOKE, origin.add(0, 0.2, 0), look, side, 7.0, 0.7, 1.5, rot, 40, 0.15);
                            fx.burst(stone, origin.add(look.scale(1.0)), 20, 0.8, true);
                        }
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(SkillTuning.range(3.5)).expandTowards(look.scale(7.0)),
                                e -> e != player && e.isAlive()
                                        && e.position().subtract(player.position()).normalize().dot(look) > 0.4);
                        for (LivingEntity t : targets) {
                            t.hurt(player.damageSources().playerAttack(player), dmg);
                            t.push(look.x * 0.8, 0.4, look.z * 0.8);
                            t.hurtMarked = true;
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 0.6f);
                    }));

    /** 磐石之怒：怒吼获得力量 2 与抗性 1，持续 15 秒（纯增益，无伤害）。 */
    public static final RegistryObject<BaseSkillItem> SKILL_PANSHIJUYUAN_1E = skillVariant("skill_panshijuyuan_1e", SKILL_PANSHIJUYUAN_1,
            new SkillSpec("skill.panshijuyuan.one.e.description", 105f, 0f, 10, 300,
                    (level, player, power, dmg) -> {
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 0));
                        BlockParticleOption stone = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
                        ParticleFx fx = ParticleFx.of(level, player);
                        double rot = level.getGameTime() * 0.3;
                        Vec3 base = player.position();
                        if (fx != null) {
                            fx.budget(1600);
                            fx.dome(stone, base, 2.2, 3, 14);
                            fx.pillars(ParticleTypes.CAMPFIRE_COSY_SMOKE, base, 2.6, 8, 2.6, rot);
                            fx.spiral(ParticleTypes.WHITE_ASH, base.add(0, 0.2, 0), ParticleFx.Axis.Y,
                                    2.4, 0.4, 2.6, 1.8, rot, 50, 0.06);
                            fx.burst(ParticleTypes.GLOW, base.add(0, 1.2, 0), 24, 0.8, true);
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.2f, 0.8f);
                    }));

    //占位物品
    public static final RegistryObject<Item> ATTRIBUTE_BUTTON = ITEMS.register("attribute_button",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SOUL_BONE_BUTTON = ITEMS.register("soul_bone_button",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> HUNHUAN_BUTTON = ITEMS.register("hunhuan_button",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SHENKAO_BUTTON = ITEMS.register("shenkao_button",()->new Item(new Item.Properties()));
    // 属性点面板页签图标（先复用魂骨按钮贴图，后续可换）
    public static final RegistryObject<Item> POINT_BUTTON = ITEMS.register("point_button",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** 阵营面板页签图标 + 「盟约木棍」本体（右键生物拉入同盟，见 AllyWandItem）。 */
    public static final RegistryObject<Item> ALLY_WAND = ITEMS.register("ally_wand",
            () -> new com.TovidY.kunluncontinent.item.klitem.AllyWandItem(new Item.Properties()));

    /** 七宝琉璃塔·常增幅名单木棍（七宝专属面板里领取，右键玩家加入名单）。 */
    public static final RegistryObject<Item> QIBAO_WAND = ITEMS.register("qibao_wand",
            () -> new com.TovidY.kunluncontinent.item.klitem.QibaoWandItem(new Item.Properties()));

    //硬币
    public static final RegistryObject<Item> GOLDEN_SOUL_COIN = ITEMS.register("golden_soul_coin",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> SILVER_SOUL_COIN = ITEMS.register("silver_soul_coin",()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> COPPER_SOUL_COIN = ITEMS.register("copper_soul_coin",()->new Item(new Item.Properties()));

    //钱袋
    public static final RegistryObject<Item> SMALL_MONEY_BAG = ITEMS.register("small_money_bag",
            () -> new MoneyBagItem(new Item.Properties().stacksTo(64), MoneyBagLootTable.BagType.SMALL));
    public static final RegistryObject<Item> MIDDLE_MONEY_BAG = ITEMS.register("middle_money_bag",
            () -> new MoneyBagItem(new Item.Properties().stacksTo(64), MoneyBagLootTable.BagType.MIDDLE));
    public static final RegistryObject<Item> BIG_MONEY_BAG = ITEMS.register("big_money_bag",
            () -> new MoneyBagItem(new Item.Properties().stacksTo(64), MoneyBagLootTable.BagType.BIG));


    public static ArrayList<RegistryObject<Item>> BAGLIST = new ArrayList<>();
    static {
        BAGLIST.add(SMALL_MONEY_BAG);
        BAGLIST.add(MIDDLE_MONEY_BAG);
        BAGLIST.add(BIG_MONEY_BAG);
    }

    public static ArrayList<RegistryObject<Item>> COINLIST = new ArrayList<>();
    static {
        COINLIST.add(GOLDEN_SOUL_COIN);
        COINLIST.add(SILVER_SOUL_COIN);
        COINLIST.add(COPPER_SOUL_COIN);
    }

    public static ArrayList<RegistryObject<Item>> KLBUTTON = new ArrayList<>();
    static {
        KLBUTTON.add(ATTRIBUTE_BUTTON);
        KLBUTTON.add(SOUL_BONE_BUTTON);
        KLBUTTON.add(HUNHUAN_BUTTON);
        KLBUTTON.add(SHENKAO_BUTTON);
        KLBUTTON.add(POINT_BUTTON);
        KLBUTTON.add(ALLY_WAND);
        KLBUTTON.add(QIBAO_WAND);
    }

    public static ArrayList<RegistryObject<Item>> JUHUNPING = new ArrayList<>();
    static {
        JUHUNPING.add(SOUL_GATHERING_BOTTLE_0);
        JUHUNPING.add(SOUL_GATHERING_BOTTLE_1);
        JUHUNPING.add(SOUL_GATHERING_BOTTLE_2);
        JUHUNPING.add(SOUL_GATHERING_BOTTLE_3);
        JUHUNPING.add(SOUL_GATHERING_BOTTLE_4);
    }

    // ==================================================================================
    //  【声明式武魂】破魂枪 / 八荒戟 / 裂金虎 / 磐石巨猿
    //
    //  迁移自老的「9 个字段 + HUNJILIST 9 行 + SkillLibrary 9 行 + lang 9 行」。
    //  · skillAs(...) 手写物品 id —— 老 id（skill_pohun_1 这类）不能改，改了存档里的旧物品变空气
    //  · skillRef(...) 接管一个已注册的魂技（裂金虎/磐石巨猿的第一魂技还要被变体当图标来源）
    //  · extraSkill(...) 把变体挂进随机池（它们由 skillVariant 注册、模型走 SKILL_VARIANTS）
    // ==================================================================================

    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_POHUNQIANG =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("pohunqiang", Wuhunname.pohunqiang,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.WEAPON, "§c")
                    .skillAs("skill_pohun_1", 1, "破魂枪", SkillPohun1::new)
                    .skillAs("skill_pohun_2", 2, "枪芒", SkillPohun2::new)
                    .skillAs("skill_pohun_3", 3, "破甲", SkillPohun3::new)
                    .skillAs("skill_pohun_4", 4, "贯日", SkillPohun4::new)
                    .skillAs("skill_pohun_5", 5, "碎星", SkillPohun5::new)
                    .skillAs("skill_pohun_6", 6, "巨枪", SkillPohun6::new)
                    .skillAs("skill_pohun_7", 7, "武魂真身", SkillPohun7::new)
                    .skillAs("skill_pohun_8", 8, "裂空", SkillPohun8::new)
                    .skillAs("skill_pohun_9", 9, "弑神", SkillPohun9::new)
                    .build();

    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_BAHUANGJI =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("bahuangji", Wuhunname.bahuangji,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.WEAPON, "§c")
                    .skillAs("skill_bahuang_1", 1, "八荒戟", SkillBahuang1::new)
                    .skillAs("skill_bahuang_2", 2, "横扫", SkillBahuang2::new)
                    .skillAs("skill_bahuang_3", 3, "劈山", SkillBahuang3::new)
                    .skillAs("skill_bahuang_4", 4, "断江", SkillBahuang4::new)
                    .skillAs("skill_bahuang_5", 5, "镇岳", SkillBahuang5::new)
                    .skillAs("skill_bahuang_6", 6, "破军", SkillBahuang6::new)
                    .skillAs("skill_bahuang_7", 7, "武魂真身", SkillBahuang7::new)
                    .skillAs("skill_bahuang_8", 8, "降雷", SkillBahuang8::new)
                    .skillAs("skill_bahuang_9", 9, "八荒寂灭", SkillBahuang9::new)
                    .build();

    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_LEIJINHU =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("liejinhu", Wuhunname.liejinhu,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.BEAST, "§c")
                    .skillRef(1, "横爪", SKILL_LEIJINHU_1)
                    .extraSkill(1, SKILL_LEIJINHU_1B, SKILL_LEIJINHU_1C, SKILL_LEIJINHU_1D, SKILL_LEIJINHU_1E)
                    .skillAs("skill_leijinhu_2", 2, "虎啸", SkillLeijinhu2::new)
                    .skillAs("skill_leijinhu_3", 3, "裂石", SkillLeijinhu3::new)
                    .skillAs("skill_leijinhu_4", 4, "碎金", SkillLeijinhu4::new)
                    .skillAs("skill_leijinhu_5", 5, "扑杀", SkillLeijinhu5::new)
                    .skillAs("skill_leijinhu_6", 6, "啸月", SkillLeijinhu6::new)
                    .skillAs("skill_leijinhu_7", 7, "武魂真身", SkillLeijinhu7::new)
                    .skillAs("skill_leijinhu_8", 8, "裂天", SkillLeijinhu8::new)
                    .skillAs("skill_leijinhu_9", 9, "猛虎破界", SkillLeijinhu9::new)
                    .build();

    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_PANSHIJUYUAN =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("panshijuyuan", Wuhunname.panshijuyuan,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.BEAST, "§c")
                    .skillRef(1, "重击", SKILL_PANSHIJUYUAN_1)
                    .extraSkill(1, SKILL_PANSHIJUYUAN_1B, SKILL_PANSHIJUYUAN_1C, SKILL_PANSHIJUYUAN_1D, SKILL_PANSHIJUYUAN_1E)
                    .skillAs("skill_panshijuyuan_2", 2, "石肤", SkillPanshijuyuan2::new)
                    .skillAs("skill_panshijuyuan_3", 3, "震地", SkillPanshijuyuan3::new)
                    .skillAs("skill_panshijuyuan_4", 4, "搬山", SkillPanshijuyuan4::new)
                    .skillAs("skill_panshijuyuan_5", 5, "撼地", SkillPanshijuyuan5::new)
                    .skillAs("skill_panshijuyuan_6", 6, "裂地", SkillPanshijuyuan6::new)
                    .skillAs("skill_panshijuyuan_7", 7, "武魂真身", SkillPanshijuyuan7::new)
                    .skillAs("skill_panshijuyuan_8", 8, "撼岳", SkillPanshijuyuan8::new)
                    .skillAs("skill_panshijuyuan_9", 9, "不周倾", SkillPanshijuyuan9::new)
                    .build();

    // ==================================================================================
    //  【声明式武魂】七杀剑（器武魂，1~9 魂技齐全）
    // ==================================================================================
    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_QISHAJIAN =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("qishajian", Wuhunname.qishajian,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.WEAPON, "\u00a7c")
                    .skill(1, "七杀剑", SkillQisha1::new)
                    .skill(2, "血刃斩", SkillQisha2::new)
                    .skill(3, "七杀步", SkillQisha3::new)
                    .skill(4, "七杀印记", SkillQisha4::new)
                    .skill(5, "断魂刺", SkillQisha5::new)
                    .skill(6, "七杀剑阵", SkillQisha6::new)
                    .skill(7, "七杀真身", SkillQisha7::new)
                    .skill(8, "七绝斩", SkillQisha8::new)
                    .skill(9, "七杀·灭魂", SkillQisha9::new)
                    .build();

    public static final com.TovidY.kunluncontinent.item.wuhun.WuhunDef WUHUN_LANYINHUANG =
            com.TovidY.kunluncontinent.item.wuhun.WuhunRegistry
                    .define("lanyinhuang", Wuhunname.lanyinhuang,
                            com.TovidY.kunluncontinent.item.wuhun.WuhunDef.Category.BEAST, "§a")
                    .skill(1, "缠绕", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin1::new)
                    .skill(2, "穿刺", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin2::new)
                    .skill(3, "蛛网束缚", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin3::new)
                    .skill(4, "蓝银突刺阵", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin4::new)
                    .skill(5, "蓝银霸皇枪", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin5::new)
                    .skill(6, "寄生种子", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin6::new)
                    .skill(7, "蓝银真身", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin7::new)
                    .skill(8, "蓝银邪魔镜之灭", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin8::new)
                    .skill(9, "蓝银天青龙之魂", com.TovidY.kunluncontinent.item.baseskillist.lanyinhuang.SkillLanyin9::new)
                    .build();

    public static ArrayList<RegistryObject<? extends Item>> HUNJILIST = new ArrayList<>();
    static {
        HUNJILIST.add(SKILL_LEIJINHU_1);
        HUNJILIST.add(SKILL_PANSHIJUYUAN_1);
        HUNJILIST.add(SKILL_POLE_VAULT);
    }

    public static ArrayList<RegistryObject<Item>> DUANZAOMOBAN = new ArrayList<>();
    static {
        DUANZAOMOBAN.add(RINSEI_FORGING_TEMPLATE);
    }

    public static ArrayList<RegistryObject<Item>> WUHUNGUOSHI = new ArrayList<>();
    static {
        WUHUNGUOSHI.add(GUOSHI_POHUNQIANG);
        WUHUNGUOSHI.add(GUOSHI_BAHUANGJI);
        WUHUNGUOSHI.add(GUOSHI_LEIJINHU);
        WUHUNGUOSHI.add(GUOSHI_PANSHIJUYUAN);
        WUHUNGUOSHI.add(GUOSHI_TIANSHI);
        WUHUNGUOSHI.add(GUOSHI_QIBAOLIULITA);
        WUHUNGUOSHI.add(GUOSHI_QISHAJIAN);
        WUHUNGUOSHI.add(GUOSHI_LANYINHUANG);
    }

    public static ArrayList<RegistryObject<Item>> NORMALITEMSLIST = new ArrayList<>();
    static {

        NORMALITEMSLIST.add(EXTREME_COLD_SNOWFLAKE_FRAGMENT);
        NORMALITEMSLIST.add(RESET_SCROLL);
        NORMALITEMSLIST.add(GUIDE_BOOK);
        NORMALITEMSLIST.add(EXTREME_COLD);
        NORMALITEMSLIST.add(DEMON_WHALE_MEDAL);
        NORMALITEMSLIST.add(DEMON_WHALE_BADGE);

        NORMALITEMSLIST.add(QILUO_TULIP);

        NORMALITEMSLIST.add(OCEAN_HEART);
        NORMALITEMSLIST.add(ICE_EMPRESS_HEART);

        NORMALITEMSLIST.add(DEEPSEA_JINGHUA);
        NORMALITEMSLIST.add(EXTREME_COLD_ESSENCE);

        NORMALITEMSLIST.add(LIGHTNING_FRAGMENTS);

        NORMALITEMSLIST.add(EYE_TRANSFORMATION);
        NORMALITEMSLIST.add(EYE_DEEP_SEA);

        NORMALITEMSLIST.add(DEEP_SEA_OFFERINGS);

        NORMALITEMSLIST.add(SUNKEN_SILVER_EMPRESS_CROWN);
        NORMALITEMSLIST.add(ICE_EMPRESS_CROWN);
    }

    public static ArrayList<RegistryObject<Item>> SPAWNEGGLIST = new ArrayList<>();
    static {
        SPAWNEGGLIST.add(ICE_CRYSTAL_SPAWN_EGG);
        SPAWNEGGLIST.add(SNOW_DEMON_SPAWN_EGG);
        SPAWNEGGLIST.add(DEMONWHALE_SPAWN_EGG);
        SPAWNEGGLIST.add(NPCSOUL_SPAWN_EGG);
        SPAWNEGGLIST.add(EVIL_SOUL_MASTER_EGG);
        SPAWNEGGLIST.add(LONE_BAMBOO_SPAWN_EGG);
        SPAWNEGGLIST.add(ICE_EMPRESS_SPAWN_EGG);
    }

    public static ArrayList<RegistryObject<Item>> HUNGULIST = new ArrayList<>();
    static {
        HUNGULIST.add(SOUL_BEAST_SKULL);
        HUNGULIST.add(SOUL_BEAST_BREASTBONE);
        HUNGULIST.add(SOUL_BEAST_LEFT_HAND_BONE);
        HUNGULIST.add(SOUL_BEAST_RIGHT_HAND_BONE);
        HUNGULIST.add(SOUL_BEAST_LEFT_LEG_BONE);
        HUNGULIST.add(SOUL_BEAST_RIGHT_LEG_BONE);
        HUNGULIST.add(SOUL_BEAST_EXTERNAL_APPENDAGES);

        HUNGULIST.add(FIRST_DECOMPOSITION_GOSSIP);
        HUNGULIST.add(TWO_DECOMPOSITION_GOSSIP);
        HUNGULIST.add(THREE_DECOMPOSITION_GOSSIP);
        HUNGULIST.add(FOUR_DECOMPOSITION_GOSSIP);
        HUNGULIST.add(FIVE_DECOMPOSITION_GOSSIP);

        HUNGULIST.add(FANGSHANHUNDAOQI_1);
        HUNGULIST.add(FANGSHANHUNDAOQI_2);
        HUNGULIST.add(FANGSHANHUNDAOQI_3);
        HUNGULIST.add(FANGSHANHUNDAOQI_4);
        HUNGULIST.add(FANGSHANHUNDAOQI_5);
    }

    public static final List<RegistryObject<Item>> THUNDER_PROTECTION_LIST = List.of(
            FANGSHANHUNDAOQI_1, FANGSHANHUNDAOQI_2, FANGSHANHUNDAOQI_3, FANGSHANHUNDAOQI_4, FANGSHANHUNDAOQI_5
    );

    public static ArrayList<RegistryObject<Item>> COLDPROTECTIONLIST = new ArrayList<>();
    static {
        COLDPROTECTIONLIST.add(LOW_COLD_PROTECTION);
        COLDPROTECTIONLIST.add(MID_COLD_PROTECTION);
        COLDPROTECTIONLIST.add(HIGH_COLD_PROTECTION);
        COLDPROTECTIONLIST.add(TOP_COLD_PROTECTION);
    }

    public static ArrayList<RegistryObject<Item>> HEXIN = new ArrayList<>();
    static {
        HEXIN.add(LOW_LEVEL_HEXIN);
        HEXIN.add(MIDDLE_LEVEL_HEXIN);
        HEXIN.add(HIGH_LEVEL_HEXIN);
        HEXIN.add(TOP_LEVEL_HEXIN);
    }

    public static ArrayList<RegistryObject<Item>> CAOYAOLIST = new ArrayList<>();
    static {
        CAOYAOLIST.add(RED_SPIDER_LILY_ITEM);
        CAOYAOLIST.add(GUYUANCAO_ITEM);
        CAOYAOLIST.add(FANQICAO_ITEM);
    }

    public static ArrayList<RegistryObject<Item>> SEEDSLIST = new ArrayList<>();
    static {
        SEEDSLIST.add(RED_SPIDER_SEEDS);
        SEEDSLIST.add(GUYUANCAO_SEEDS);
        SEEDSLIST.add(FANQICAO_SEEDS);
    }

    public static ArrayList<RegistryObject<Item>> PUTONGITEM = new ArrayList<>();
    static {
        PUTONGITEM.add(EXTREME_COLD_SNOWFLAKE);
        PUTONGITEM.add(THUNDERREALM_SNOWFLAKE);
    }

    public static ArrayList<RegistryObject<Item>> HUNHUAN_STORAGE_CORE = new ArrayList<>();
    static {
        HUNHUAN_STORAGE_CORE.add(LOW_HUNHUAN_STORAGE_CORE);
        HUNHUAN_STORAGE_CORE.add(MIDDLE_HUNHUAN_STORAGE_CORE);
        HUNHUAN_STORAGE_CORE.add(HIGH_HUNHUAN_STORAGE_CORE);
        HUNHUAN_STORAGE_CORE.add(TOP_HUNHUAN_STORAGE_CORE);
    }


    public static ArrayList<RegistryObject<Item>> ENGRAVING_KNIFE = new ArrayList<>();
    static {
        ENGRAVING_KNIFE.add(IRON_ENGRAVING_KNIFE);
        ENGRAVING_KNIFE.add(DIAMOND_ENGRAVING_KNIFE);
    }

    public static ArrayList<RegistryObject<Item>> NEIDANLIST = new ArrayList<>();
    static {
        NEIDANLIST.add(NEIDAN1);
        NEIDANLIST.add(NEIDAN2);
        NEIDANLIST.add(NEIDAN3);
        NEIDANLIST.add(NEIDAN4);
        NEIDANLIST.add(NEIDAN5);
        NEIDANLIST.add(NEIDAN6);
        NEIDANLIST.add(NEIDAN7);
        NEIDANLIST.add(NEIDAN8);
        NEIDANLIST.add(NEIDAN9);
    }


    public static ArrayList<RegistryObject<Item>> hunhuanstorage = new ArrayList<>();
    static {
        hunhuanstorage.add(HUNHUAN_STORAGE_ONE);
        hunhuanstorage.add(HUNHUAN_STORAGE_TWO);
        hunhuanstorage.add(HUNHUAN_STORAGE_THREE);
        hunhuanstorage.add(HUNHUAN_STORAGE_FOUR);
        hunhuanstorage.add(HUNHUAN_STORAGE_FIVE);
    }

    public static ArrayList<RegistryObject<Item>> DEBUG_ITEM_BLOCK = new ArrayList<>();
    static {
        DEBUG_ITEM_BLOCK.add(DANYAO_TEST);
        DEBUG_ITEM_BLOCK.add(DANYAO_JINGSHENLI);
        DEBUG_ITEM_BLOCK.add(TEST_SWORD);
        DEBUG_ITEM_BLOCK.add(DANYAO_DENGJI_JIA);
        DEBUG_ITEM_BLOCK.add(DANYAO_DENGJI_JIAN);
        DEBUG_ITEM_BLOCK.add(TEST_ZHUANSHENG);
    }

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }

    public static ArrayList<RegistryObject<Item>> MODSTONE = new ArrayList<>();
    static {
        MODSTONE.add(GRAY_IRON_INGOT);
        MODSTONE.add(CLOUD_PATTERNED_BRONZE_INGOT);
        MODSTONE.add(RED_FIRE_INGOT);
        MODSTONE.add(SUNKEN_SILVER_INGOT);
        MODSTONE.add(COLD_HEARTED_STEEL_INGOT);
        MODSTONE.add(RINSEI_INGOT);

        MODSTONE.add(RUBY);
        MODSTONE.add(AMETHYST);
        MODSTONE.add(SAPPHIRE);
        MODSTONE.add(STARLIGHT_STONE);

        MODSTONE.add(FEIQI_SPIRIT_STONE);
        MODSTONE.add(FIRST_SPIRIT_STONE);
        MODSTONE.add(TWO_SPIRIT_STONE);
        MODSTONE.add(THREE_SPIRIT_STONE);
        MODSTONE.add(FOUR_SPIRIT_STONE);
        MODSTONE.add(FIVE_SPIRIT_STONE);
        MODSTONE.add(SIX_SPIRIT_STONE);
        MODSTONE.add(SEVEN_SPIRIT_STONE);
        MODSTONE.add(EIGHT_SPIRIT_STONE);
        MODSTONE.add(NINE_SPIRIT_STONE);
    }

    public static ArrayList<RegistryObject<Item>> DANYAOITEM = new ArrayList<>();
    static {
        DANYAOITEM.add(CHUYUAN_DAN);
        DANYAOITEM.add(BAICAOLING_DAN);
        DANYAOITEM.add(QIANHUABAO_DAN);
        DANYAOITEM.add(WANPOXUAN_DAN);
        DANYAOITEM.add(SHIFANGJIE_DAN);
        DANYAOITEM.add(HUANYUANYIQI_DAN);
        DANYAOITEM.add(TAIXUPOWANG_DAN);
        DANYAOITEM.add(QIANWANXINGCHEN_DAN);
        DANYAOITEM.add(YIZAICHUANGSHENG_DAN);
        DANYAOITEM.add(GUYUAN_DAN);
        DANYAOITEM.add(FANQI_DAN);

        DANYAOITEM.add(DROSS);
    }

    public static ArrayList<RegistryObject<Item>> EQUIPMENT = new ArrayList<>();
    static {
        EQUIPMENT.add(GRAY_IRON_HELMET);
        EQUIPMENT.add(GRAY_IRON_CHESTPLATE);
        EQUIPMENT.add(GRAY_IRON_LEGGINGS);
        EQUIPMENT.add(GRAY_IRON_BOOTS);
        EQUIPMENT.add(CLOUD_PATTERNED_BRONZE_HELMET);
        EQUIPMENT.add(CLOUD_PATTERNED_BRONZE_CHESTPLATE);
        EQUIPMENT.add(CLOUD_PATTERNED_BRONZE_LEGGINGS);
        EQUIPMENT.add(CLOUD_PATTERNED_BRONZE_BOOTS);
        EQUIPMENT.add(RED_FIRE_HELMET);
        EQUIPMENT.add(RED_FIRE_CHESTPLATE);
        EQUIPMENT.add(RED_FIRE_LEGGINGS);
        EQUIPMENT.add(RED_FIRE_BOOTS);
        EQUIPMENT.add(SUNKEN_SILVER_HELMET);
        EQUIPMENT.add(SUNKEN_SILVER_CHESTPLATE);
        EQUIPMENT.add(SUNKEN_SILVER_LEGGINGS);
        EQUIPMENT.add(SUNKEN_SILVER_BOOTS);
        EQUIPMENT.add(COLD_HEARTED_STEEL_HELMET);
        EQUIPMENT.add(COLD_HEARTED_STEEL_CHESTPLATE);
        EQUIPMENT.add(COLD_HEARTED_STEEL_LEGGINGS);
        EQUIPMENT.add(COLD_HEARTED_STEEL_BOOTS);
        EQUIPMENT.add(RINSEI_HELMET);
        EQUIPMENT.add(RINSEI_CHESTPLATE);
        EQUIPMENT.add(RINSEI_LEGGINGS);
        EQUIPMENT.add(RINSEI_BOOTS);
    }

    public static ArrayList<RegistryObject<Item>> TOOL = new ArrayList<>();
    static {
        TOOL.add(GRAY_IRON_SWORD);
        TOOL.add(GRAY_IRON_PICKAXE);
        TOOL.add(GRAY_IRON_AXE);
        TOOL.add(GRAY_IRON_SHOVEL);
        TOOL.add(GRAY_IRON_HOE);
        TOOL.add(CLOUD_PATTERNED_BRONZE_SWORD);
        TOOL.add(CLOUD_PATTERNED_BRONZE_PICKAXE);
        TOOL.add(CLOUD_PATTERNED_BRONZE_AXE);
        TOOL.add(CLOUD_PATTERNED_BRONZE_SHOVEL);
        TOOL.add(CLOUD_PATTERNED_BRONZE_HOE);
        TOOL.add(RED_FIRE_SWORD);
        TOOL.add(RED_FIRE_PICKAXE);
        TOOL.add(RED_FIRE_AXE);
        TOOL.add(RED_FIRE_SHOVEL);
        TOOL.add(RED_FIRE_HOE);
        TOOL.add(SUNKEN_SILVER_SWORD);
        TOOL.add(SUNKEN_SILVER_PICKAXE);
        TOOL.add(SUNKEN_SILVER_AXE);
        TOOL.add(SUNKEN_SILVER_SHOVEL);
        TOOL.add(SUNKEN_SILVER_HOE);
        TOOL.add(COLD_HEARTED_STEEL_SWORD);
        TOOL.add(COLD_HEARTED_STEEL_PICKAXE);
        TOOL.add(COLD_HEARTED_STEEL_AXE);
        TOOL.add(COLD_HEARTED_STEEL_SHOVEL);
        TOOL.add(COLD_HEARTED_STEEL_HOE);
        TOOL.add(RINSEI_SWORD);
        TOOL.add(RINSEI_PICKAXE);
        TOOL.add(RINSEI_AXE);
        TOOL.add(RINSEI_SHOVEL);
        TOOL.add(RINSEI_HOE);
    }



}

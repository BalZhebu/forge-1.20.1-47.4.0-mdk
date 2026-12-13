package com.TovidY.kunluncontinent.potion;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.potion.bal.StrongSoulEffect;
import com.TovidY.kunluncontinent.potion.recipespotion.TheGazeOfGodEffect;
import com.TovidY.kunluncontinent.potion.skilleffect.*;
import com.TovidY.kunluncontinent.potion.skilleffect.wuhun.BhuanjiEffect;
import com.TovidY.kunluncontinent.potion.skilleffect.wuhun.LiejinhuEffect;
import com.TovidY.kunluncontinent.potion.skilleffect.wuhun.PanshijuYuanEffect;
import com.TovidY.kunluncontinent.potion.skilleffect.wuhun.PohunEffect;
import com.TovidY.kunluncontinent.potion.skilleffect.wuhun.QishaZhenshenEffect;
import com.TovidY.kunluncontinent.potion.skilleffect.wuhun.TianshiEffect;
import com.TovidY.kunluncontinent.potion.specialeffects.ArmorPiercingEffect;
import com.TovidY.kunluncontinent.potion.specialeffects.DizzinessEffect;
import com.TovidY.kunluncontinent.potion.specialeffects.JinguEffect;
import com.TovidY.kunluncontinent.potion.specialeffects.RedSpiderEffect;
import com.TovidY.kunluncontinent.potion.specialeffects.ScorchingEffect;
import com.TovidY.kunluncontinent.potion.specialeffects.coldeffect.ExtremeColdEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

//注册效果
public class ModEffects {
    public static final DeferredRegister<net.minecraft.world.effect.MobEffect> REGISTER = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, KlMain.MOD_ID);

    public static final RegistryObject<MobEffect> ARMOR_PIERCING = REGISTER.register("armor_piercing", ArmorPiercingEffect::new);
    public static final RegistryObject<MobEffect> SCORCHING = REGISTER.register("scorching", ScorchingEffect::new);
    public static final RegistryObject<MobEffect> DIZZINESS = REGISTER.register("dizziness", DizzinessEffect::new);
    public static final RegistryObject<MobEffect> EXTREME_COLD = REGISTER.register("extreme_cold", ExtremeColdEffect::new);
    public static final RegistryObject<MobEffect> RED_SPIDER_LILY_POTION = REGISTER.register("red_spider_lily_potion", RedSpiderEffect::new);
    public static final RegistryObject<MobEffect> STONE_SKIN = REGISTER.register("stone_skin", StoneSkinEffect::new);
    public static final RegistryObject<MobEffect> MOVING_MOUNTAINS = REGISTER.register("moving_mountains", MovumtaEffect::new);
    public static final RegistryObject<MobEffect> STONE_ARMOR = REGISTER.register("stone_armor", StoneArmorEffect::new);
    public static final RegistryObject<MobEffect> SUN_POWER = REGISTER.register("sun_power", SunPowerEffect::new);
    public static final RegistryObject<MobEffect> POWER_OF_THE_MOON = REGISTER.register("power_of_the_moon", PowerOfTheMoonEffect::new);

    public static final RegistryObject<MobEffect> STRONG_SOUL = REGISTER.register("strong_soul",
            () -> new StrongSoulEffect(MobEffectCategory.BENEFICIAL, 0x9933FF));

    //武魂真身
    public static final RegistryObject<MobEffect> POHUNQIANG = REGISTER.register("pohunqiang", PohunEffect::new);
    public static final RegistryObject<MobEffect> BHUANGJI = REGISTER.register("bhuangji", BhuanjiEffect::new);
    public static final RegistryObject<MobEffect> LIEJINHU = REGISTER.register("liejinhu", LiejinhuEffect::new);
    public static final RegistryObject<MobEffect> PANSHIJUYUAN = REGISTER.register("panshijuyuan", PanshijuYuanEffect::new);
    public static final RegistryObject<MobEffect> TIANSHI = REGISTER.register("tianshi", TianshiEffect::new);
    public static final RegistryObject<MobEffect> QISHA_ZHENSHEN = REGISTER.register("qisha_zhenshen", QishaZhenshenEffect::new);

    //七宝琉璃塔（第一个纯辅助武魂）：增幅比例编在 amplifier（比例×100），见 QibaoBuffEffect
    public static final RegistryObject<MobEffect> QIBAO_LI = REGISTER.register("qibao_li",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoLiEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_SU = REGISTER.register("qibao_su",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoSuEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_HUN = REGISTER.register("qibao_hun",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoHunEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_FANG = REGISTER.register("qibao_fang",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoFangEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_GONG = REGISTER.register("qibao_gong",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoGongEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_ZENG = REGISTER.register("qibao_zeng",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoZengEffect::new);
    public static final RegistryObject<MobEffect> QIBAOLIULITA_ZHENSHEN = REGISTER.register("qibaoliulita_zhenshen",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoliulitaZhenshenEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_SHIELD = REGISTER.register("qibao_shield",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoShieldEffect::new);
    public static final RegistryObject<MobEffect> QIBAO_INVINCIBLE = REGISTER.register("qibao_invincible",
            com.TovidY.kunluncontinent.potion.skilleffect.wuhun.qibao.QibaoInvincibleEffect::new);

    //禁锢
    public static final RegistryObject<MobEffect> JINGU = REGISTER.register("jingu", JinguEffect::new);

    //霜冻（雪帝的冻结 debuff：移速归零、位移清零，但**不禁攻击**）
    public static final RegistryObject<MobEffect> FROZEN = REGISTER.register("frozen",
            com.TovidY.kunluncontinent.potion.specialeffects.FrozenEffect::new);

    public static final RegistryObject<MobEffect> LANYINHUANG = REGISTER.register("lanyinhuang", com.TovidY.kunluncontinent.potion.skilleffect.wuhun.LanyinhuangEffect::new);

    public static final RegistryObject<MobEffect> JISHENG = REGISTER.register("jisheng", com.TovidY.kunluncontinent.potion.specialeffects.JishengEffect::new);
    //免疫寄生：寄生结束 60% 概率获得，5 分钟内不能再被种下寄生
    public static final RegistryObject<MobEffect> JISHENG_IMMUNE = REGISTER.register("jisheng_mianyi", com.TovidY.kunluncontinent.potion.specialeffects.JishengImmuneEffect::new);
    //缠绕 / 蛛网束缚的客户端渲染标记（禁锢本体仍走 JINGU）
    public static final RegistryObject<MobEffect> LANYIN_VINE_BIND = REGISTER.register("lanyin_vine_bind", com.TovidY.kunluncontinent.potion.specialeffects.LanyinVineBindEffect::new);
    public static final RegistryObject<MobEffect> LANYIN_WEB_BIND = REGISTER.register("lanyin_web_bind", com.TovidY.kunluncontinent.potion.specialeffects.LanyinWebBindEffect::new);
    //邪魔镜护盾的客户端渲染标记（护盾状态机在 LanyinShield）
    public static final RegistryObject<MobEffect> MIRROR_SHIELD = REGISTER.register("mirror_shield", com.TovidY.kunluncontinent.potion.specialeffects.MirrorShieldEffect::new);

    //神之凝视
    public static final RegistryObject<MobEffect> THE_GAZE_OF_GOD = REGISTER.register("the_gaze_of_god", TheGazeOfGodEffect::new);

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}

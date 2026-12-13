package com.TovidY.kunluncontinent.Init;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.event.client.QibaoTargetingClient;
import com.TovidY.kunluncontinent.event.client.SkillTargetingClient;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.CPacketOpenAttrubuteGUI;
import com.TovidY.kunluncontinent.network.client.CPacketQiehuanWuhun;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketCycleSkill;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseBatch;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseDirectSkill;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseSkill;
import com.TovidY.kunluncontinent.screen.attribute.skill.SkillWheelScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

//按键注册类
public class KeyMappingInit {
    private static int rKeyDownTicks = 0;

    // 默认按键
    public static final KeyMapping ATTRIBUTE_MAPPING = new KeyMapping("attribute_mapping", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, KlMain.MOD_ID);
    public static final KeyMapping KAIGUAN_MAPPING = new KeyMapping("kaiguan_mapping", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KlMain.MOD_ID);
    public static final KeyMapping SKILL_WHEEL = new KeyMapping("key.kunlun.skill_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KlMain.MOD_ID);
    public static final KeyMapping RELEASE_SKILL = new KeyMapping("key.kunlun.release_skill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KlMain.MOD_ID);

    public static final KeyMapping[] SKILL_KEYS = new KeyMapping[9];

    static {
        for (int i = 0; i < 9; i++) {
            SKILL_KEYS[i] = new KeyMapping(
                    "第" + (i + 1) + "魂技",
                    InputConstants.Type.KEYSYM,
                    InputConstants.UNKNOWN.getValue(),
                    KlMain.MOD_ID
            );
        }
    }

    @Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class RegisterBindings {
        @SubscribeEvent
        public static void registerBindings(RegisterKeyMappingsEvent event) {
            event.register(ATTRIBUTE_MAPPING);
            event.register(KAIGUAN_MAPPING);
            event.register(SKILL_WHEEL);
            event.register(RELEASE_SKILL);

            for (KeyMapping key : SKILL_KEYS) {
                event.register(key);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class KeyEventListener {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) {
                SkillTargetingClient.resetAiming();
                QibaoTargetingClient.endAiming();
                return;
            }
            // 瞄准过程中打开了别的界面 → 静默取消（不发包），并清掉发光边框
            SkillTargetingClient.cancelIfInvalid(mc);
            QibaoTargetingClient.cancelIfInvalid(mc);

            // R 键轮盘长按/短按逻辑
            if (SKILL_WHEEL.isDown()) {
                rKeyDownTicks++;
                if (rKeyDownTicks == 6 && mc.screen == null) {
                    mc.player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
                        mc.setScreen(new SkillWheelScreen(cap));
                    });
                }
            } else {
                if (rKeyDownTicks > 0 && rKeyDownTicks <= 5) {
                    SkillTargetingClient.mirrorCycleSelection(mc);
                    NetworkHandler.INSTANCE.sendToServer(new CPacketCycleSkill());
                }
                rKeyDownTicks = 0;
            }

            if (mc.screen == null) {

                // ============ V 键：单体魂技「锁定释放」+ 七宝「临时增幅选人」流程 ============
                // · 七宝增益选中时：按住满 1.5 秒（30 tick）才进入选人模式（指满 3 秒给目标上增幅）；
                //   不满 1.5 秒就松手 = 短按 → 走普通释放（开关该增益）。
                // · 其它情况：单体魂技长按进入瞄准、松手释放；非单体按下即释放。
                boolean pressedThisTick = false;
                while (RELEASE_SKILL.consumeClick()) {
                    pressedThisTick = true;
                }
                boolean qibaoSelected = QibaoTargetingClient.isQibaoBuffSelected(mc.player);

                if (pressedThisTick && !QibaoTargetingClient.isAiming() && !SkillTargetingClient.isAiming()) {
                    if (qibaoSelected) {
                        QibaoTargetingClient.beginHold();      // 先计时，满 1.5 秒才进选人
                    } else {
                        SkillTargetingClient.tryBeginAiming(mc);
                    }
                }
                if (qibaoSelected && QibaoTargetingClient.isHolding() && RELEASE_SKILL.isDown()) {
                    QibaoTargetingClient.tickHold();
                }

                if (QibaoTargetingClient.isAiming()) {
                    QibaoTargetingClient.clientTick(mc);
                    if (!RELEASE_SKILL.isDown()) {
                        QibaoTargetingClient.endAiming();  // 长按松手：只退出选人，不释放
                    }
                } else if (SkillTargetingClient.isAiming()) {
                    SkillTargetingClient.clientTick(mc);
                    if (!RELEASE_SKILL.isDown()) {
                        SkillTargetingClient.endAiming(mc);
                    }
                } else if (qibaoSelected) {
                    // 短按（< 1.5 秒松手）→ 正常开关该七宝增益
                    if (!RELEASE_SKILL.isDown() && QibaoTargetingClient.isHolding()) {
                        QibaoTargetingClient.endHold();
                        NetworkHandler.INSTANCE.sendToServer(new CPacketReleaseSkill(-1));
                    }
                } else if (pressedThisTick) {
                    // 非七宝：按下即释放（行为与旧版一致，非单体目标恒为 -1）
                    NetworkHandler.INSTANCE.sendToServer(
                            new CPacketReleaseSkill(SkillTargetingClient.quickPickTargetId(mc)));
                }
                // ============ V 键流程结束 ============

                while (ATTRIBUTE_MAPPING.consumeClick()) {
                    NetworkHandler.INSTANCE.sendToServer(new CPacketOpenAttrubuteGUI());
                }
                while (KAIGUAN_MAPPING.consumeClick()) {
                    NetworkHandler.INSTANCE.sendToServer(new CPacketQiehuanWuhun());
                }

                List<Integer> firedSlots = new ArrayList<>();
                for (int slot = 0; slot < SKILL_KEYS.length; slot++) {
                    while (SKILL_KEYS[slot].consumeClick()) {
                        firedSlots.add(slot);
                    }
                }
                if (!firedSlots.isEmpty()) {
                    List<Integer> distinctSlots = new ArrayList<>(new LinkedHashSet<>(firedSlots));
                    if (distinctSlots.size() == 1) {
                        int slot = distinctSlots.get(0);
                        // 快捷键直发会改服务端选中槽位，客户端同步镜像（单体瞄准靠它判断）
                        SkillTargetingClient.mirrorDirectSelection(mc, slot);
                        for (int i = 0; i < firedSlots.size(); i++) {
                            NetworkHandler.INSTANCE.sendToServer(new CPacketReleaseDirectSkill(slot));
                        }
                    } else {
                        NetworkHandler.INSTANCE.sendToServer(new CPacketReleaseBatch(distinctSlots));
                    }
                }
            } else {
                for (KeyMapping key : SKILL_KEYS) {
                    while (key.consumeClick()) {
                    }
                }
            }
        }
    }
}
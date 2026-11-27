package com.TovidY.kunluncontinent.screen.god;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.godclass.egg.EggGodPath;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.C2SEggGodAction;
import com.TovidY.kunluncontinent.screen.KunlunGuiHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

/**
 * 彩蛋神位界面，三个阶段共用一个 Screen：
 *
 * <ol>
 *   <li><b>选择</b>（{@code eggGodChoice == 0}）：两条路的长文说明 + 两个按钮；</li>
 *   <li><b>取名</b>（选了自创且条件已达成）：输入框 + 实时预览「你的神位名为：XXX」；</li>
 *   <li><b>二次确认</b>：提醒两遍「确认后不可修改」。</li>
 * </ol>
 *
 * <p>⚠️ 只做展示与输入，所有判定都在服务端（{@link C2SEggGodAction}）重做一遍 ——
 * 客户端算出来的达标状态只用来决定显示哪个阶段。</p>
 */
@OnlyIn(Dist.CLIENT)
public class EggGodScreen extends Screen {

    private static final int PANEL_W = 300;
    private static final int PANEL_H = 190;

    private static final int GOLD = 0xFFE6B800;
    private static final int TEXT = 0xFFDDDDDD;
    private static final int TEXT_DIM = 0xFF8A93A5;

    private int phase = 0;
    private int left;
    private int top;

    private EditBox nameBox;
    private String pendingName = "";
    /** true = 已封神后改名（文案不同，提交后不重复发奖励）。 */
    private boolean renaming;

    public EggGodScreen() {
        super(Component.literal("神位抉择"));
    }

    // ==================== 初始化 ====================

    @Override
    protected void init() {
        PlayerAttributeCapability cap = cap();
        if (cap == null) {
            this.onClose();
            return;
        }

        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;

        // 决定进入哪个阶段
        if (cap.getEggGodChoice() == EggGodPath.CHOICE_NONE) {
            this.phase = 0;
        } else if (cap.getEggGodChoice() == EggGodPath.CHOICE_SELF
                && EggGodPath.CUSTOM_GOD_ID.equals(cap.getGodName()) && cap.isGod()) {
            // 已封神的自创神位 → 进「改名」模式（管理员指令触发）
            this.phase = 1;
            this.renaming = true;
            this.pendingName = cap.getCustomGodName();
        } else if (cap.getEggGodChoice() == EggGodPath.CHOICE_SELF && !cap.isGod() && goalReached(cap)) {
            this.phase = 1;
        } else {
            // 已经选过但还没达标 / 已经封神 → 没有可做的事
            this.onClose();
            return;
        }

        buildUi();
    }

    private void buildUi() {
        this.clearWidgets();
        int x = this.left + 20;
        int bw = (PANEL_W - 60) / 2;

        if (this.phase == 0) {
            int by = this.top + PANEL_H - 34;
            addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, x, by, bw, 22,
                    Component.literal("§a寻找其他神位"),
                    b -> {
                        NetworkHandler.INSTANCE.sendToServer(
                                new C2SEggGodAction(C2SEggGodAction.CHOOSE_FIND, ""));
                        this.onClose();
                    },
                    () -> List.of(Component.literal("§7走原有的神考路线，永久退出彩蛋神位"))));

            addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, x + bw + 20, by, bw, 22,
                    Component.literal("§6我独自成神"),
                    b -> {
                        NetworkHandler.INSTANCE.sendToServer(
                                new C2SEggGodAction(C2SEggGodAction.CHOOSE_SELF, ""));
                        this.onClose();
                    },
                    () -> List.of(Component.literal("§c此后无法获得任何已有神位"),
                            Component.literal("§7只能靠信仰之力或经验自创神位"))));
        } else if (this.phase == 1) {
            this.nameBox = new EditBox(this.font, x, this.top + 96, PANEL_W - 40, 18,
                    Component.literal("神位名"));
            this.nameBox.setMaxLength(EggGodPath.NAME_MAX_LENGTH * 2);   // 中文字符占 2 字节
            this.nameBox.setValue(this.pendingName);
            this.nameBox.setResponder(s -> this.pendingName = s);
            addRenderableWidget(this.nameBox);
            this.setFocused(this.nameBox);

            addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, x, this.top + PANEL_H - 34, PANEL_W - 40, 22,
                    Component.literal("下一步"),
                    b -> {
                        if (!this.pendingName.isBlank()) {
                            this.phase = 2;
                            buildUi();
                        }
                    },
                    () -> List.of(Component.literal("§7先预览一下取好的名字"))));
        } else {
            int by = this.top + PANEL_H - 34;
            addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, x, by, bw, 22,
                    Component.literal("§a确认"),
                    b -> {
                        NetworkHandler.INSTANCE.sendToServer(
                                new C2SEggGodAction(C2SEggGodAction.SUBMIT_NAME, this.pendingName));
                        this.onClose();
                    },
                    () -> List.of(Component.literal("§c确认后神位名称不可修改"))));

            addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                    this.font, x + bw + 20, by, bw, 22,
                    Component.literal("§7返回修改"),
                    b -> {
                        this.phase = 1;
                        buildUi();
                    },
                    () -> List.of(Component.literal("§7重新输入名字"))));
        }
    }

    // ==================== 绘制 ====================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xCC000000);

        KunlunGuiHelper.renderKunlunBackground(g, this.left, this.top, PANEL_W, PANEL_H);
        int x = this.left + 20;
        int y = this.top + 12;

        if (this.phase == 0) {
            g.drawString(this.font, "§6§l修为已至极限 —— 你的神位抉择", x, y, GOLD, false);
            y += 22;
            String[] lines = {
                    "§7第一次玩本 MOD 的玩家请选择「§a寻找其他神位§7」，",
                    "§7这是唯一可以正常获得神位的方式。",
                    "",
                    "§c注意！§7选择「§6我独自成神§7」代表你将不会获得",
                    "§7世界上原本存在的神位，而是自己创造一个新的。",
                    "§c自创神位太过困难，请一代目玩家不要去选！",
            };
            for (String line : lines) {
                g.drawString(this.font, line, x, y, TEXT, false);
                y += 13;
            }
        } else if (this.phase == 1) {
            if (this.renaming) {
                g.drawString(this.font, "§6§l重新为你的神位命名", x, y, GOLD, false);
                y += 20;
                g.drawString(this.font, "§7当前名字：§f" + this.pendingName, x, y, TEXT, false);
                y += 13;
                g.drawString(this.font, "§7请输入新的神位名：", x, y, TEXT, false);
            } else {
                g.drawString(this.font, "§6§l你完成了史无前例的创造神位", x, y, GOLD, false);
                y += 20;
                g.drawString(this.font, "§7请给你的神位取一个名字：", x, y, TEXT, false);
            }

            y += 30;
            String preview = "§e你的神位名为：§f" + (this.pendingName.isBlank() ? "（待输入）" : this.pendingName);
            g.drawString(this.font, preview, x, y, TEXT, false);

            y += 34;
            g.drawString(this.font, "§8最多 10 个字符，可用中文/英文/数字/符号", x, y, TEXT_DIM, false);
        } else {
            g.drawString(this.font, "§c§l请再次确认", x, y, GOLD, false);
            y += 24;
            g.drawString(this.font, "§e你的神位名为：§f§l" + this.pendingName, x, y, TEXT, false);
            y += 26;
            g.drawString(this.font, "§c确认后不可修改神位名称！", x, y, TEXT, false);
            y += 14;
            g.drawString(this.font, "§7若名字有误，请点「返回修改」。", x, y, TEXT_DIM, false);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        // 岔路选择（phase 0）是必选题，ESC 不许跳过；
        // 取名/确认阶段允许关，服务端每 2 秒会重新弹出来，进度不会丢。
        return this.phase != 0;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ==================== 工具 ====================

    private PlayerAttributeCapability cap() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return null;
        }
        return this.minecraft.player
                .getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).orElse(null);
    }

    /** 封神条件是否达成（客户端只用于决定显示哪个阶段）。 */
    private static boolean goalReached(PlayerAttributeCapability cap) {
        return cap.getFaithPower() >= EggGodPath.FAITH_TARGET
                || (cap.getEggGodTargetExp() > 0f && cap.getJingyan() >= cap.getEggGodTargetExp());
    }
}

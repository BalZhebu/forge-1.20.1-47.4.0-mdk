package com.TovidY.kunluncontinent.screen.attribute.hunhuan;

import com.TovidY.kunluncontinent.screen.KunlunContainerScreen;
import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.screen.KunlunGuiHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import com.TovidY.kunluncontinent.screen.attribute.AttributeTabBar;
import com.TovidY.kunluncontinent.screen.attribute.AttributeTabs;
import net.minecraft.world.item.ItemStack;

public class HunhuanScreen extends KunlunContainerScreen<HunhuanMenu> implements AttributeTabBar.Host {
    private static final ResourceLocation HUNHUAN_ICON = new ResourceLocation(KlMain.MOD_ID, "textures/picture/particletext.png");

    // 翻页与武魂选择逻辑
    private static final int HUNHUAN_PER_PAGE = 10;
    private int selectedWuhunIndex = 0; // 当前界面选中的武魂索引
    private int currentHunhuanPage = 0;  // 当前魂环列表的页码

    /** 当前鼠标悬停的魂环所对应的魂技（没有悬停 / 该环无魂技时为 null）。 */
    private BaseSkillItem hoveredSkill;
    private long hoveredSkillNianxian;

    /** 当前悬停的魂环本身（属性视图用；它自己就是一份 PlayerAttributeCapability）。 */
    private MobAttributeCapability hoveredRing;
    private int hoveredRingIndex;

    /** 悬停提示的显示模式：false = 魂技，true = 该环提供的属性。 */
    private boolean showAttributes;
    private KunlunGuiHelper.HandDrawnButton viewToggleBtn;
    private int totalHunhuanCount = 0;

    // 交互按钮
    private Button prevWuhunBtn;
    private Button nextWuhunBtn;
    private Button prevHunhuanPageBtn;
    private Button nextHunhuanPageBtn;

    public HunhuanScreen(HunhuanMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 330;
        this.imageHeight = 190;
    }

    @Override
    protected void init() {
        super.init();

        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;

        // 顶部页签：全部由注册表统一生成（新增面板只需在 AttributeTabs 注册一行）
        AttributeTabBar.buildTabs(this, AttributeTabs.PAGE_HUNHUAN);

        // 初始化默认选中的武魂索引
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
                List<String> list = cap.getWuhunListsname();
                if (list != null && !list.isEmpty()) {
                    int active = cap.getHunhuankuaiguan();
                    if (active >= 0 && active < list.size()) {
                        this.selectedWuhunIndex = active;
                    } else {
                        this.selectedWuhunIndex = 0;
                    }
                }
            });
        }

        // 悬停提示的模式切换（右上角）：魂技 <-> 属性
        this.viewToggleBtn = this.addRenderableWidget(new KunlunGuiHelper.HandDrawnButton(
                this.font,
                this.leftPos + this.imageWidth - 70, this.topPos + 6,
                62, 18,
                Component.literal("§b魂技"),
                b -> {
                    this.showAttributes = !this.showAttributes;
                    b.setMessage(Component.literal(this.showAttributes ? "§a属性" : "§b魂技"));
                },
                () -> List.of(
                        Component.literal("§6悬停提示内容"),
                        Component.literal("§7魂技：显示该环魂技的说明"),
                        Component.literal("§7属性：显示该环提供的属性加成"))));

        // 2. 武魂标题两侧翻页按钮（顶部）
        int titleCenterY = this.topPos + 12;
        int titleCenterX = this.leftPos + this.imageWidth / 2;

        this.prevWuhunBtn = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> switchWuhun(-1))
                .bounds(titleCenterX - 75, titleCenterY, 16, 14).build());

        this.nextWuhunBtn = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> switchWuhun(1))
                .bounds(titleCenterX + 59, titleCenterY, 16, 14).build());

        // 3. 底部魂环备用自动翻页按钮
        int bottomY = this.topPos + 165;
        this.prevHunhuanPageBtn = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (currentHunhuanPage > 0) currentHunhuanPage--;
        }).bounds(titleCenterX - 35, bottomY, 20, 16).build());

        this.nextHunhuanPageBtn = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            int maxPage = (int) Math.ceil((double) totalHunhuanCount / HUNHUAN_PER_PAGE) - 1;
            if (currentHunhuanPage < maxPage) currentHunhuanPage++;
        }).bounds(titleCenterX + 15, bottomY, 20, 16).build());
    }

    private void switchWuhun(int dir) {
        if (this.minecraft == null || this.minecraft.player == null) return;
        this.minecraft.player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            List<String> list = cap.getWuhunListsname();
            if (list != null && !list.isEmpty()) {
                selectedWuhunIndex += dir;
                if (selectedWuhunIndex < 0) {
                    selectedWuhunIndex = list.size() - 1;
                } else if (selectedWuhunIndex >= list.size()) {
                    selectedWuhunIndex = 0;
                }
                currentHunhuanPage = 0; // 切换武魂时重置魂环页码
            }
        });
    }

    @Override
    protected void renderPanel(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.renderPanel(guiGraphics, mouseX, mouseY, partialTicks);

        // 动态计算与管理按钮状态
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
                List<String> list = cap.getWuhunListsname();
                boolean hasMultipleWuhun = list != null && list.size() > 1;
                this.prevWuhunBtn.active = hasMultipleWuhun;
                this.nextWuhunBtn.active = hasMultipleWuhun;

                int maxPage = (int) Math.ceil((double) totalHunhuanCount / HUNHUAN_PER_PAGE) - 1;
                this.prevHunhuanPageBtn.active = currentHunhuanPage > 0;
                this.nextHunhuanPageBtn.active = currentHunhuanPage < maxPage;
                this.prevHunhuanPageBtn.visible = maxPage > 0;
                this.nextHunhuanPageBtn.visible = maxPage > 0;
            });
        }

        // 原版 tooltip（背包槽等）照旧，再叠加魂环的技能说明
        this.renderTooltip(guiGraphics, mouseX, mouseY);
        this.drawHunhuanSkillInfo(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTicks, int mouseX, int mouseY) {
        // 1. 调用 KunlunGuiHelper 统一渲染全局水墨手绘背景
        KunlunGuiHelper.renderKunlunBackground(gui, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);

        Player player = this.minecraft.player;
        if (player == null) return;

        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(capability -> {
            List<String> wuhunList = capability.getWuhunListsname();

            String titleText = "§7无武魂";
            String activeWuhunName = null;

            if (wuhunList != null && !wuhunList.isEmpty()) {
                if (selectedWuhunIndex < 0 || selectedWuhunIndex >= wuhunList.size()) {
                    selectedWuhunIndex = 0;
                }
                activeWuhunName = wuhunList.get(selectedWuhunIndex);
                boolean isCurrentActive = (capability.getHunhuankuaiguan() == selectedWuhunIndex);
                titleText = "§6" + activeWuhunName + (isCurrentActive ? " §a[附体中]" : "");
            }

            // 2. 渲染顶部标题与分割线
            int centerX = this.leftPos + this.imageWidth / 2;
            int titleW = this.font.width(titleText);
            gui.drawString(this.font, titleText, centerX - titleW / 2, this.topPos + 14, 0xFFFFFF, true);
            gui.fill(this.leftPos + 10, this.topPos + 28, this.leftPos + this.imageWidth - 10, this.topPos + 29, 0xFF8A6D3B);

            // 3. 渲染魂环展示主体
            if (activeWuhunName != null) {
                renderHunhuan(gui, capability, activeWuhunName, this.leftPos, this.topPos,
                        partialTicks, mouseX, mouseY);
            } else {
                totalHunhuanCount = 0;
            }

            // 4. 底部备用分页的页码显示
            int maxPage = (int) Math.ceil((double) totalHunhuanCount / HUNHUAN_PER_PAGE) - 1;
            if (maxPage > 0) {
                String pageStr = (currentHunhuanPage + 1) + " / " + (maxPage + 1);
                int pageW = this.font.width(pageStr);
                gui.drawString(this.font, pageStr, centerX - pageW / 2, this.topPos + 169, 0xE0E0E0, true);
            }
        });
    }

    /**
     * 悬停魂环时显示技能说明。
     *
     * <p>内容和技能轮盘右侧那套一致（名称 / 瞬发或吟唱 / 动态描述 / 魂技年限 / 冷却），
     * 读的是同一个 {@link BaseSkillItem}，不用维护第二份文案。</p>
     *
     * <p>描述用 {@code getDynamicDescription(costMultiplier)}，倍率由<b>该魂环年限</b>决定
     * （{@code getCostMultiplier(nianxian)}），所以同一魂技装在万年环和百万年环上数值不同。</p>
     *
     * <h3>⚠️ 为什么用 {@code renderComponentTooltip} 而不是自绘面板</h3>
     * <p>自绘面板试过两版：{@code 0xEE} 半透明会被下方的「XX年」透出来糊成一片；
     * 改成 {@code 0xFF} 全不透明后仍然能看到下面的字 —— 说明这个阶段 {@code fill} 画的底
     * 被后续绘制盖掉了（z 顺序不可控）。</p>
     * <p>原版 tooltip 渲染器自带不透明底 + 描边 + 自动换行 + 屏幕边缘避让，
     * 交给它就没有任何透明度/z 序问题，代码也短一半。</p>
     */
    private void drawHunhuanSkillInfo(GuiGraphics gui, int mouseX, int mouseY) {
        // 属性视图：显示「这一枚魂环单独给多少加成」
        if (this.showAttributes) {
            drawHunhuanAttributeInfo(gui, mouseX, mouseY);
            return;
        }

        BaseSkillItem skill = this.hoveredSkill;
        if (skill == null) {
            return;
        }

        float costMultiplier = skill.getCostMultiplier((int) this.hoveredSkillNianxian);
        Component desc = skill.getDynamicDescription(
                net.minecraft.client.Minecraft.getInstance().player, costMultiplier);

        List<Component> tips = new ArrayList<>();
        tips.add(skill.getName(ItemStack.EMPTY).copy().withStyle(ChatFormatting.GOLD));

        String typeTag = skill.getCastTime() <= 0
                ? "[瞬发]"
                : "[吟唱: " + (skill.getCastTime() / 20.0f) + "s]";
        tips.add(Component.literal(typeTag).withStyle(
                skill.getCastTime() <= 0 ? ChatFormatting.GREEN : ChatFormatting.YELLOW));

        // 原版 tooltip 会按 200px 自动折行，不需要自己 split
        tips.add(Component.literal(""));
        tips.add(desc.copy().withStyle(ChatFormatting.GRAY));

        tips.add(Component.literal(""));
        tips.add(Component.literal("魂技年限: " + String.format("%,d", this.hoveredSkillNianxian) + " 年")
                .withStyle(ChatFormatting.DARK_GRAY));

        float cd = skill.getCooldownTicks() / 20.0f;
        String cdText = cd == Math.round(cd) ? String.valueOf((int) cd) : String.format("%.1f", cd);
        tips.add(Component.literal("魂技冷却: " + cdText + " 秒").withStyle(ChatFormatting.AQUA));

        gui.renderComponentTooltip(this.font, tips, mouseX, mouseY);
    }

    /**
     * 悬停魂环时显示<b>这一枚魂环</b>提供的属性。
     *
     * <p>能这么做是因为每个魂环在 {@code getMonsterCapabilityLists()} 里就是一份独立的
     * {@link MobAttributeCapability}（继承自 {@code PlayerAttributeCapability}）——
     * 属性本来就是按环分开算的，直接把它的 11 项读出来就是该环的贡献，不需要额外拆数据。</p>
     */
    private void drawHunhuanAttributeInfo(GuiGraphics gui, int mouseX, int mouseY) {
        MobAttributeCapability ring = this.hoveredRing;
        if (ring == null) {
            return;
        }

        List<Component> tips = new ArrayList<>();
        tips.add(Component.literal("第 " + (this.hoveredRingIndex + 1) + " 魂环 · "
                + String.format("%,d", this.hoveredSkillNianxian) + " 年")
                .withStyle(ChatFormatting.GOLD));
        tips.add(Component.literal(""));

        int shown = 0;
        shown += addStat(tips, "生命", ring.getMaxshengming());
        shown += addStat(tips, "攻击", ring.getGongji());
        shown += addStat(tips, "防御", ring.getFangyu());
        shown += addStat(tips, "命中", ring.getMingzhong());
        shown += addStat(tips, "闪避", ring.getShanbi());
        shown += addStat(tips, "暴击率", ring.getBaojilv());
        shown += addStat(tips, "暴击伤害", ring.getBaojishanghai());
        shown += addStat(tips, "抗暴", ring.getKangbao());
        shown += addStat(tips, "物穿", ring.getWuchuan());
        shown += addStat(tips, "吸血", ring.getXixue());
        shown += addStat(tips, "回春", ring.getShengminghuifu());

        if (shown == 0) {
            tips.add(Component.literal("这枚魂环没有属性加成").withStyle(ChatFormatting.DARK_GRAY));
        }

        gui.renderComponentTooltip(this.font, tips, mouseX, mouseY);
    }

    /** 往 tooltip 里塞一行属性：值为 0 就跳过，返回是否真的加了。 */
    private static int addStat(List<Component> tips, String name, float value) {
        if (Math.abs(value) < 0.001f) {
            return 0;
        }
        String text = Math.abs(value - Math.round(value)) < 0.001f
                ? String.valueOf((long) value)
                : String.format("%.1f", value);
        tips.add(Component.literal(name + " ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal("+" + text).withStyle(ChatFormatting.GREEN)));
        return 1;
    }

    private void renderHunhuan(GuiGraphics gui, PlayerAttributeCapability capability, String wuhunName,
                               int x, int y, float partialTicks, int mouseX, int mouseY) {
        var monsterMap = capability.getMonsterCapabilityLists();
        if (monsterMap == null) return;

        var monsterList = monsterMap.get(wuhunName);
        hoveredSkill = null;
        hoveredRing = null;
        if (monsterList == null || monsterList.isEmpty()) {
            totalHunhuanCount = 0;
            String emptyTip = "§7该武魂尚未吸收任何魂环";
            gui.drawString(this.font, emptyTip, x + (this.imageWidth - this.font.width(emptyTip)) / 2, y + 85, 0xAAAAAA, true);
            return;
        }

        totalHunhuanCount = monsterList.size();
        int startIndex = currentHunhuanPage * HUNHUAN_PER_PAGE;
        int endIndex = Math.min(startIndex + HUNHUAN_PER_PAGE, totalHunhuanCount);

        int startOffsetX = 38;
        int startOffsetY = 48;
        int hSpacing = 56;
        int vSpacing = 55;
        int itemsPerRow = 5;

        for (int i = startIndex; i < endIndex; i++) {
            var monsterAttr = monsterList.get(i);
            long nianxian = monsterAttr.getNianxian();
            int localIndex = i - startIndex;
            int row = localIndex / itemsPerRow;
            int col = localIndex % itemsPerRow;

            // 计算网格中心点
            int centerX = x + startOffsetX + col * hSpacing;
            int centerY = y + startOffsetY + row * vSpacing;

            // 悬停判定：18×18 的环 + 下方「XX年」那行，一起算成可点区域
            if (Math.abs(mouseX - centerX) <= 14 && mouseY >= centerY - 12 && mouseY <= centerY + 22) {
                BaseSkillItem[] skills = capability.getWuhunSkillsMap().get(wuhunName);
                // 第 i 个魂环 ↔ 第 i 个魂技（和技能轮盘同一套对应关系）
                hoveredSkill = (skills != null && i < skills.length) ? skills[i] : null;
                hoveredSkillNianxian = nianxian;
                hoveredRing = monsterAttr;
                hoveredRingIndex = i;
            }

            int slotSize = 18; // 若你定义的背景框是 32x32，请改为 32
            KunlunGuiHelper.renderSlotBackground(gui, centerX - slotSize / 2, centerY - slotSize / 2, false);
            PoseStack pose = gui.pose();
            pose.pushPose();
            pose.translate(centerX, centerY, 0);
            pose.scale(0.5f, 0.5f, 1.0f);

            float rotation = (this.minecraft.level.getGameTime() + partialTicks) * 0.05f;
            pose.mulPose(com.mojang.math.Axis.ZP.rotation(rotation));

            setHunhuanColor(nianxian);
            gui.blit(HUNHUAN_ICON, -30, -30, 0, 0, 60, 60, 60, 60);
            pose.popPose();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            String indexText = String.valueOf(i + 1);
            int indexW = this.font.width(indexText);
            int displayColor = getNianxianColor((int) nianxian);
            gui.drawString(this.font, indexText, centerX - indexW / 2, centerY - 4, displayColor, true);
            String yearText = nianxian + "年";
            int yearW = this.font.width(yearText);
            gui.drawString(this.font, yearText, centerX - yearW / 2, centerY + 14, 0xE0E0E0, true);
        }

        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    private void setHunhuanColor(long nianxian) {
        if (nianxian >= 100000000) {
            RenderSystem.setShaderColor(0.00f, 1.00f, 0.00f, 1.0f);
        } else if (nianxian > 10000000) {
            RenderSystem.setShaderColor(0.00f, 1.00f, 1.00f, 1.0f);
        } else if (nianxian > 1000000) {
            RenderSystem.setShaderColor(1.00f, 0.60f, 0.00f, 1.0f);
        } else if (nianxian > 100000) {
            RenderSystem.setShaderColor(1.0f, 0.0f, 0.0f, 1.0f);
        } else if (nianxian >= 10000) {
            RenderSystem.setShaderColor(0.1f, 0.1f, 0.1f, 1.0f);
        } else if (nianxian >= 1000) {
            RenderSystem.setShaderColor(0.7f, 0.0f, 1.0f, 1.0f);
        } else if (nianxian >= 100) {
            RenderSystem.setShaderColor(1.0f, 1.0f, 0.0f, 1.0f);
        } else {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    private int getNianxianColor(int nianxian) {
        if (nianxian >= 100000000) return 0x999999;
        if (nianxian >= 10000000)  return 0x00A2FF;
        if (nianxian >= 1000000)   return 0xFFD700;
        if (nianxian >= 100000)    return 0xFF0000;
        if (nianxian >= 10000)     return 0x555555;
        if (nianxian >= 1000)      return 0xA020F0;
        if (nianxian >= 100)       return 0xFFFF00;
        return 0xFFFFFF;
    }


    // ==================== AttributeTabBar.Host 实现（暴露 protected 成员给工具类） ====================

    @Override
    public int leftPos() {
        return this.leftPos;
    }

    @Override
    public int topPos() {
        return this.topPos;
    }

    @Override
    public int imageWidth() {
        return this.imageWidth;
    }

    @Override
    public net.minecraft.client.gui.Font font() {
        return this.font;
    }

    @Override
    public void addWidget(net.minecraft.client.gui.components.AbstractWidget widget) {
        this.addRenderableWidget(widget);
    }
}

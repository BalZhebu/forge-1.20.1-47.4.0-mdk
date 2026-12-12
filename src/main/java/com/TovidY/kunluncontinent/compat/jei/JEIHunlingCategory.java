package com.TovidY.kunluncontinent.compat.jei;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.block.ModBlocks;
import com.TovidY.kunluncontinent.recipe.hunling.HunlingRitualRecipe;
import com.TovidY.kunluncontinent.recipe.hunling.RitualDimension;
import com.TovidY.kunluncontinent.recipe.hunling.RitualIngredient;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * JEI 里的汇灵台仪式页（<b>产出物品</b>版）：必需品居中，八座基座围成一圈，下面写精神力与耗时。
 *
 * <h3>布局为什么是「一圈」</h3>
 * <p>实际仪式就是「汇灵台摆中间、基座围一圈把供品送进去」，JEI 照这个形态画，
 * 玩家一眼就知道方块该怎么摆，不用去猜「8 个钻石是摆 8 座基座还是堆在一起」。</p>
 *
 * <h3>布局常量与绘制是共享的</h3>
 * <p>{@link JEIHunlingSpawnCategory}（召唤生物版）用的是<b>同一套坐标</b>，只换了产物槽的内容。
 * 所以这里把布局常量、底板、底部文字都做成 static，两页各画各的产物，其余完全一致。</p>
 */
public class JEIHunlingCategory implements IRecipeCategory<HunlingRitualRecipe> {

    public static final ResourceLocation UID = new ResourceLocation(KlMain.MOD_ID, "hunling_ritual");
    public static final RecipeType<HunlingRitualRecipe> TYPE =
            new RecipeType<>(UID, HunlingRitualRecipe.class);

    // ==================== 共享布局（召唤版同样引用这些） ====================

    public static final int WIDTH = 176;
    public static final int HEIGHT = 180;

    /** 椭圆圆心（也是必需品的槽心）。 */
    public static final int CENTER_X = 88;
    public static final int CENTER_Y = 54;
    public static final int RADIUS_X = 55;
    public static final int RADIUS_Y = 40;

    /** 基座槽上限（椭圆一圈最多摆得下这么多）。 */
    public static final int MAX_BASE_SLOTS = 8;

    /**
     * 这一条配方需要几座基座。
     *
     * <ul>
     *   <li>总件数 ≤ 8 → 一格一件，<b>有几件就有几座</b>（8 颗钻石 = 8 座）；</li>
     *   <li>总件数 &gt; 8 → 一格一种，<b>有几种就有几座</b>（4 种 ×3 = 4 座）。</li>
     * </ul>
     */
    public static int baseSlotCount(java.util.List<RitualIngredient> ingredients) {
        // 无副物品的仪式（神位定轨）不画基座：画一个空槽会让玩家以为还缺材料
        if (ingredients == null || ingredients.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (RitualIngredient ing : ingredients) {
            total += ing.count();
        }
        int slots = total <= MAX_BASE_SLOTS ? total : ingredients.size();
        return Math.max(0, Math.min(MAX_BASE_SLOTS, slots));
    }

    /**
     * 按实际座数算出基座槽的左上角坐标，从正上方开始顺时针均匀分布。
     *
     * <p>⚠️ 最靠下的那一座要额外下移 12px：中心槽下面还压着一个汇灵台方块槽，
     * 不挪的话两者会叠在一起，「汇灵台」看起来就像多出来的一座基座。</p>
     */
    public static int[][] baseSlotPositions(int count) {
        int n = Math.max(0, Math.min(MAX_BASE_SLOTS, count));
        int[][] out = new int[n][2];
        for (int i = 0; i < n; i++) {
            double angle = Math.toRadians(-90.0 + 360.0 * i / n);
            out[i][0] = (int) Math.round(CENTER_X + Math.cos(angle) * RADIUS_X) - 9;
            out[i][1] = (int) Math.round(CENTER_Y + Math.sin(angle) * RADIUS_Y) - 9;
        }
        // 所有落在圆心下方的点都往下让，否则 3 座、5 座这种奇数分布会左右不对称
        for (int i = 0; i < n; i++) {
            if (out[i][1] > CENTER_Y) {
                out[i][1] += 12;
            }
        }
        return out;
    }

    /** 基座方块槽相对物品槽的垂直偏移。 */
    public static final int BASE_ICON_DY = 14;

    public static final int RESULT_X = 79;
    public static final int RESULT_Y = 132;

    // ==================== 维度限制方框（右下角） ====================

    public static final int DIM_BOX_X = 124;
    public static final int DIM_BOX_Y = 126;
    public static final int DIM_BOX_W = 48;
    public static final int DIM_BOX_H = 46;

    // ==================== 共享绘制 ====================

    /** 底板 + 边框 + 一圈基座的虚线环。两页都先画这个。 */
    public static void drawCommonFrame(GuiGraphics graphics, int baseCount) {
        graphics.fill(0, 0, WIDTH, HEIGHT, 0xCC14141C);
        graphics.renderOutline(0, 0, WIDTH, HEIGHT, 0xFF3C3C4E);
        drawBaseRing(graphics, baseSlotPositions(baseCount));
    }

    /** 成品展示框 + 精神力 / 持续时间文字 + 「产物」标签。 */
    public static void drawFooter(GuiGraphics graphics, int spiritCost, int durationTicks) {
        var font = Minecraft.getInstance().font;

        // 成品展示框：套在产物槽外面一圈（槽在 draw 之后才渲染，框只能画在外围才看得见）
        graphics.fill(RESULT_X - 4, RESULT_Y - 4, RESULT_X + 22, RESULT_Y + 22, 0x55C8A020);
        graphics.renderOutline(RESULT_X - 4, RESULT_Y - 4, 26, 26, 0xFFE8C86A);

        String cost = "总 §5" + spiritCost + " §f精神力消耗";
        String time = "持续时间：§e" + String.format("%.1f", durationTicks / 20.0f) + "秒";
        graphics.drawString(font, cost, 12, 158, 0xFFE0E0E0, false);
        graphics.drawString(font, time, 12, 170, 0xFFE0E0E0, false);

        graphics.drawString(font, "§e产物", RESULT_X + 26, RESULT_Y + 5, 0xFFFFD54A, false);
    }

    /** 在相邻基座槽之间画短线段，围出一圈（只有一座时不画）。 */
    private static void drawBaseRing(GuiGraphics graphics, int[][] positions) {
        int n = positions.length;
        if (n < 2) {
            return;
        }
        for (int i = 0; i < n; i++) {
            int x1 = positions[i][0] + 9;
            int y1 = positions[i][1] + 9;
            int j = (i + 1) % n;
            int x2 = positions[j][0] + 9;
            int y2 = positions[j][1] + 9;

            int steps = 6;
            for (int s = 0; s < steps; s++) {
                float t0 = s / (float) steps;
                float t1 = (s + 0.45f) / steps;
                int px0 = (int) (x1 + (x2 - x1) * t0);
                int py0 = (int) (y1 + (y2 - y1) * t0);
                int px1 = (int) (x1 + (x2 - x1) * t1);
                int py1 = (int) (y1 + (y2 - y1) * t1);
                graphics.fill(Math.min(px0, px1), Math.min(py0, py1),
                        Math.max(px0, px1) + 1, Math.max(py0, py1) + 1, 0x55A090FF);
            }
        }
    }

    /**
     * 铺满 8 个基座：每格下面一个真实基座槽（可悬停），上面按顺序摆副物品。
     *
     * <h3>两种摆法（按总件数切换）</h3>
     * <ul>
     *   <li><b>总件数 ≤ 8</b>：<b>一格一件</b>。比如 8 颗钻石就铺满 8 格，最直观；</li>
     *   <li><b>总件数 &gt; 8</b>：<b>一格一种物品</b>，角标写数量。
     *       比如「极寒碎片×3 + 星辰石×3 + 寒心钢块×3 + 凛晶块×3」占 4 格，每格角标 3。</li>
     * </ul>
     *
     * <h3>⚠️ 为什么不能「填满 8 格、余量压最后一格」</h3>
     * <p>那版是按<b>件数</b>切槽的：12 件时前 7 格各一件、第 8 格塞 {@code 12-7=5}，
     * 但那 5 件里混着两种不同物品 —— 于是 JEI 上出现「寒心钢块 ×5」这种根本不存在的需求。
     * 现在改成按<b>物品种类</b>切槽，数量用角标表达，不会再张冠李戴。</p>
     */
    public static void fillBaseSlots(IRecipeLayoutBuilder builder, List<RitualIngredient> ingredients,
                                     ItemStack baseIcon) {
        int total = 0;
        for (RitualIngredient ing : ingredients) {
            total += ing.count();
        }

        List<ItemStack> slots = new ArrayList<>();
        if (total <= MAX_BASE_SLOTS) {
            // 一格一件
            for (RitualIngredient ing : ingredients) {
                for (int i = 0; i < ing.count(); i++) {
                    slots.add(ing.stack().copyWithCount(1));
                }
            }
        } else {
            // 一格一种，数量交给角标（原版物品栏也是这么表达的）
            for (RitualIngredient ing : ingredients) {
                slots.add(ing.stack().copyWithCount(Math.min(ing.count(), 64)));
            }
        }

        int count = baseSlotCount(ingredients);
        int[][] positions = baseSlotPositions(count);

        // 只画需要的那几座：有几件（或几种）就有几座，不留空基座
        for (int i = 0; i < count; i++) {
            builder.addSlot(RecipeIngredientRole.CATALYST,
                            positions[i][0], positions[i][1] + BASE_ICON_DY - 1)
                    .addItemStack(baseIcon.copy());

            var slot = builder.addSlot(RecipeIngredientRole.INPUT, positions[i][0], positions[i][1]);
            if (i < slots.size()) {
                slot.addItemStack(slots.get(i));
            }
        }
    }

    /** 中心两个槽：汇灵台本体（下）+ 必需品（上）。 */
    public static void fillCenterSlots(IRecipeLayoutBuilder builder, ItemStack catalyst, ItemStack altarIcon) {
        builder.addSlot(RecipeIngredientRole.CATALYST, CENTER_X - 9, CENTER_Y + BASE_ICON_DY - 1)
                .addItemStack(altarIcon.copy());
        builder.addSlot(RecipeIngredientRole.CATALYST, CENTER_X - 9, CENTER_Y - 9)
                .addItemStack(catalyst.copyWithCount(1));
    }

    /**
     * 右下角画「维度」方框。只有写了维度限制的配方才有。
     *
     * <p>方框本身在这里画；里面的物品槽由 {@link #fillDimensionSlot} 添加
     * （JEI 的槽总在 {@code draw()} 之后渲染，所以框要垫在下面）。</p>
     */
    public static void drawDimensionBox(GuiGraphics graphics, @Nullable RitualDimension dimension) {
        if (dimension == null) {
            return;
        }
        graphics.fill(DIM_BOX_X, DIM_BOX_Y, DIM_BOX_X + DIM_BOX_W, DIM_BOX_Y + DIM_BOX_H, 0xCC16222C);
        graphics.renderOutline(DIM_BOX_X, DIM_BOX_Y, DIM_BOX_W, DIM_BOX_H, 0xFF5AA0C8);
        graphics.drawString(Minecraft.getInstance().font, "§b维度",
                DIM_BOX_X + 4, DIM_BOX_Y + 3, 0xFF9AD8E0, false);
    }

    /**
     * 维度方框里的那个物品槽。
     *
     * <p>⚠️ 关键：给 ItemStack 设 {@code customName}，这样悬停显示的是
     * <b>维度名</b>（如「极寒冰域」）而不是物品本身的名字（如「极寒石」）——
     * 否则玩家会以为那是还缺的一份材料。</p>
     */
    public static void fillDimensionSlot(IRecipeLayoutBuilder builder, @Nullable RitualDimension dimension) {
        if (dimension == null) {
            return;
        }
        ItemStack icon = dimension.icon().copy();
        icon.setHoverName(Component.literal(dimension.displayName()));
        builder.addSlot(RecipeIngredientRole.CATALYST,
                        DIM_BOX_X + (DIM_BOX_W - 18) / 2, DIM_BOX_Y + 20)
                .addItemStack(icon);
    }

    // ==================== 实例 ====================

    private final IDrawable background;
    private final IDrawable icon;

    /** 底座 / 汇灵台方块图标（构造时建一次，避免每帧 new）。 */
    private final ItemStack baseIcon;
    private final ItemStack altarIcon;

    public JEIHunlingCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.baseIcon = new ItemStack(ModBlocks.HUNLING_ALTAR_BASE.get());
        this.altarIcon = new ItemStack(ModBlocks.HUNLING_ALTAR.get());
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, this.altarIcon.copy());
    }

    @Override
    public RecipeType<HunlingRitualRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("汇灵台仪式");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Nullable
    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void draw(HunlingRitualRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        this.background.draw(graphics, 0, 0);
        drawCommonFrame(graphics, baseSlotCount(recipe.getRitualIngredients()));
        drawFooter(graphics, recipe.getSpiritCost(), recipe.getDurationTicks());
        drawDimensionBox(graphics, recipe.getDimensionRequirement());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, HunlingRitualRecipe recipe, IFocusGroup focuses) {
        fillBaseSlots(builder, recipe.getRitualIngredients(), this.baseIcon);
        fillCenterSlots(builder, recipe.getCatalyst(), this.altarIcon);

        builder.addSlot(RecipeIngredientRole.OUTPUT, RESULT_X, RESULT_Y)
                .addItemStack(recipe.getResult());

        fillDimensionSlot(builder, recipe.getDimensionRequirement());
    }
}

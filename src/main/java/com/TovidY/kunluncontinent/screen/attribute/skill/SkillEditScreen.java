package com.TovidY.kunluncontinent.screen.attribute.skill;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem;
import com.TovidY.kunluncontinent.item.baseskillist.SkillRanges;
import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.network.NetworkHandler;
import com.TovidY.kunluncontinent.network.client.C2SSkillTuningPacket;
import com.TovidY.kunluncontinent.screen.KunlunScreenBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/**
 * 「技能编辑」面板 —— 左边选技能，右边只改两个数字。
 *
 * <pre>
 *  ┌ 技能编辑 ────────────────────────────────────────────────────┐
 *  │ 当前武魂：磐石巨猿            │ 第九魂技「不周倾」            │
 *  │ [图] 第一魂技「山崩」 1.0 1.0 │ 伤害   [-] [1.50] [+]  ×4.50  │
 *  │ [图] 第二魂技「裂地」 1.0 1.0 │ 范围   [-] [1.00] [+]  20 格  │
 *  │ [图] …                        │ 精神力 80 → 4320              │
 *  │                               │ [重置]                        │
 *  │                               │ 越往上调，精神力越贵          │
 *  └──────────────────────────────────────────────────────────────┘
 * </pre>
 *
 * <h3>怎么用</h3>
 * <ul>
 *   <li>点 <b>[ - ]</b> / <b>[ + ]</b> 一步步调（每次 0.1），不用打字；</li>
 *   <li>也可以直接点数字框打字：<b>点进去就是全选状态</b>，直接敲数字会盖掉原值，
 *       想小改就先按 ← / Backspace 去掉高亮再输；回车生效，Esc 取消；</li>
 *   <li>填 <b>1.00</b> = 技能原本的强度；<b>0.50</b> = 一半；<b>1.50</b> = 强一半。
 *       可填 0.33 ~ 10；</li>
 *   <li>精神力 = 原消耗 × 系数，<b>3 倍以内正常涨，超过 3 倍开始翻倍暴涨</b>；</li>
 *   <li>只加 buff 的技能（武魂真身这类）没有伤害也没有范围，面板直接显示「不能调整」。</li>
 * </ul>
 */
public class SkillEditScreen extends KunlunScreenBase {

    private static final int DESIGN_WIDTH = 520;
    private static final int DESIGN_HEIGHT = 200;

    private static final int ROW_H = 16;
    private static final int LIST_W = 292;
    /** 右侧编辑区宽度（从 editorX 到面板右边缘）。 */
    private static final int EDIT_W = 204;

    private static final int BOX_W = 58;
    private static final int BOX_H = 16;
    private static final int BTN_W = 16;

    private static final int LABEL_W = 34;
    private static final int CTRL_X = LABEL_W;
    private static final int RESULT_X = 132;
    private static final int RESET_W = 52;

    private static final int NAME_MAX_W = 192;

    private final PlayerAttributeCapability cap;
    private BaseSkillItem[] skills = new BaseSkillItem[0];
    private int selected = 0;

    /** 正在编辑哪个框：0 = 没在编辑，1 = 伤害，2 = 范围。 */
    private int editing = 0;
    /** 刚点进框时为 true：下一次打字 / 删除先整段清掉（等价于「全选」）。 */
    private boolean selectAll = false;

    private String dmgText = "1.00";
    private String rangeText = "1.00";

    public SkillEditScreen(PlayerAttributeCapability cap) {
        super(Component.literal("技能编辑"), DESIGN_WIDTH, DESIGN_HEIGHT);
        this.cap = cap;
        refreshSkills();
        loadTexts();
    }

    private void refreshSkills() {
        if (this.cap == null) return;
        String wuhun = this.cap.getWuhunName();
        BaseSkillItem[] found = wuhun == null ? null : this.cap.getWuhunSkillsMap().get(wuhun);
        this.skills = found == null ? new BaseSkillItem[0] : found;
    }

    private BaseSkillItem selectedSkill() {
        return this.selected >= 0 && this.selected < this.skills.length ? this.skills[this.selected] : null;
    }

    private boolean hasDamage(BaseSkillItem skill) {
        return skill != null && skill.getDamageMultiplier() > 0.0f;
    }

    private boolean hasRange(BaseSkillItem skill) {
        return skill != null && SkillRanges.hasRange(SkillTuning.idOf(skill));
    }

    /** 伤害和范围都没有 → 一个数也不给改。 */
    private boolean notEditable(BaseSkillItem skill) {
        return !hasDamage(skill) && !hasRange(skill);
    }

    private void loadTexts() {
        BaseSkillItem s = selectedSkill();
        if (s == null || this.cap == null) {
            this.dmgText = "1.00";
            this.rangeText = "1.00";
            return;
        }
        String id = SkillTuning.idOf(s);
        this.dmgText = fmt(this.cap.getSkillDamageScale(id));
        this.rangeText = fmt(this.cap.getSkillRangeScale(id));
    }

    private static String fmt(float v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    // ==================== 布局 ====================

    private int left() {
        return this.width / 2 - DESIGN_WIDTH / 2 + 4;
    }

    private int top() {
        return this.height / 2 - DESIGN_HEIGHT / 2 + 4;
    }

    private int listRowY(int row) {
        return top() + 30 + row * ROW_H;
    }

    private int editorX() {
        return left() + LIST_W + 12;
    }

    private int editorRight() {
        return editorX() + EDIT_W;
    }

    /** 编辑区第 r 行（0 起）的基线。 */
    private int rowY(int r) {
        return top() + 48 + r * 24;
    }

    private int boxX() {
        return editorX() + CTRL_X + BTN_W + 2;
    }

    private int plusX() {
        return boxX() + BOX_W + 2;
    }

    // ==================== 绘制 ====================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        int right = x + DESIGN_WIDTH - 8;
        int bottom = y + DESIGN_HEIGHT - 8;

        g.fill(x, y, right, bottom, 0xE0202024);
        g.fill(x, y, right, y + 1, 0xFF8A6D3B);
        g.fill(x, bottom - 1, right, bottom, 0xFF8A6D3B);
        g.fill(x, y, x + 1, bottom, 0xFF8A6D3B);
        g.fill(right - 1, y, right, bottom, 0xFF8A6D3B);

        g.drawString(this.font, "§6§l技能编辑", x + 8, y + 6, 0xFFFFFF, false);
        g.drawString(this.font, "§8左边选技能，右边用 [ - ] [ + ] 调", x + 76, y + 7, 0xFFFFFF, false);

        drawSkillList(g, mouseX, mouseY);
        drawEditor(g, mouseX, mouseY);

        int splitX = x + LIST_W + 6;
        g.fill(splitX, y + 20, splitX + 1, bottom - 8, 0x60FFFFFF);
    }

    private void drawSkillList(GuiGraphics g, int mouseX, int mouseY) {
        int x = left() + 4;
        String wuhun = this.cap == null ? "-" : this.cap.getWuhunName();
        g.drawString(this.font, "§7当前武魂：§f" + wuhun, x, top() + 20, 0xFFFFFF, false);

        if (this.skills.length == 0) {
            g.drawString(this.font, "§8（这个武魂没有已解锁的魂技）", x, listRowY(0), 0xFFFFFF, false);
            return;
        }

        for (int i = 0; i < this.skills.length; i++) {
            BaseSkillItem skill = this.skills[i];
            if (skill == null) continue;
            int ry = listRowY(i);
            boolean hover = mouseX >= x - 2 && mouseX <= x + LIST_W && mouseY >= ry - 1 && mouseY <= ry + ROW_H - 1;
            if (i == this.selected) {
                g.fill(x - 2, ry - 1, x + LIST_W, ry + ROW_H - 1, 0x804A6EA8);
            } else if (hover) {
                g.fill(x - 2, ry - 1, x + LIST_W, ry + ROW_H - 1, 0x40FFFFFF);
            }

            g.renderItem(new ItemStack(skill), x, ry);

            String id = SkillTuning.idOf(skill);
            boolean locked = notEditable(skill);
            g.drawString(this.font, (locked ? "§8" : "§f") + trimName(skill.getName(ItemStack.EMPTY).getString(), NAME_MAX_W),
                    x + 20, ry + 4, 0xFFFFFF, false);

            // 只在调过的时候才显示数值，全是 1.00 就留白，少一点干扰
            float d = this.cap == null ? 1.0f : this.cap.getSkillDamageScale(id);
            float r = this.cap == null ? 1.0f : this.cap.getSkillRangeScale(id);
            String tag;
            if (locked) {
                tag = "§8不可改";
            } else if (Math.abs(d - 1.0f) < 0.005f && Math.abs(r - 1.0f) < 0.005f) {
                tag = "";
            } else {
                tag = String.format("§e伤%.2f §7/ §e范%.2f", d, r);
            }
            if (!tag.isEmpty()) {
                g.drawString(this.font, tag, x + LIST_W - this.font.width(tag), ry + 4, 0xFFFFFF, false);
            }
        }
    }

    private void drawEditor(GuiGraphics g, int mouseX, int mouseY) {
        BaseSkillItem skill = selectedSkill();
        int ex = editorX();
        if (skill == null) {
            g.drawString(this.font, "§8左边选一个技能", ex, top() + 26, 0xFFFFFF, false);
            return;
        }

        g.drawString(this.font, "§6" + trimName(skill.getName(ItemStack.EMPTY).getString(), EDIT_W),
                ex, top() + 22, 0xFFFFFF, false);
        g.fill(ex, top() + 34, editorRight(), top() + 35, 0x40FFFFFF);

        if (notEditable(skill)) {
            g.drawString(this.font, "§7这个技能不加伤害、也没有范围，", ex, top() + 52, 0xFFFFFF, false);
            g.drawString(this.font, "§7所以没有能调的东西。", ex, top() + 66, 0xFFFFFF, false);
            return;
        }

        boolean dmgOn = hasDamage(skill);
        boolean rangeOn = hasRange(skill);
        float dmgScale = parse(this.dmgText, 1.0f);
        float rangeScale = parse(this.rangeText, 1.0f);

        int row = 0;
        if (dmgOn) {
            int y = rowY(row);
            g.drawString(this.font, "§7伤害", ex, y, 0xFFFFFF, false);
            drawStepRow(g, y, this.dmgText, this.editing == 1, mouseX, mouseY);
            g.drawString(this.font, String.format("§f×%.2f", skill.getDamageMultiplier() * dmgScale),
                    ex + RESULT_X, y, 0xFFFFFF, false);
            row++;
        }
        if (rangeOn) {
            int y = rowY(row);
            g.drawString(this.font, "§7范围", ex, y, 0xFFFFFF, false);
            drawStepRow(g, y, this.rangeText, this.editing == 2, mouseX, mouseY);
            g.drawString(this.font, String.format("§f%.0f 格", SkillRanges.defaultRange(SkillTuning.idOf(skill)) * rangeScale),
                    ex + RESULT_X, y, 0xFFFFFF, false);
            row++;
        }

        // ── 精神力：原值 → 调完的值 ──
        int my = rowY(row);
        float baseCost = skill.getFinalCost(costMultiplierOfSelected());
        float factor = skill.isCostTunable()
                ? SkillTuning.manaFactor(dmgOn ? dmgScale : 1.0f) * SkillTuning.manaFactor(rangeOn ? rangeScale : 1.0f)
                : 1.0f;
        float actual = baseCost * factor;

        g.drawString(this.font, "§7精神力", ex, my, 0xFFFFFF, false);
        String mana = Math.abs(factor - 1.0f) < 0.005f
                ? String.format("§e%.0f", baseCost)
                : String.format("§7%.0f §8→ %s%.0f", baseCost, factor > 1.02f ? "§c" : "§a", actual);
        g.drawString(this.font, mana, ex + RESULT_X, my, 0xFFFFFF, false);

        // ── 重置 ──
        int btnY = rowY(row) + 26;
        boolean hover = mouseX >= ex && mouseX <= ex + RESET_W && mouseY >= btnY && mouseY <= btnY + 16;
        g.fill(ex, btnY, ex + RESET_W, btnY + 16, hover ? 0xC06B4A2A : 0x80403020);
        g.drawString(this.font, "§f重置", ex + (RESET_W - this.font.width("重置")) / 2, btnY + 4, 0xFFFFFF, false);

        // ── 一句话提示 ──
        g.drawString(this.font, "§8填 1.00 = 原强度，越高越强", ex, btnY + 24, 0xFFFFFF, false);
        g.drawString(this.font, "§8但精神力也越贵（×3 以上暴涨）", ex, btnY + 35, 0xFFFFFF, false);
    }

    /** 一行控件：[ - ] [ 数字框 ] [ + ]。 */
    private void drawStepRow(GuiGraphics g, int y, String text, boolean focused, int mouseX, int mouseY) {
        int ex = editorX();
        int by = y - 4;

        boolean minusHover = inRect(ex + CTRL_X, by, BTN_W, BOX_H, mouseX, mouseY);
        boolean plusHover = inRect(plusX(), by, BTN_W, BOX_H, mouseX, mouseY);

        drawButton(g, ex + CTRL_X, by, "-", minusHover);

        int bx = boxX();
        boolean boxHover = inRect(bx, by, BOX_W, BOX_H, mouseX, mouseY);
        g.fill(bx, by, bx + BOX_W, by + BOX_H, focused ? 0xFF2A3550 : (boxHover ? 0xFF23232A : 0xFF1A1A1E));
        g.renderOutline(bx, by, BOX_W, BOX_H, focused ? 0xFF7FB2FF : 0xFF5A5A62);

        int tx = bx + 4;
        int ty = by + 5;
        if (!text.isEmpty()) {
            if (focused && this.selectAll) {
                g.fill(tx - 1, ty - 1, tx + this.font.width(text) + 1, ty + 9, 0xFF3D6BB3);
            }
            g.drawString(this.font, text, tx, ty, 0xFFFFFFFF, false);
        }
        if (focused && (System.currentTimeMillis() / 500L) % 2 == 0) {
            int cx = tx + (text.isEmpty() ? 0 : this.font.width(text));
            g.fill(cx, ty - 1, cx + 1, ty + 9, 0xFFFFFFFF);
        }

        drawButton(g, plusX(), by, "+", plusHover);
    }

    private void drawButton(GuiGraphics g, int x, int y, String label, boolean hover) {
        g.fill(x, y, x + BTN_W, y + BOX_H, hover ? 0xFF3A4658 : 0xFF252830);
        g.renderOutline(x, y, BTN_W, BOX_H, 0xFF5A5A62);
        g.drawString(this.font, label, x + (BTN_W - this.font.width(label)) / 2, y + 5, 0xFFDDDDDD, false);
    }

    private static boolean inRect(int x, int y, int w, int h, double mx, double my) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    /** 按像素宽截断，超出补「…」。 */
    private String trimName(String name, int maxWidth) {
        if (this.font.width(name) <= maxWidth) return name;
        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (this.font.width(sb.toString() + c + "…") > maxWidth) break;
            sb.append(c);
        }
        return sb + "…";
    }

    /** 当前选中槽位的「年限消耗系数」——和轮盘显示口径一致。 */
    private float costMultiplierOfSelected() {
        BaseSkillItem skill = selectedSkill();
        if (skill == null || this.cap == null) return 1.0f;
        String wuhun = this.cap.getWuhunName();
        List<MobAttributeCapability> rings = this.cap.getMonsterCapabilityLists().get(wuhun);
        if (rings != null && this.selected < rings.size()) {
            return skill.getCostMultiplier((int) rings.get(this.selected).getNianxian());
        }
        return 1.0f;
    }

    // ==================== 交互 ====================

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left() + 4;

        for (int i = 0; i < this.skills.length; i++) {
            int ry = listRowY(i);
            if (mx >= x - 2 && mx <= x + LIST_W && my >= ry - 1 && my <= ry + ROW_H - 1) {
                commitEdit();
                this.selected = i;
                loadTexts();
                return true;
            }
        }

        BaseSkillItem skill = selectedSkill();
        if (skill != null && !notEditable(skill)) {
            int ex = editorX();
            int row = 0;
            boolean dmgOn = hasDamage(skill);
            boolean rangeOn = hasRange(skill);

            if (dmgOn && clickStepRow(ex, rowY(row), mx, my, this.dmgText, 1, skill)) return true;
            if (dmgOn) row++;
            if (rangeOn && clickStepRow(ex, rowY(row), mx, my, this.rangeText, 2, skill)) return true;
            if (rangeOn) row++;

            int btnY = rowY(row) + 26;
            if (mx >= ex && mx <= ex + RESET_W && my >= btnY && my <= btnY + 16) {
                this.editing = 0;
                this.selectAll = false;
                this.dmgText = "1.00";
                this.rangeText = "1.00";
                applyAndSend(1.0f, 1.0f);
                return true;
            }
        }

        commitEdit();
        return super.mouseClicked(mx, my, button);
    }

    /** 处理一行的 - / 框 / + 点击；命中返回 true。 */
    private boolean clickStepRow(int ex, int y, double mx, double my, String text, int which,
                                 BaseSkillItem skill) {
        int by = y - 4;
        int bx = boxX();

        if (inRect(bx, by, BOX_W, BOX_H, mx, my)) {
            commitEdit();
            this.editing = which;
            this.selectAll = true;   // 点进去就全选，直接打字即可覆盖
            return true;
        }
        if (inRect(ex + CTRL_X, by, BTN_W, BOX_H, mx, my)) {
            step(which, -0.1f);
            return true;
        }
        if (inRect(plusX(), by, BTN_W, BOX_H, mx, my)) {
            step(which, 0.1f);
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.editing != 0) {
            // 全角数字/句点也认（中文输入法下偶尔会送全角）
            char c = codePoint;
            if (c >= '０' && c <= '９') c = (char) ('0' + (c - '０'));
            else if (c == '．' || c == '。') c = '.';

            if ((c >= '0' && c <= '9') || c == '.') {
                String cur = currentText();
                if (this.selectAll) {
                    // 全选状态下第一次输入 = 覆盖原值
                    cur = "";
                    this.selectAll = false;
                }
                if (cur.length() >= 5) return true;
                if (c == '.' && cur.contains(".")) return true;
                setCurrentText(cur + c);
            }
            return true;   // 编辑中吞掉其它字符，避免误触按键
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.editing != 0) {
            if (keyCode == 259 || keyCode == 261) {   // Backspace / Delete
                if (this.selectAll) {
                    setCurrentText("");
                    this.selectAll = false;
                } else {
                    String cur = currentText();
                    setCurrentText(cur.isEmpty() ? "" : cur.substring(0, cur.length() - 1));
                }
                return true;
            }
            if (keyCode == 257 || keyCode == 335) {   // Enter / 小键盘 Enter
                commitEdit();
                return true;
            }
            if (keyCode == 256) {                     // Esc：只退出编辑，不关面板
                this.editing = 0;
                this.selectAll = false;
                loadTexts();
                return true;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private String currentText() {
        return this.editing == 2 ? this.rangeText : this.dmgText;
    }

    private void setCurrentText(String text) {
        if (this.editing == 2) this.rangeText = text;
        else this.dmgText = text;
    }

    /** 提交当前输入：换算 → 夹取 → 写客户端镜像 + 发包。 */
    private void commitEdit() {
        if (this.editing == 0) return;
        BaseSkillItem skill = selectedSkill();
        this.editing = 0;
        this.selectAll = false;
        if (skill == null || this.cap == null) {
            loadTexts();
            return;
        }
        String id = SkillTuning.idOf(skill);
        float dmg = hasDamage(skill) ? SkillTuning.clamp(parse(this.dmgText, 1.0f)) : 1.0f;
        float range = hasRange(skill) ? SkillTuning.clamp(parse(this.rangeText, 1.0f)) : 1.0f;
        applyAndSend(dmg, range);
    }

    /** 「[ - ] / [ + ]」一步一步调（不需要打字）。 */
    private void step(int which, float delta) {
        commitEdit();
        BaseSkillItem skill = selectedSkill();
        if (skill == null || this.cap == null) return;
        String id = SkillTuning.idOf(skill);

        float dmg = this.cap.getSkillDamageScale(id);
        float range = this.cap.getSkillRangeScale(id);
        if (which == 1 && hasDamage(skill)) dmg = round2(SkillTuning.clamp(dmg + delta));
        if (which == 2 && hasRange(skill)) range = round2(SkillTuning.clamp(range + delta));

        applyAndSend(dmg, range);
    }

    private void applyAndSend(float dmg, float range) {
        BaseSkillItem skill = selectedSkill();
        if (skill == null || this.cap == null) return;
        String id = SkillTuning.idOf(skill);
        this.dmgText = fmt(dmg);
        this.rangeText = fmt(range);
        this.cap.setSkillTuning(id, dmg, range);
        NetworkHandler.INSTANCE.sendToServer(new C2SSkillTuningPacket(id, dmg, range));
    }

    private static float round2(float v) {
        return Math.round(v * 100.0f) / 100.0f;
    }

    /** 容错解析："" / "." / 乱码 → fallback（空框按 1.00 算，正好等于原强度）。 */
    private static float parse(String text, float fallback) {
        if (text == null || text.isEmpty() || text.equals(".")) return fallback;
        try {
            return Float.parseFloat(text);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void onClose() {
        commitEdit();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

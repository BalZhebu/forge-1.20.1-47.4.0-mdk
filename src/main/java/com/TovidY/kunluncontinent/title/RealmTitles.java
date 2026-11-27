package com.TovidY.kunluncontinent.title;

import com.TovidY.kunluncontinent.capability.CapabilityRegistryHandler;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * 修为称号：等级段对应的「魂士 / 魂师 / 大魂师 / 魂尊 … 封号斗罗 / 极限斗罗」。
 *
 * <h3>数据从哪来</h3>
 * <p>不重复定义一套：直接转调 {@link CapabilityRegistryHandler#getNpcTitleByLevel(int)} 和
 * {@link CapabilityRegistryHandler#getNpcTitleColorPrefix(int)} —— NPC 和玩家本来就该共用同一套境界表，
 * 分成两份早晚会对不上。以后要加「特殊称号（神位、活动）」时，在这个类里加一层覆盖，
 * 比改 {@code CapabilityRegistryHandler} 更安全。</p>
 *
 * <h3>后续扩展点</h3>
 * <ul>
 *   <li>自定义称号（面板里选的）→ 在 {@link #titleOf(Player)} 里优先读玩家身上的 NBT；</li>
 *   <li>称号面板 → 直接调 {@link #allTitles()} 拿全部可选列表。</li>
 * </ul>
 */
public final class RealmTitles {

    /** 玩家 NBT 里存自定义称号的键（暂时没用到，面板做好后再读）。 */
    public static final String NBT_CUSTOM_TITLE = "KunlunTitle";

    private RealmTitles() {
    }

    /** 等级 → 称号（如 30 级 = 魂尊）。 */
    public static String of(int level) {
        return CapabilityRegistryHandler.getNpcTitleByLevel(level);
    }

    /** 等级 → 配色前缀（§9 这种）。 */
    public static String colorOf(int level) {
        return CapabilityRegistryHandler.getNpcTitleColorPrefix(level);
    }

    /** 读玩家当前等级（取不到 capability 时按 0 级算）。 */
    public static int levelOf(Player player) {
        return player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(PlayerAttributeCapability::getDengji)
                .orElse(0);
    }

    /**
     * 玩家当前该显示的称号。
     *
     * <p>现在的规则就是「等级对应的境界」；面板做好之后，在这里优先返回
     * {@link #NBT_CUSTOM_TITLE}，没有再用等级默认值。</p>
     */
    public static String titleOf(Player player) {
        return of(levelOf(player));
    }

    /** 带颜色的称号文本，可直接拼进聊天/名牌。 */
    public static Component colored(Player player) {
        int level = levelOf(player);
        return Component.literal(colorOf(level) + of(level));
    }

    /** 全部称号（低 → 高），给未来的称号面板用。 */
    public static String[] allTitles() {
        return new String[]{
                "魂士", "魂师", "大魂师", "魂尊", "魂宗",
                "魂王", "魂帝", "魂圣", "魂斗罗", "封号斗罗", "极限斗罗"
        };
    }

    /** 该称号需要的等级下限（与 {@link #allTitles()} 一一对应），面板做等级锁时用。 */
    public static int[] titleLevels() {
        return new int[]{0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 99};
    }
}

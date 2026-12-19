package com.TovidY.kunluncontinent.event.client;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerHunhuanAPI;
import net.minecraft.client.Minecraft;

/**
 * 生物名牌「| 最少精神力消耗：XXX」的客户端显示工具。
 *
 * <p>名字本身会写进实体 NBT，对所有玩家一致，不能用来做按玩家开关；
 * 所以这里只在客户端调用 {@code Entity#getDisplayName()} 的渲染路径上按本地玩家配置动态拼接。
 * 打开 = 后缀出现，关闭 = 后缀消失，均不触碰实体数据。</p>
 */
public class AbsorbCostNameTagHandler {

    /** 是否显示（读本地玩家配置；默认开）。 */
    public static boolean isEnabled() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;
        PlayerAttributeCapability cap = mc.player
                .getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).orElse(null);
        if (cap == null) return true;
        return cap.isConfigOpen(PlayerAttributeCapability.CONFIG_ABSORB_COST_DISPLAY);
    }

    /**
     * 根据本地玩家配置，在显示文本后追加/剥离「| 最少精神力消耗：XXX」。
     * 会先剥掉可能残留在旧存档 customName 里的同名后缀，避免重复。
     */
    public static String applyCostSuffix(String text, long nianxian) {
        if (text == null) return null;
        int old = text.indexOf(PlayerHunhuanAPI.ABSORB_COST_SUFFIX_PREFIX);
        if (old >= 0) {
            text = text.substring(0, old);
        }
        if (!isEnabled()) {
            return text;
        }
        return text + PlayerHunhuanAPI.ABSORB_COST_SUFFIX_PREFIX
                + PlayerHunhuanAPI.formatAbsorbJingshenCost(nianxian);
    }
}

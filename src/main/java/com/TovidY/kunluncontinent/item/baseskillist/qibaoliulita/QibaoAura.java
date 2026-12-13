package com.TovidY.kunluncontinent.item.baseskillist.qibaoliulita;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapability;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.BuffToggleState;
import com.TovidY.kunluncontinent.item.baseskillist.zhenshen.ZhenshenState;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.server.level.ServerPlayer;

/**
 * 七宝琉璃塔<b>增益环绕</b>的状态开关（服务端）。
 *
 * <p>只要身上挂着任意七宝增益（1~6 开关 / 护体 / 无敌 / 真身），
 * 就把 capability 的 {@code qibaoAuraActive} 置 true —— 客户端
 * {@code QibaoAuraRenderer} 据此渲染蓝色半透明光罩（着色器 {@code qibao_aura}）。</p>
 *
 * <p><b>只在状态变化时同步</b>（{@code SynsAPI.synsPlayerAttribute}），
 * 不会每 tick 发包。真身 / 护体 / 无敌这些"非 BuffToggleState"的状态
 * 也一并在 {@link #hasAura} 里覆盖。</p>
 *
 * <h3>为什么放 capability 而不是继续用服务端粒子</h3>
 * <p>改着色器渲染后，客户端每帧都要知道"该不该画"，而开关状态在
 * persistentData（纯服务端）。capability 的布尔位会随
 * {@code SPacketPlayerAttribute} 同步给本人，正好满足；
 * 代价是<b>只有自己能看见自己的光罩</b>（和天使之翼同限制）。</p>
 */
public final class QibaoAura {

    /** 六个增益开关的 id（与各技能 getToggleId 对应）。 */
    private static final String[] TOGGLE_IDS = {
            "qibao_li", "qibao_su", "qibao_hun", "qibao_fang", "qibao_gong", "qibao_zeng"
    };

    private QibaoAura() {
    }

    /** 服务端每 tick 调用（PWPlayerTickEvent）：同步「脚下光环道数」给客户端。 */
    public static void tick(ServerPlayer player) {
        int rings = countAura(player);
        player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
            if (cap.getQibaoAuraRings() != rings) {
                cap.setQibaoAuraRings(rings);
                SynsAPI.synsPlayerAttribute(player);
            }
        });
    }

    /**
     * 当前该显示几道光环：<b>一个七宝增幅一道环</b>
     * （六个增益开关各算一道，七宝真身再算一道）。
     *
     * <p>护体 / 无敌是保命技、不是增幅，不参与计数。</p>
     */
    public static int countAura(ServerPlayer player) {
        int rings = 0;
        for (String id : TOGGLE_IDS) {
            if (BuffToggleState.isActive(player, id)) {
                rings++;
            }
        }
        if (ZhenshenState.isQibaoliuliZhenshen(player)) {
            rings++;
        }
        return rings;
    }
}

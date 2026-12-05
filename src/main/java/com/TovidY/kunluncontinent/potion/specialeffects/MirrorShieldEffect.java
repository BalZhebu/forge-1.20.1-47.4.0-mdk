package com.TovidY.kunluncontinent.potion.specialeffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 邪魔镜护盾的<b>客户端渲染标记</b>。
 *
 * <p>护盾本体是纯服务端状态机（{@code LanyinShield}：绝对免伤一次 + 15 秒到时）。
 * 本效果只负责两件事：</p>
 * <ol>
 *   <li>告诉客户端「这个玩家身上有盾」，{@code LanyinBindRenderer} 据此画出镜面穹顶；</li>
 *   <li>时长与服务端护盾一致（15 秒），护盾破碎 / 替换时服务端同步移除 / 重挂。</li>
 * </ol>
 */
public class MirrorShieldEffect extends MobEffect {

    public MirrorShieldEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7CE8FF);
    }
}

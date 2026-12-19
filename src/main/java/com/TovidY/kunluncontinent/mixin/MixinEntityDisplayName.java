package com.TovidY.kunluncontinent.mixin;

import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapability;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 给「不能改 customName」的怪物补上「-----X年」的<b>显示名</b>，
 * 并在客户端按本地玩家配置决定是否追加「| 最少精神力消耗：XXX」。
 *
 * <h3>为什么需要这个 Mixin</h3>
 * <p>正常情况下年限是写进 {@code entity.setCustomName(...)} 的，但有些 mod 把
 * 「有没有自定义名」写进了持久化判定里 —— 典型是 Alex's Mobs 的宇宙鳕鱼：</p>
 * <pre>
 *   requiresCustomPersistence() = super || hasCustomName() || fromBucket()
 *   removeWhenFarAway(d)        = !fromBucket() && !hasCustomName()
 * </pre>
 * <p>给它改名会同时导致「永不despawn」+「不参与刷怪上限统计」，
 * 而 {@code NaturalSpawner.createState} 正是靠
 * {@code if (isPersistenceRequired() || requiresCustomPersistence()) continue;} 跳过统计的 ——
 * 于是末地会以每区块每 tick 的速度无限刷宇宙鳕鱼。</p>
 *
 * <p>所以 {@code CapabilityRegistryHandler} 在命名后会复核持久化语义，翻转就回滚。
 * 但回滚之后头顶就看不到年限了。本 Mixin 负责把这部分补回来：</p>
 * <ul>
 *   <li><b>只改显示</b>：注入 {@link Entity#getDisplayName()} 的返回值，
 *       不写 NBT、不碰 {@code customName}，对去刷/上限/驯服判定零影响；</li>
 *   <li><b>只兜底</b>：{@code hasCustomName()} 为真时直接在其显示名上处理；</li>
 *   <li><b>两端都生效</b>：客户端实体的 {@code MobAttributeCapability} 由
 *       {@code SPacketEntityAttribute} 同步（{@code ClientPacketHandlers#entityAttribute}），
 *       所以渲染时拿得到年限；服务端的死亡消息、聊天、BossBar 同样走 getDisplayName()。</li>
 * </ul>
 *
 * <p><b>「吸收魂环消耗显示」</b>：因为生物名会写进实体 NBT，一旦写死就无法按玩家隐藏；
 * 所以后缀<b>只在客户端显示时</b>按本地玩家的配置位动态拼接（关掉即不拼），
 * 完全不进 customName。</p>
 */
@Mixin(Entity.class)
public abstract class MixinEntityDisplayName {

    /** 与 {@code CapabilityRegistryHandler} 里的分档完全一致，避免两处颜色对不上。 */
    @Unique
    private static String kunlun$colorPrefix(long nianxian) {
        if (nianxian >= 10000000L) return "§c§l";
        if (nianxian >= 100000L) return "§c";
        if (nianxian >= 10000L) return "§0";
        if (nianxian >= 1000L) return "§5";
        if (nianxian >= 100L) return "§e";
        return "§f";
    }

    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void kunlun$appendNianxian(CallbackInfoReturnable<Component> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Mob mob)) {
            return;
        }
        MobAttributeCapability cap = mob.getCapability(MobAttributeCapabilityProvider.CAPABILITY).orElse(null);
        if (cap == null) {
            return;
        }
        long nianxian = cap.getNianxian();
        if (nianxian <= 0) {
            return;
        }

        boolean hasCustom = mob.hasCustomName();
        Component current = cir.getReturnValue();
        if (hasCustom && current == null) {
            return;
        }

        String text;
        if (!hasCustom) {
            // 兜底：customName 被回滚的怪，显示名自己拼年限
            text = mob.getName().getString() + "-----" + kunlun$colorPrefix(nianxian) + nianxian + "年";
        } else {
            text = current.getString();
        }

        boolean client = self.level() != null && self.level().isClientSide;
        if (client) {
            // 客户端渲染名牌时按本地玩家配置动态拼接「| 最少精神力消耗：XXX」
            String withCost = com.TovidY.kunluncontinent.event.client.AbsorbCostNameTagHandler
                    .applyCostSuffix(text, nianxian);
            if (withCost.equals(text) && hasCustom) {
                return; // 没变化且是自定义名：保留原 Component（不丢其它 mod 的样式/事件）
            }
            text = withCost;
        } else if (!hasCustom) {
            // 服务端仅兜底年限显示；消耗后缀是纯客户端按玩家配置渲染的，不写进名字
        } else {
            return; // 服务端自定义名保持原样
        }

        cir.setReturnValue(Component.literal(text));
    }
}

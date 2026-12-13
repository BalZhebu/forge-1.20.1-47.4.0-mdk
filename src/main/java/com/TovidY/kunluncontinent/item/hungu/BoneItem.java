package com.TovidY.kunluncontinent.item.hungu;

import com.TovidY.kunluncontinent.capability.itemattribute.ItemAttribute;
import com.TovidY.kunluncontinent.capability.itemattribute.ItemAttributeCapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 魂骨本体（7 件共用这个类）。
 *
 * <h3>年限存在哪</h3>
 * <p>年限 / 来源 / 词条全在 <b>物品能力</b> {@code ItemAttributeCapability} 里，
 * 存档时由 Forge 写进 {@code tag.ForgeCaps}。</p>
 *
 * <h3>🐞 为什么以前「有概率出现无年限魂骨」</h3>
 * <ol>
 *   <li><b>网络同步丢数据（主因，玩家看到的那种）</b>：{@code FriendlyByteBuf#writeItemStack}
 *       只有在物品 {@code isDamageable()} 或 {@code shouldOverrideMultiplayerNbt()} 为真时才走
 *       {@code getShareTag}，否则<b>整个 tag 都不传</b>。魂骨不可损坏、也没重写这两个方法，
 *       所以客户端拿到的永远是「干净的空骨」→ tooltip 读到 {@code nianxian == 0} → 显示「无年限」。
 *       服务端其实有年限、属性也照常生效 —— 这就是「装身上有年限、看物品说无年限」的来源。</li>
 *   <li><b>老存档里只有 tag 副本</b>：早期代码把序列化结果写在 {@code tag.shanhaiitematuble}
 *       （没有任何地方读它）。这类骨的能力是空的 → 真的 0 年限。</li>
 *   <li><b>掉落时年限就是 0</b>：怪物能力表只在 {@code FinalizeSpawn} 初始化，
 *       别的 mod 直接刷出来的怪年限为 0 → 掉 0 年骨（已在 {@code KLivingDeathEvent} 兜底重算）。</li>
 * </ol>
 *
 * <p>本类同时修 ①（重写 share tag，让能力数据跟着物品走）和 ②（从 legacy tag 自愈）。</p>
 */
public class BoneItem extends Item {

    /** 网络同步用的能力数据键（客户端专用，读出后立刻从 tag 里剔除，不会写进存档）。 */
    private static final String SHARE_DATA_KEY = "KLBoneData";

    /** 老版本写在 tag 里的那份序列化副本（只读，用于自愈）。 */
    private static final String LEGACY_TAG_KEY = "shanhaiitematuble";

    public BoneItem(Properties props) {
        super(props.stacksTo(1).fireResistant());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ItemAttribute.appendItemAttribute(stack, tooltip);
    }

    @Override
    public net.minecraftforge.common.capabilities.ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        ItemAttributeCapabilityProvider provider = new ItemAttributeCapabilityProvider();
        // 自愈①：能力表是空的（ForgeCaps 没有 / 老存档），但 tag 里还留着当年那份序列化副本
        if (stack != null && nbt == null) {
            CompoundTag legacy = stack.getTagElement(LEGACY_TAG_KEY);
            if (legacy != null) {
                provider.deserializeNBT(legacy);
            }
        }
        return provider;
    }

    /**
     * 非可损坏物品默认<b>不参与</b>自定义 share tag（原版只传 {@code getTag()}，甚至整个不传），
     * 不返回 true 的话 {@link #getShareTag} 根本不会被调用。
     */
    @Override
    public boolean shouldOverrideMultiplayerNbt() {
        return true;
    }

    /**
     * 把能力数据塞进同步用的 tag。
     *
     * <p>返回的是<b>副本</b>：不能直接改栈上那份 tag，否则服务端存档里会多出一个客户端专用的键。</p>
     */
    @Override
    public @Nullable CompoundTag getShareTag(ItemStack stack) {
        // 与 IForgeItem 的默认实现一致：默认就是 stack.getTag()
        CompoundTag base = stack.getTag();
        CompoundTag out = base == null ? new CompoundTag() : base.copy();
        // 旧键不用发给客户端（能力数据已由 KLBoneData 带过去），省点包体
        out.remove(LEGACY_TAG_KEY);
        stack.getCapability(ItemAttributeCapabilityProvider.CAPABILITY)
                .ifPresent(attr -> out.put(SHARE_DATA_KEY, attr.serializeNBT()));
        return out;
    }

    /** 客户端收到包：先把能力数据写回物品能力，再按普通 tag 处理（键已剔除）。 */
    @Override
    public void readShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
        if (nbt == null) {
            stack.setTag(null);
            return;
        }
        CompoundTag copy = nbt.copy();
        CompoundTag data = copy.contains(SHARE_DATA_KEY) ? copy.getCompound(SHARE_DATA_KEY) : null;
        copy.remove(SHARE_DATA_KEY);

        stack.setTag(copy.isEmpty() ? null : copy);

        if (data != null) {
            stack.getCapability(ItemAttributeCapabilityProvider.CAPABILITY)
                    .ifPresent(attr -> attr.deserializeNBT(data));
        }
    }
}

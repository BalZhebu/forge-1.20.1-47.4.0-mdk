package com.TovidY.kunluncontinent.recipe.hunling;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * 仪式的<b>维度限制</b>：必须在指定维度里举行，否则启动就被拒绝。
 *
 * <p>三个字段是一组的，写就三个都写：</p>
 * <ul>
 *   <li>{@link #id()} —— 真正参与判断的维度 key（如 {@code kunluncontinent:polar_ice_realm}）；</li>
 *   <li>{@link #icon()} —— JEI 右下角方框里显示的那个物品；</li>
 *   <li>{@link #displayName()} —— 该物品在 JEI 里<b>显示的名字</b>（也就是维度名，如「极寒冰域」）。</li>
 * </ul>
 *
 * <h3>为什么要单独给个名字</h3>
 * <p>JEI 槽里的物品默认显示它自己的名字（比如「极寒碎片」），玩家会以为那是材料。
 * 所以显示时给 ItemStack 设一个 {@code customName}，悬停看到的就是维度名 ——
 * 这样「方框里的东西」语义就变成了「必须在极寒冰域」，而不是「还缺一个极寒碎片」。</p>
 */
public record RitualDimension(ResourceLocation id, ItemStack icon, String displayName) {

    /** datagen 用：从字符串 id + 物品 + 显示名建一个。id 写错会立刻抛，不拖到运行时。 */
    public static RitualDimension of(String dimensionId, ItemLike icon, String displayName) {
        ResourceLocation id = ResourceLocation.tryParse(dimensionId);
        if (id == null) {
            throw new IllegalArgumentException("无效的维度 ID: " + dimensionId);
        }
        return new RitualDimension(id, new ItemStack(icon), displayName);
    }
}

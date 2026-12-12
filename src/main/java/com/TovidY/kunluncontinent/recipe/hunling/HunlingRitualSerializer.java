package com.TovidY.kunluncontinent.recipe.hunling;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 汇灵台仪式配方的序列化。
 *
 * <p>JSON 长相：</p>
 * <pre>
 * {
 *   "type": "kunlun:hunling_ritual",
 *   "catalyst":  { "item": "minecraft:diamond" },
 *   "ingredients": [
 *     { "item": "minecraft:diamond", "count": 8 },
 *     { "item": "minecraft:water_bucket", "count": 2, "remainder": "minecraft:bucket" }
 *   ],
 *   "spirit_cost": 10000,
 *   "duration": 1200,
 *   "result": { "item": "minecraft:diamond_block" },
 *   "strict_nbt": false
 * }
 * </pre>
 *
 * <p>{@code catalyst} / {@code ingredients[].item} / {@code result} 都支持可选的 {@code "nbt"}
 * 字段（SNBT 字符串）；{@code remainder} 也可以带 {@code "remainder_nbt"}。
 * {@code strict_nbt} 不写默认 false = 只比物品 id。</p>
 */
public class HunlingRitualSerializer implements RecipeSerializer<HunlingRitualRecipe> {

    @Override
    public HunlingRitualRecipe fromJson(ResourceLocation id, JsonObject json) {
        JsonObject catalystObj = GsonHelper.getAsJsonObject(json, "catalyst");
        ItemStack catalyst = RitualIngredient.parseStack(catalystObj, "item", "nbt", 1);

        List<RitualIngredient> ingredients = new ArrayList<>();
        if (json.has("ingredients")) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "ingredients")) {
                ingredients.add(RitualIngredient.fromJson(element.getAsJsonObject()));
            }
        }

        int spiritCost = GsonHelper.getAsInt(json, "spirit_cost", 0);
        int duration = GsonHelper.getAsInt(json, "duration", 200);
        boolean strictNbt = GsonHelper.getAsBoolean(json, "strict_nbt", false);

        JsonObject resultObj = GsonHelper.getAsJsonObject(json, "result");
        int resultCount = Math.max(1, GsonHelper.getAsInt(resultObj, "count", 1));
        ItemStack result = RitualIngredient.parseStack(resultObj, "item", "nbt", resultCount);

        String godDestiny = json.has("god_destiny")
                ? GsonHelper.getAsString(json, "god_destiny")
                : null;

        RitualDimension dimension = parseDimension(json);
        return new HunlingRitualRecipe(id, catalyst, ingredients, spiritCost, duration, result, strictNbt,
                dimension, godDestiny);
    }

    @Nullable
    @Override
    public HunlingRitualRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        ItemStack catalyst = buffer.readItem();

        int size = buffer.readVarInt();
        List<RitualIngredient> ingredients = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ItemStack stack = buffer.readItem();
            int count = buffer.readVarInt();
            ItemStack remainder = buffer.readItem();
            ingredients.add(new RitualIngredient(stack, count, remainder));
        }

        int spiritCost = buffer.readVarInt();
        int duration = buffer.readVarInt();
        ItemStack result = buffer.readItem();
        boolean strictNbt = buffer.readBoolean();

        String godDestiny = buffer.readBoolean() ? buffer.readUtf() : null;

        RitualDimension dimension = readDimension(buffer);
        return new HunlingRitualRecipe(id, catalyst, ingredients, spiritCost, duration, result, strictNbt,
                dimension, godDestiny);
    }

    // ==================== 维度限制（两个序列化器共用） ====================

    /**
     * 解析可选的 {@code dimension} 对象。
     *
     * <pre>
     * "dimension": {
     *   "id":   "kunluncontinent:polar_ice_realm",
     *   "icon": { "item": "kunluncontinent:extreme_cold_snowflake" },
     *   "name": "极寒冰域"
     * }
     * </pre>
     *
     * <p>三个键是<b>一组</b>：只要写了 {@code dimension}，缺一个就直接报错 ——
     * 少 icon 就没东西可显示，少 name 就显示成物品原名（玩家会当它是材料）。</p>
     */
    public static RitualDimension parseDimension(JsonObject json) {
        if (!json.has("dimension")) {
            return null;
        }
        JsonObject obj = GsonHelper.getAsJsonObject(json, "dimension");
        for (String key : new String[]{"id", "icon", "name"}) {
            if (!obj.has(key)) {
                throw new IllegalArgumentException("dimension 必须同时写 id / icon / name，缺少 " + key);
            }
        }
        String rawId = GsonHelper.getAsString(obj, "id");
        ResourceLocation id = ResourceLocation.tryParse(rawId);
        if (id == null) {
            throw new IllegalArgumentException("无效的维度 ID: " + rawId);
        }
        ItemStack icon = RitualIngredient.parseStack(
                GsonHelper.getAsJsonObject(obj, "icon"), "item", "nbt", 1);
        return new RitualDimension(id, icon, GsonHelper.getAsString(obj, "name"));
    }

    public static void writeDimension(FriendlyByteBuf buffer, RitualDimension dimension) {
        buffer.writeBoolean(dimension != null);
        if (dimension != null) {
            buffer.writeResourceLocation(dimension.id());
            buffer.writeItem(dimension.icon());
            buffer.writeUtf(dimension.displayName());
        }
    }

    @Nullable
    public static RitualDimension readDimension(FriendlyByteBuf buffer) {
        if (!buffer.readBoolean()) {
            return null;
        }
        ResourceLocation id = buffer.readResourceLocation();
        ItemStack icon = buffer.readItem();
        return new RitualDimension(id, icon, buffer.readUtf());
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, HunlingRitualRecipe recipe) {
        buffer.writeItem(recipe.getCatalyst());

        List<RitualIngredient> ingredients = recipe.getRitualIngredients();
        buffer.writeVarInt(ingredients.size());
        for (RitualIngredient ing : ingredients) {
            buffer.writeItem(ing.stack());
            buffer.writeVarInt(ing.count());
            buffer.writeItem(ing.remainder());
        }

        buffer.writeVarInt(recipe.getSpiritCost());
        buffer.writeVarInt(recipe.getDurationTicks());
        buffer.writeItem(recipe.getResult());
        buffer.writeBoolean(recipe.isStrictNbt());
        String godDestiny = recipe.getGodDestiny();
        buffer.writeBoolean(godDestiny != null);
        if (godDestiny != null) {
            buffer.writeUtf(godDestiny);
        }
        writeDimension(buffer, recipe.getDimensionRequirement());
    }
}

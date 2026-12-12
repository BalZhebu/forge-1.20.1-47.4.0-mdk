package com.TovidY.kunluncontinent.capability.faction;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 一条「同盟」记录。
 *
 * <h3>为什么只存 UUID</h3>
 * <p>实体 id 每次进世界都会变，只有 UUID 能跨退出 / 重启 / 换维度稳定指认目标，
 * 这就是「常驻」的落点。生物死亡后 UUID 作废 → 面板显示「已消失」，仍可手动移除。</p>
 *
 * <p>{@code type} / {@code name} 是<b>缓存</b>：面板要显示「僵尸 · 阿呆」，
 * 但目标实体不在线时拿不到名字和类型，所以加入的那一刻记一份。缓存只是展示用，
 * 识别目标永远只认 {@link #uuid()}。</p>
 *
 * <p>⚠️ {@code online} 只用于面板同步，<b>不写进 NBT</b>。</p>
 */
public final class FactionEntry {

    /** 名字缓存上限，防止异常长名字把 NBT 撑大。 */
    public static final int MAX_NAME_LENGTH = 64;

    private final UUID uuid;
    private final boolean player;
    private final String type;
    private final String name;

    /** 面板展示用：目标当前是否存在于该玩家所在维度（不持久化）。 */
    private boolean online;

    public FactionEntry(UUID uuid, boolean player, String type, String name) {
        this.uuid = uuid;
        this.player = player;
        this.type = type == null ? "" : type;
        this.name = trim(name);
    }

    /** 从实体快照（加入时调用一次）。 */
    public static FactionEntry of(Entity entity) {
        boolean isPlayer = entity instanceof Player;
        String type = isPlayer
                ? "minecraft:player"
                : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
        return new FactionEntry(entity.getUUID(), isPlayer, type, entity.getName().getString());
    }

    private static String trim(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.length() > MAX_NAME_LENGTH ? raw.substring(0, MAX_NAME_LENGTH) : raw;
    }

    public UUID uuid() {
        return uuid;
    }

    public boolean player() {
        return player;
    }

    public String type() {
        return type;
    }

    public String name() {
        return name;
    }

    public boolean online() {
        return online;
    }

    public FactionEntry withOnline(boolean value) {
        this.online = value;
        return this;
    }

    /** 面板副标题：玩家 / 生物 + 类型后缀（去掉命名空间，太长）。 */
    public String subtitle() {
        if (player) {
            return "玩家";
        }
        String path = type;
        int colon = path.indexOf(':');
        if (colon >= 0 && colon + 1 < path.length()) {
            path = path.substring(colon + 1);
        }
        return path;
    }

    /** 存档用：不写 {@code Online}（那是临时状态，由 capability 重新判定）。 */
    public CompoundTag save() {
        return saveInternal(false);
    }

    /**
     * 同步用：<b>必须</b>带上 {@code Online}。
     *
     * <p>⚠️ 曾经的 bug：面板「生物全都显示已消失」—— 因为 {@link #save()} 不带这个字段，
     * 客户端 {@link #load} 读回来就是默认 false。展示状态只能靠包里带过去。</p>
     */
    public CompoundTag saveForSync() {
        return saveInternal(true);
    }

    private CompoundTag saveInternal(boolean withOnline) {
        CompoundTag tag = new CompoundTag();
        tag.put("Uuid", NbtUtils.createUUID(uuid));
        tag.putBoolean("Player", player);
        tag.putString("Type", type);
        tag.putString("Name", name);
        if (withOnline) {
            tag.putBoolean("Online", online);
        }
        return tag;
    }

    /** 解析失败返回 null（老档 / 被手改的 NBT 直接跳过，不让整张表崩）。 */
    public static FactionEntry load(CompoundTag tag) {
        try {
            Tag uuidTag = tag.get("Uuid");
            if (uuidTag == null) {
                return null;
            }
            FactionEntry entry = new FactionEntry(NbtUtils.loadUUID(uuidTag), tag.getBoolean("Player"),
                    tag.getString("Type"), tag.getString("Name"));
            entry.online = tag.getBoolean("Online");
            return entry;
        } catch (Exception e) {
            return null;
        }
    }

    /** 实体是不是这条记录指向的目标。 */
    public boolean matches(LivingEntity entity) {
        return entity != null && entity.getUUID().equals(uuid);
    }

    /** 类型 id 的 ResourceLocation（仅展示用，解析失败返回 null）。 */
    public ResourceLocation typeId() {
        try {
            return new ResourceLocation(type);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================================================================================
    //  整表的 NBT 打包（网络包和 capability 共用同一套形状）
    // ==================================================================================

    /** 把一批记录打成 {@code { Entries: [...] }}（<b>带 Online</b>，用于网络同步）。 */
    public static CompoundTag saveRoot(List<FactionEntry> entries) {
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        if (entries != null) {
            for (FactionEntry entry : entries) {
                list.add(entry.saveForSync());
            }
        }
        root.put("Entries", list);
        return root;
    }

    /** 从 {@code { Entries: [...] }} 解回来；坏条目直接跳过。 */
    public static List<FactionEntry> loadRoot(CompoundTag root) {
        List<FactionEntry> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        ListTag list = root.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            FactionEntry entry = load(list.getCompound(i));
            if (entry != null) {
                result.add(entry);
            }
        }
        return result;
    }
}

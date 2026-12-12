package com.TovidY.kunluncontinent.capability.faction;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 玩家的「阵营」数据：一份同盟白名单（生物 + 玩家各一路，互不挤占名额）。
 *
 * <h3>存什么、怎么常驻</h3>
 * <p>整张表落玩家 capability 的 NBT（{@code Allies} 列表），退出、重启、死亡、
 * 换维度、转生<sup>†</sup> 都跟着走 —— 这就是用户要的「常驻」。
 * 每一条只认 {@link FactionEntry#uuid()}，所以对任何 mod 的实体都通用。</p>
 * <p>† 转生走的是 {@code PlayerHunhuanAPI} 里新建 capability 覆盖的路径，
 * 那里会把这张表一起带过去。</p>
 *
 * <h3>为什么分两路上限</h3>
 * <p>生物 30 / 玩家 30：玩家那一路上限要小一点，因为双向同盟会在<b>双方</b>各写一条，
 * 一边爆表另一边就加不进去了，分开计数最省事。</p>
 */
public class FactionCapability {

    /** 同盟生物上限。 */
    public static final int MAX_MOBS = 30;
    /** 同盟玩家上限。 */
    public static final int MAX_PLAYERS = 30;

    private final List<FactionEntry> allies = new ArrayList<>();

    public List<FactionEntry> getAllies() {
        return Collections.unmodifiableList(allies);
    }

    public boolean contains(UUID uuid) {
        for (FactionEntry entry : allies) {
            if (entry.uuid().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public FactionEntry find(UUID uuid) {
        for (FactionEntry entry : allies) {
            if (entry.uuid().equals(uuid)) {
                return entry;
            }
        }
        return null;
    }

    public int countMobs() {
        int count = 0;
        for (FactionEntry entry : allies) {
            if (!entry.player()) {
                count++;
            }
        }
        return count;
    }

    public int countPlayers() {
        return allies.size() - countMobs();
    }

    /**
     * 加入一条。
     *
     * @return {@code false} = 已存在 / 该类名额已满
     */
    public boolean add(FactionEntry entry) {
        if (entry == null || contains(entry.uuid())) {
            return false;
        }
        if (entry.player()) {
            if (countPlayers() >= MAX_PLAYERS) {
                return false;
            }
        } else if (countMobs() >= MAX_MOBS) {
            return false;
        }
        return allies.add(entry);
    }

    public boolean remove(UUID uuid) {
        return allies.removeIf(entry -> entry.uuid().equals(uuid));
    }

    public void clear() {
        allies.clear();
    }

    public boolean isEmpty() {
        return allies.isEmpty();
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (FactionEntry entry : allies) {
            list.add(entry.save());
        }
        tag.put("Allies", list);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        allies.clear();
        if (tag == null) {
            return;
        }
        ListTag list = tag.getList("Allies", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            FactionEntry entry = FactionEntry.load(list.getCompound(i));
            if (entry != null && !contains(entry.uuid())) {
                allies.add(entry);
            }
        }
    }
}

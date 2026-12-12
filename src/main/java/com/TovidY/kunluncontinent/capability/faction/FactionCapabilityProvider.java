package com.TovidY.kunluncontinent.capability.faction;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * 阵营能力的提供者（挂在玩家身上）。
 *
 * <p>写法和 {@code PlayerAttributeCapabilityProvider} 完全一致 ——
 * NBT 先缓存到 {@code nbtData}，等到第一次取 capability 时才真正构造对象，
 * 保证「读档前就拿到 capability」也不会丢数据。</p>
 */
public class FactionCapabilityProvider implements ICapabilityProvider, ICapabilitySerializable<CompoundTag> {

    public static Capability<FactionCapability> CAPABILITY =
            CapabilityManager.get(new CapabilityToken<FactionCapability>() {});

    private FactionCapability capability;
    private CompoundTag nbtData;

    private final LazyOptional<FactionCapability> lazyOptional;

    public FactionCapabilityProvider() {
        this.lazyOptional = LazyOptional.of(this::create);
    }

    private FactionCapability create() {
        if (this.capability == null) {
            this.capability = new FactionCapability();
            if (this.nbtData != null) {
                this.capability.deserializeNBT(this.nbtData);
                this.nbtData = null;
            }
        }
        return this.capability;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == CAPABILITY) {
            return lazyOptional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return create().serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.nbtData = nbt.copy();
        if (this.capability != null) {
            this.capability.deserializeNBT(nbt);
        }
    }
}

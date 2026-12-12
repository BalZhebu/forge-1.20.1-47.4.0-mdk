package com.TovidY.kunluncontinent.screen.attribute.faction;

import com.TovidY.kunluncontinent.capability.faction.FactionAPI;
import com.TovidY.kunluncontinent.screen.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * <b>属性面板里的「阵营」页签</b>用的容器（330×190，无槽位）。
 *
 * <p>阵营是纯数据面板：加人 / 删人 / 领木棍全部走 {@code C2SFactionActionPacket}，
 * 这个容器只负责「能被 {@code openMenu} 打开」和「开的时候把数据推给客户端」。
 * 没有槽位，也就没有距离校验 —— 页签随时能开，{@link #stillValid} 直接 true。</p>
 *
 * <p>⚠️ {@link #getType()} 必须 override：{@code AbstractContainerMenu} 打开时用的是
 * <b>实例的</b> {@code getType()}，客户端据此路由到 {@link FactionScreen}。</p>
 */
public class FactionMenu extends AbstractContainerMenu {

    public FactionMenu(int id, Inventory inv) {
        super(ModMenuTypes.FACTION_MENU.get(), id);
    }

    @Override
    public MenuType<?> getType() {
        return ModMenuTypes.FACTION_MENU.get();
    }

    /** 页签菜单工厂：没有额外数据要读。 */
    public static FactionMenu create(int id, Inventory inv, @Nullable FriendlyByteBuf buf) {
        return new FactionMenu(id, inv);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /** 页签入口：先把名单 + 附近实体推给客户端，面板一打开就是当前状态。 */
    public static class Provider implements MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.literal("阵营面板");
        }

        @Override
        public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
            if (player instanceof ServerPlayer sp) {
                // 先给名单里的生物补「命名牌」效果，再推数据 —— 面板一打开状态就是最新的
                FactionAPI.applyPersistence(sp);
                FactionAPI.sync(sp);
                FactionAPI.syncNearby(sp);
            }
            return new FactionMenu(id, inv);
        }
    }
}

package com.TovidY.kunluncontinent.network.client;

import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.item.baseskillist.SkillRanges;
import com.TovidY.kunluncontinent.item.baseskillist.SkillTuning;
import com.TovidY.kunluncontinent.network.SynsAPI;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/**
 * 「技能编辑」面板改数值（客户端 → 服务端）。
 *
 * <h3>服务端必须自己夹一遍</h3>
 * <p>客户端滑条本来就只能在 [1/3, 3] 里拖，但那只是 UI。真值一律在这里
 * {@link SkillTuning#clamp(float)} 之后才写进玩家数据 —— 改包也突破不了上限。</p>
 *
 * <p>写完后用 {@link SynsAPI#synsPlayerAttribute} 回同步（调参数据在玩家属性 NBT 里），
 * 面板和 tooltip 的消耗显示随之刷新。</p>
 */
public class C2SSkillTuningPacket {

    private final String skillId;
    private final float damageScale;
    private final float rangeScale;

    public C2SSkillTuningPacket(String skillId, float damageScale, float rangeScale) {
        this.skillId = skillId == null ? "" : skillId;
        this.damageScale = damageScale;
        this.rangeScale = rangeScale;
    }

    public C2SSkillTuningPacket(FriendlyByteBuf buf) {
        this.skillId = buf.readUtf(64);
        this.damageScale = buf.readFloat();
        this.rangeScale = buf.readFloat();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(this.skillId, 64);
        buf.writeFloat(this.damageScale);
        buf.writeFloat(this.rangeScale);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || this.skillId.isEmpty()) {
                return;
            }
            // 只接受「真实存在的魂技」：防改包往存档里塞垃圾键
            var key = net.minecraft.resources.ResourceLocation.tryParse(
                    com.TovidY.kunluncontinent.KlMain.MOD_ID + ":" + this.skillId);
            if (key == null || !(ForgeRegistries.ITEMS.getValue(key)
                    instanceof com.TovidY.kunluncontinent.item.baseskillist.BaseSkillItem)) {
                return;
            }

            float dmg = SkillTuning.clamp(this.damageScale);
            float range = SkillRanges.hasRange(this.skillId)
                    ? SkillTuning.clamp(this.rangeScale)
                    : 1.0f;   // 没有可调范围的技能，范围倍率强制回默认

            player.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY).ifPresent(cap -> {
                cap.setSkillTuning(this.skillId, dmg, range);
                SynsAPI.synsPlayerAttribute(player);
            });
        });
        context.setPacketHandled(true);
    }
}

package com.TovidY.kunluncontinent.network;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.network.client.*;
import com.TovidY.kunluncontinent.network.server.*;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketChangeFlySpeed;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketCycleSkill;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketFlyCrash;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseBatch;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseDirectSkill;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketReleaseSkill;
import com.TovidY.kunluncontinent.screen.attribute.skill.CPacketSelectSkill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

//网络包注册器

public class NetworkHandler {

    private static final String PTC_VERSION = "1";

    public static SimpleChannel INSTANCE;

    private static int id = 0;

    public static void register() {
        INSTANCE = NetworkRegistry.ChannelBuilder.named(new ResourceLocation(
                KlMain.MOD_ID, "main"))
                .networkProtocolVersion(() -> PTC_VERSION).clientAcceptedVersions(PTC_VERSION::equals)
                .serverAcceptedVersions(PTC_VERSION::equals).simpleChannel();
        //用于注册数据包

        //客户端
        register(CPacketOpenAttrubuteGUI.class, CPacketOpenAttrubuteGUI::encode, CPacketOpenAttrubuteGUI::decode, CPacketOpenAttrubuteGUI::handle);
        register(CPacketQiehuanWuhun.class, CPacketQiehuanWuhun::encode, CPacketQiehuanWuhun::decode, CPacketQiehuanWuhun::handle);
        register(SyncWuhunDataPacket.class, SyncWuhunDataPacket::encode, SyncWuhunDataPacket::decode, SyncWuhunDataPacket::handle);
        register(SyncShenciAttributesPacket.class, SyncShenciAttributesPacket::encode, SyncShenciAttributesPacket::decode, SyncShenciAttributesPacket::handle);
        register(CPacketSelectSkill.class, CPacketSelectSkill::encode, CPacketSelectSkill::decode, CPacketSelectSkill::handle);
        register(CPacketReleaseSkill.class, CPacketReleaseSkill::encode, CPacketReleaseSkill::decode, CPacketReleaseSkill::handle);
        register(CPacketCycleSkill.class, CPacketCycleSkill::encode, CPacketCycleSkill::decode, CPacketCycleSkill::handle);
        register(CPacketChangeFlySpeed.class, CPacketChangeFlySpeed::encode, CPacketChangeFlySpeed::decode, CPacketChangeFlySpeed::handle);
        register(CPacketFlyCrash.class, CPacketFlyCrash::encode, CPacketFlyCrash::decode, CPacketFlyCrash::handle);
        register(CPacketAllocatePoint.class, CPacketAllocatePoint::encode, CPacketAllocatePoint::decode, CPacketAllocatePoint::handle);
        register(CPacketResetPoints.class, CPacketResetPoints::encode, CPacketResetPoints::decode, CPacketResetPoints::handle);
        register(S2CCastingSyncPacket.class, S2CCastingSyncPacket::encode, S2CCastingSyncPacket::decode, S2CCastingSyncPacket::handle);
        register(S2CSelectedSlotPacket.class, S2CSelectedSlotPacket::encode, S2CSelectedSlotPacket::decode, S2CSelectedSlotPacket::handle);
        register(S2CPoleVaultPacket.class, S2CPoleVaultPacket::encode, S2CPoleVaultPacket::decode, S2CPoleVaultPacket::handle);
        register(S2CSkillFieldPacket.class, S2CSkillFieldPacket::encode, S2CSkillFieldPacket::decode, S2CSkillFieldPacket::handle);
        // 绑定类特效的目标快照（原版不同步生物身上的 MobEffect，只能自己推）
        register(S2CBindTargetsPacket.class, S2CBindTargetsPacket::encode, S2CBindTargetsPacket::decode, S2CBindTargetsPacket::handle);

        // 阵营面板：名单 / 附近实体（S2C）+ 面板与木棍操作（C2S）
        register(S2CFactionListPacket.class, S2CFactionListPacket::encode, S2CFactionListPacket::decode, S2CFactionListPacket::handle);
        register(S2CFactionNearbyPacket.class, S2CFactionNearbyPacket::encode, S2CFactionNearbyPacket::decode, S2CFactionNearbyPacket::handle);
        register(C2SFactionActionPacket.class, C2SFactionActionPacket::encode, C2SFactionActionPacket::new, C2SFactionActionPacket::handle);

        // 功法系统：面板操作（C2S）与结果提示（S2C）
        register(C2SGongfaActionPacket.class, C2SGongfaActionPacket::encode, C2SGongfaActionPacket::new, C2SGongfaActionPacket::handle);
        register(S2CGongfaFeedbackPacket.class, S2CGongfaFeedbackPacket::encode, S2CGongfaFeedbackPacket::decode, S2CGongfaFeedbackPacket::handle);

        // 技能编辑面板：改某个技能的伤害/范围倍率
        register(C2SSkillTuningPacket.class, C2SSkillTuningPacket::encode, C2SSkillTuningPacket::new, C2SSkillTuningPacket::handle);

        INSTANCE.registerMessage(99, PacketChangeCamera.class, PacketChangeCamera::toBytes, PacketChangeCamera::new, PacketChangeCamera::handle);


        register(C2SNpcDialogActionPacket.class,C2SNpcDialogActionPacket::encode,C2SNpcDialogActionPacket::new , C2SNpcDialogActionPacket::handle);
        register(SyncNpcWuhunPacket.class,SyncNpcWuhunPacket::encode,SyncNpcWuhunPacket::decode, SyncNpcWuhunPacket::handle);
        register(S2COpenNpcDialogPacket.class,S2COpenNpcDialogPacket::encode,S2COpenNpcDialogPacket::new , S2COpenNpcDialogPacket::handle);
        // 彩蛋神位：开界面（服务端→客户端）与操作（客户端→服务端）
        register(S2COpenEggGodScreen.class, S2COpenEggGodScreen::encode, S2COpenEggGodScreen::new, S2COpenEggGodScreen::handle);
        register(C2SEggGodAction.class, C2SEggGodAction::encode, C2SEggGodAction::new, C2SEggGodAction::handle);
        // 售卖按钮交互包（客户端→服务端）
        register(C2SNpcSellPacket.class, C2SNpcSellPacket::encode, C2SNpcSellPacket::new, C2SNpcSellPacket::handle);

        register(CPacketReleaseDirectSkill.class, CPacketReleaseDirectSkill::encode, CPacketReleaseDirectSkill::decode, CPacketReleaseDirectSkill::handle);
        register(CPacketReleaseBatch.class, CPacketReleaseBatch::encode, CPacketReleaseBatch::decode, CPacketReleaseBatch::handle);

        register(PacketXiulianChoice.class,PacketXiulianChoice::encode,PacketXiulianChoice::decode,PacketXiulianChoice::handle);
        register(PacketOpenXiulianScreen.class,PacketOpenXiulianScreen::encode,PacketOpenXiulianScreen::new,PacketOpenXiulianScreen::handle);
                //服务端
        register(PacketSyncPage.class, PacketSyncPage::encode, PacketSyncPage::decode, PacketSyncPage::handle);
        register(SPacketEntityAttribute.class, SPacketEntityAttribute::encode, SPacketEntityAttribute::decode, SPacketEntityAttribute::handle);
        register(SPacketPlayerAttribute.class, SPacketPlayerAttribute::encode, SPacketPlayerAttribute::decode, SPacketPlayerAttribute::handle);
        register(PacketChangeDisplayMode.class,PacketChangeDisplayMode::encode,PacketChangeDisplayMode::decode,PacketChangeDisplayMode::handle);
        register(PacketChangeHunhuanAnim.class,PacketChangeHunhuanAnim::encode,PacketChangeHunhuanAnim::decode,PacketChangeHunhuanAnim::handle);
        register(PacketToggleConfig.class, PacketToggleConfig::encode,PacketToggleConfig::decode,PacketToggleConfig::handle);

        register(PacketPlayGodRitualEffect.class, PacketPlayGodRitualEffect::encode, PacketPlayGodRitualEffect::decode, PacketPlayGodRitualEffect::handle);

        register(PacketSyncTowerTimer.class, PacketSyncTowerTimer::encode, PacketSyncTowerTimer::decode, PacketSyncTowerTimer::handle);

        register(PacketUpdateUIOffset.class, PacketUpdateUIOffset::toBytes, PacketUpdateUIOffset::new, PacketUpdateUIOffset::handle);

        register(PacketSyncGodData.class, PacketSyncGodData::encode, PacketSyncGodData::decode, PacketSyncGodData::handle);

        // 孤竹神彩蛋：弹选择框（S2C） + 回传选择（C2S）
        register(S2COpenLoneBambooChoicePacket.class, S2COpenLoneBambooChoicePacket::encode,
                S2COpenLoneBambooChoicePacket::decode, S2COpenLoneBambooChoicePacket::handle);
        register(C2SLoneBambooChoicePacket.class, C2SLoneBambooChoicePacket::encode,
                C2SLoneBambooChoicePacket::decode, C2SLoneBambooChoicePacket::handle);

        register(C2SCheckTaskPacket.class, C2SCheckTaskPacket::encode, C2SCheckTaskPacket::decode, C2SCheckTaskPacket::handle);

        register(C2SEnterCelestial.class, C2SEnterCelestial::encode, C2SEnterCelestial::decode, C2SEnterCelestial::handle);

        register(C2SRequestGodSync.class, C2SRequestGodSync::encode, C2SRequestGodSync::decode, C2SRequestGodSync::handle);

        register(CPacketQibaoBuffTarget.class, CPacketQibaoBuffTarget::encode,
                CPacketQibaoBuffTarget::decode, CPacketQibaoBuffTarget::handle);
        register(CPacketQibaoPanel.class, CPacketQibaoPanel::encode,
                CPacketQibaoPanel::decode, CPacketQibaoPanel::handle);
        register(S2CQibaoAuraPacket.class, S2CQibaoAuraPacket::encode,
                S2CQibaoAuraPacket::decode, S2CQibaoAuraPacket::handle);

        INSTANCE.registerMessage(id, S2CSkillNotifyPacket.class, S2CSkillNotifyPacket::encode, S2CSkillNotifyPacket::decode, S2CSkillNotifyPacket::handle);

    }

    public static void sendToServer(Object packet) {
        INSTANCE.send(PacketDistributor.SERVER.noArg(), packet);
    }

    private static <M> void register(Class<M> messageType, BiConsumer<M, FriendlyByteBuf> encoder,
                                     Function<FriendlyByteBuf, M> decoder,
                                     BiConsumer<M, Supplier<NetworkEvent.Context>> messageConsumer) {
        INSTANCE.registerMessage(id++, messageType, encoder, decoder, messageConsumer);
    }

    public static void sendToClient(Object packet, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

}

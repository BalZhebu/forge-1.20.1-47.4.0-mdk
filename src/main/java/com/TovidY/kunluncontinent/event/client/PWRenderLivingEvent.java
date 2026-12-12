package com.TovidY.kunluncontinent.event.client;

import com.TovidY.kunluncontinent.KlMain;
import com.TovidY.kunluncontinent.capability.mobattributes.MobAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.capability.playerattributes.PlayerAttributeCapabilityProvider;
import com.TovidY.kunluncontinent.entity.playernpc.PlayerNpcEntity;
import com.TovidY.kunluncontinent.render.KLRenderApi;
import com.TovidY.kunluncontinent.screen.playernpc.shoumai.SellPriceRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import static com.TovidY.kunluncontinent.entity.hunhuan.HunhuanEntity.HUNHUAN;

//怪物身上的魂环渲染

@Mod.EventBusSubscriber(modid = KlMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class PWRenderLivingEvent {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        SellPriceRegistry.PriceEntry entry = SellPriceRegistry.getPrice(stack);
        if (entry == null) return;
        int count = stack.getCount();
        event.getToolTip().add(
                Component.literal("单价: ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(SellPriceRegistry.formatPrice(entry)).withStyle(ChatFormatting.GOLD))
        );
        if (count > 1) {
            SellPriceRegistry.PriceEntry totalPrice = new SellPriceRegistry.PriceEntry(
                    entry.copper * count,
                    entry.silver * count,
                    entry.gold * count
            );
            event.getToolTip().add(
                    Component.literal("总计: ").withStyle(ChatFormatting.GRAY)
                            .append(Component.literal(SellPriceRegistry.formatPrice(totalPrice)).withStyle(ChatFormatting.YELLOW))
            );
        }
    }

    @SubscribeEvent
    public static void renderLivingEventPost(RenderLivingEvent.Post event){
        Player localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) return;
        boolean isOpen = localPlayer.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.isConfigOpen(1)).orElse(true);
        if (!isOpen) return;

        LivingEntity entity = event.getEntity();
        if (entity == null) return;
        if (entity.tickCount < 1 || !entity.isAlive()) return;

        if (entity instanceof PlayerNpcEntity) {
            return;
        }

        entity.getCapability(MobAttributeCapabilityProvider.CAPABILITY).ifPresent(capability -> {
            if (capability.getNianxian() > 0) {
                renderHunhuan(entity, event.getPartialTick(), event.getPoseStack(), (int) capability.getNianxian(), 0);
            }
        });
    }

    /**
     * GeoEntity（GeckoLib 渲染器）专用的魂环入口。
     *
     * <h3>为什么单独开一个口子</h3>
     * <p>{@link RenderLivingEvent.Post} 只在 {@code LivingEntityRenderer#render} 里触发。
     * GeckoLib 的 {@code GeoEntityRenderer} 继承的是 {@code EntityRenderer}，
     * <b>永远不会</b>发这个事件 —— 雪魔换成 GeckoLib 之后魂环就整块消失了。</p>
     *
     * <p>所以由 {@code SnowDemonRenderer#render} 在 {@code super.render(...)} 之后主动调这里。
     * 那个时点的 PoseStack 和 {@code RenderLivingEvent.Post} 是<b>同一个空间</b>
     * （实体脚底为原点、1 单位 = 1 格、未做模型翻转），所以直接复用 {@link #renderHunhuan} 即可，
     * 不需要另算坐标系。普通生物仍然走事件，两条路不会重复画。</p>
     */
    public static void renderHunhuanForGeoEntity(Entity entity, float partialTick, PoseStack poseStack) {
        Player localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) {
            return;
        }
        boolean isOpen = localPlayer.getCapability(PlayerAttributeCapabilityProvider.CAPABILITY)
                .map(cap -> cap.isConfigOpen(1)).orElse(true);
        if (!isOpen) {
            return;
        }
        if (!(entity instanceof LivingEntity living) || living.tickCount < 1 || !living.isAlive()) {
            return;
        }
        if (living instanceof PlayerNpcEntity) {
            return;
        }
        living.getCapability(MobAttributeCapabilityProvider.CAPABILITY).ifPresent(capability -> {
            if (capability.getNianxian() > 0) {
                renderHunhuan(living, partialTick, poseStack, (int) capability.getNianxian(), 0);
            }
        });
    }

    public static void renderHunhuan(Entity entity, float partialTick, PoseStack poseStack, int nianxian, int count){

        KLRenderApi.renderStart(HUNHUAN, poseStack);
        Matrix4f matrix4f = poseStack.last().pose();

        renderAnimation(matrix4f, nianxian, (entity.level().getGameTime() + partialTick), count);
        renderHunhuanAttribute(matrix4f, nianxian, (entity.level().getGameTime() + partialTick), count);
        float heightOffset = 0.22f;
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        bufferbuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferbuilder.vertex(matrix4f, -6f, heightOffset, -6f).uv(0, 0).endVertex();
        bufferbuilder.vertex(matrix4f, -6f, heightOffset, 6f).uv(0, 1).endVertex();
        bufferbuilder.vertex(matrix4f, 6f, heightOffset, 6f).uv(1, 1).endVertex();
        bufferbuilder.vertex(matrix4f, 6f, heightOffset, -6f).uv(1, 0).endVertex();
        bufferbuilder.vertex(matrix4f, 6f, heightOffset, -6f).uv(1, 0).endVertex();
        bufferbuilder.vertex(matrix4f, 6f, heightOffset, 6f).uv(1, 1).endVertex();
        bufferbuilder.vertex(matrix4f, -6f, heightOffset, 6f).uv(0, 1).endVertex();
        bufferbuilder.vertex(matrix4f, -6f, heightOffset, -6f).uv(0, 0).endVertex();

        BufferUploader.drawWithShader(bufferbuilder.end());

        KLRenderApi.renderEnd(poseStack);
    }

    public static void renderHunhuanAttribute(Matrix4f matrix4f, long nianxian, float partialTick, int count) {
        if (nianxian >= 100000000) {
            RenderSystem.setShaderColor(0.0f, 1.0f, 0.2f, 1.0f);
            float scaleBase = 2.0f + (float) Math.sin(partialTick * 0.05f) * 0.2f;
            matrix4f.scale(scaleBase, 1.0f, scaleBase);
        }
        else if (nianxian >= 10000000) {
            RenderSystem.setShaderColor(0.0f, 0.4f, 1.0f, 0.9f);
            float breathing = 1.6f + (float) Math.sin(partialTick * 0.02f) * 0.1f;
            matrix4f.scale(breathing, 1.0f, breathing);
        } else if (nianxian >= 1000000) {
            RenderSystem.setShaderColor(1.0f, 0.5f, 0.0f, 0.8f);
            float s = 1.4f + (float) Math.sin(partialTick * 0.02f) * 0.1f;
            matrix4f.scale(s, 1.0f, s);
        } else if (nianxian >= 100000) {
            RenderSystem.setShaderColor(1.0f, 0.0f, 0.0f, 0.7f);
            matrix4f.scale(1.2f, 1.0f, 1.2f);
        } else if (nianxian >= 10000) {
            RenderSystem.setShaderColor(0.00f, 0.00f, 0.00f, 1.0f);
            matrix4f.scale(1.0f, 1.0f, 1.0f);
        } else if (nianxian >= 1000) {
            RenderSystem.setShaderColor(0.8f, 0.0f, 0.8f, 0.5f);
            matrix4f.scale(0.8f, 1.0f, 0.8f);
        } else if (nianxian >= 100) {
            RenderSystem.setShaderColor(1.0f, 1.0f, 0.0f, 0.5f);
            matrix4f.scale(0.6f, 1.0f, 0.6f);
        } else if (nianxian >= 1) {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 0.8f);
            matrix4f.scale(0.4f, 1.0f, 0.4f);
        }
    }

    public static void renderAnimation(Matrix4f matrix4f, int nianxian, float partialTick, int count) {
        matrix4f.rotate((float) Math.PI * 0.005f * partialTick * (count % 2 == 0 ? -1 : 1), 0.0F, 1.0F, 0.0F);
        matrix4f.translate(0, 0.01f * count, 0);
    }
}

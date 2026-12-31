package br.com.mobileclient.game;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.render.model.json.ModelTransformationMode;

/**
 * Renders locally selected cosmetic props on the local player's model.
 * Other players are intentionally unchanged; shared cosmetics require server support.
 */
public final class CosmeticFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    public CosmeticFeatureRenderer(PlayerEntityRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!MobileClientMod.cosmeticsEnabled || client.player != player || player.isInvisible()) return;

        if (MobileClientMod.cosmeticHat > 0) {
            ItemStack hat = switch (MobileClientMod.cosmeticHat) {
                case 1 -> new ItemStack(Items.GOLDEN_HELMET);
                case 2 -> new ItemStack(Items.CARVED_PUMPKIN);
                case 3 -> new ItemStack(Items.DIAMOND_HELMET);
                case 4 -> new ItemStack(Items.GOLDEN_HELMET);
                default -> ItemStack.EMPTY;
            };
            if (!hat.isEmpty()) {
                matrices.push();
                getContextModel().head.rotate(matrices);
                matrices.translate(0.0, -0.62, 0.0);
                client.getItemRenderer().renderItem(hat, ModelTransformationMode.HEAD,
                        light, OverlayTexture.DEFAULT_UV, matrices, consumers, player.getWorld(), player.getId());
                matrices.pop();
            }
        }

        if (MobileClientMod.cosmeticBack > 0) {
            ItemStack back = switch (MobileClientMod.cosmeticBack) {
                case 1 -> new ItemStack(Items.ELYTRA);
                case 2 -> new ItemStack(Items.COPPER_INGOT);
                case 3 -> new ItemStack(Items.AMETHYST_SHARD);
                case 4 -> new ItemStack(Items.GOLD_INGOT);
                default -> ItemStack.EMPTY;
            };
            if (!back.isEmpty()) {
                matrices.push();
                getContextModel().body.rotate(matrices);
                matrices.translate(0.0, 0.05, 0.18);
                matrices.scale(0.75f, 0.75f, 0.75f);
                client.getItemRenderer().renderItem(back,
                        MobileClientMod.cosmeticBack == 1 ? ModelTransformationMode.FIXED : ModelTransformationMode.GROUND,
                        light, OverlayTexture.DEFAULT_UV, matrices, consumers, player.getWorld(), player.getId());
                matrices.pop();
            }
        }

        if (MobileClientMod.cosmeticAccessory > 0) {
            ItemStack accessory = switch (MobileClientMod.cosmeticAccessory) {
                case 1 -> new ItemStack(Items.AMETHYST_SHARD);
                case 2 -> new ItemStack(Items.NETHER_STAR);
                case 3 -> new ItemStack(Items.ENDER_PEARL);
                case 4 -> new ItemStack(Items.DIAMOND);
                default -> ItemStack.EMPTY;
            };
            if (!accessory.isEmpty()) {
                matrices.push();
                getContextModel().head.rotate(matrices);
                matrices.translate(0.38, -0.15, 0.0);
                matrices.scale(0.45f, 0.45f, 0.45f);
                client.getItemRenderer().renderItem(accessory, ModelTransformationMode.GROUND,
                        light, OverlayTexture.DEFAULT_UV, matrices, consumers, player.getWorld(), player.getId());
                matrices.pop();
            }
        }
    }
}

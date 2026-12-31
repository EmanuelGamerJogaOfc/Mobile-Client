package br.com.mobileclient.cape;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;

/** Draws a still cape on the local player only. */
public class CapeLayer implements LayerRenderer<AbstractClientPlayer> {
    private final RenderPlayer renderer;
    private final ResourceLocation texture;

    CapeLayer(RenderPlayer renderer, ResourceLocation texture) {
        this.renderer = renderer;
        this.texture = texture;
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                              float partialTicks, float age, float headYaw, float headPitch, float scale) {
        if (player != Minecraft.getMinecraft().thePlayer || player.isInvisible()
                || player.getLocationCape() != null) return;
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        renderer.bindTexture(texture);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, player.isSneaking() ? 0.2F : 0.0F, 0.125F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(player.isSneaking() ? -30.0F : -6.0F, 1.0F, 0.0F, 0.0F);
        renderer.getMainModel().renderCape(0.0625F);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

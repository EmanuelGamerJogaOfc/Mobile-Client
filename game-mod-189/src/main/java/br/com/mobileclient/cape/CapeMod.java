package br.com.mobileclient.cape;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@Mod(modid = "mobileclientcape", version = "0.1.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class CapeMod {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        File file = new File(mc.mcDataDir, "mobileclient/cape.png");
        if (!file.isFile()) return;
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null || image.getWidth() != 64 || image.getHeight() != 32) return;
            ResourceLocation texture = mc.getTextureManager()
                    .getDynamicTextureLocation("mobileclient_cape", new DynamicTexture(image));
            for (RenderPlayer renderer : mc.getRenderManager().getSkinMap().values()) {
                renderer.addLayer(new CapeLayer(renderer, texture));
            }
        } catch (IOException e) {
            System.err.println("[MobileClientCape] Could not read cape.png: " + e.getMessage());
        }
    }
}

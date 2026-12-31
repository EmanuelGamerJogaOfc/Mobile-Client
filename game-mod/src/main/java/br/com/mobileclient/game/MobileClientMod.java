package br.com.mobileclient.game;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Properties;

public final class MobileClientMod implements ClientModInitializer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    static boolean hudEnabled = true;
    static boolean showFps = true;
    static boolean showCps = true;
    static boolean showCoordinates = true;
    static boolean showKeys = true;
    static boolean showPing = true;
    static String hudPosition = "top_left";
    static float hudScale = 1.0f;
    static float hudX = 0.02f;
    static float hudY = 0.02f;
    static boolean cosmeticsEnabled = true;
    static int cosmeticHat = 0;
    static int cosmeticBack = 0;
    static int cosmeticAccessory = 0;
    private static boolean previousLeftDown;
    private static KeyBinding openMenuKey;
    private static final Path CONFIG = FabricLoader.getInstance()
            .getConfigDir().resolve("mobileclient.properties");

    @Override
    public void onInitializeClient() {
        loadConfig();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobileclient.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mobileclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new HudSettingsScreen());
            }
            trackClicks(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                renderHud(MinecraftClient.getInstance(), drawContext));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new CosmeticFeatureRenderer(playerRenderer));
            }
        });
    }

    private static void loadConfig() {
        Properties properties = new Properties();
        if (Files.isRegularFile(CONFIG)) {
            try (InputStream input = Files.newInputStream(CONFIG)) {
                properties.load(input);
                hudEnabled = Boolean.parseBoolean(properties.getProperty("hud", "true"));
                showFps = Boolean.parseBoolean(properties.getProperty("fps", "true"));
                showCps = Boolean.parseBoolean(properties.getProperty("cps", "true"));
                showCoordinates = Boolean.parseBoolean(properties.getProperty("coordinates", "true"));
                showKeys = Boolean.parseBoolean(properties.getProperty("keys", "true"));
                showPing = Boolean.parseBoolean(properties.getProperty("ping", "true"));
                String position = properties.getProperty("position", "top_left");
                hudPosition = isValidPosition(position) ? position : "top_left";
                hudX = clampHudCoordinate(Float.parseFloat(properties.getProperty("hud_x", position.endsWith("right") ? "0.85" : "0.02")));
                hudY = clampHudCoordinate(Float.parseFloat(properties.getProperty("hud_y", position.startsWith("bottom") ? "0.75" : "0.02")));
                cosmeticsEnabled = Boolean.parseBoolean(properties.getProperty("cosmetics", "true"));
                cosmeticHat = clampCosmetic(properties.getProperty("cosmetic_hat", "0"));
                cosmeticBack = clampCosmetic(properties.getProperty("cosmetic_back", "0"));
                cosmeticAccessory = clampCosmetic(properties.getProperty("cosmetic_accessory", "0"));
                try {
                    hudScale = clampHudScale(Float.parseFloat(properties.getProperty("scale", "1.0")));
                } catch (NumberFormatException ignored) {
                    hudScale = 1.0f;
                }
            } catch (IOException ignored) {
                // Defaults remain enabled if the configuration cannot be read.
            }
        }
    }

    static void saveConfig() {
        Properties properties = new Properties();
        properties.setProperty("hud", Boolean.toString(hudEnabled));
        properties.setProperty("fps", Boolean.toString(showFps));
        properties.setProperty("cps", Boolean.toString(showCps));
        properties.setProperty("coordinates", Boolean.toString(showCoordinates));
        properties.setProperty("keys", Boolean.toString(showKeys));
        properties.setProperty("ping", Boolean.toString(showPing));
        properties.setProperty("position", hudPosition);
        properties.setProperty("scale", Float.toString(hudScale));
        properties.setProperty("hud_x", Float.toString(hudX));
        properties.setProperty("hud_y", Float.toString(hudY));
        properties.setProperty("cosmetics", Boolean.toString(cosmeticsEnabled));
        properties.setProperty("cosmetic_hat", Integer.toString(cosmeticHat));
        properties.setProperty("cosmetic_back", Integer.toString(cosmeticBack));
        properties.setProperty("cosmetic_accessory", Integer.toString(cosmeticAccessory));
        Path temporary = CONFIG.resolveSibling(CONFIG.getFileName() + ".tmp");
        try {
            Files.createDirectories(CONFIG.getParent());
            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "Mobile Client HUD settings");
            }
            try {
                Files.move(temporary, CONFIG, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, CONFIG, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
            // Keep the current session usable if the disk is unavailable.
        } finally {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException ignored) {
                // A leftover temporary file is harmless and will be replaced next save.
            }
        }
    }

    static void resetHudSettings() {
        hudEnabled = true;
        showFps = true;
        showCps = true;
        showCoordinates = true;
        showKeys = true;
        showPing = true;
        hudPosition = "top_left";
        hudScale = 1.0f;
        hudX = 0.02f;
        hudY = 0.02f;
        saveConfig();
    }

    static void cycleHudPosition() {
        hudPosition = switch (hudPosition) {
            case "top_left" -> "top_right";
            case "top_right" -> "bottom_right";
            case "bottom_right" -> "bottom_left";
            default -> "top_left";
        };
        hudX = hudPosition.endsWith("right") ? 0.85f : 0.02f;
        hudY = hudPosition.startsWith("bottom") ? 0.75f : 0.02f;
        saveConfig();
    }

    static void cycleHudScale() {
        hudScale = hudScale >= 1.5f ? 0.75f : hudScale + 0.25f;
        saveConfig();
    }

    static Text hudScaleText() {
        return Text.translatable("screen.mobileclient.hud.scale.value",
                String.format(java.util.Locale.ROOT, "%.0f%%", hudScale * 100.0f));
    }

    private static int clampCosmetic(String value) {
        try { return Math.max(0, Math.min(4, Integer.parseInt(value))); }
        catch (NumberFormatException ignored) { return 0; }
    }

    static void cycleCosmetic(String category) {
        switch (category) {
            case "hat" -> cosmeticHat = (cosmeticHat + 1) % 5;
            case "back" -> cosmeticBack = (cosmeticBack + 1) % 5;
            case "accessory" -> cosmeticAccessory = (cosmeticAccessory + 1) % 5;
        }
        saveConfig();
    }

    static Text cosmeticText(String category) {
        int value = switch (category) { case "hat" -> cosmeticHat; case "back" -> cosmeticBack; default -> cosmeticAccessory; };
        String[] names = switch (category) {
            case "hat" -> new String[]{"Desativado", "Coroa", "Abóbora", "Capacete de diamante", "Capacete de ouro"};
            case "back" -> new String[]{"Desativado", "Asas Elytra", "Mochila de cobre", "Mochila de ametista", "Mochila de ouro"};
            default -> new String[]{"Desativado", "Cristal", "Estrela", "Pérola", "Diamante"};
        };
        return Text.literal((category.equals("hat") ? "Chapéu: " : category.equals("back") ? "Costas: " : "Acessório: ") + names[value]);
    }

    private static float clampHudCoordinate(float value) {
        return Math.max(0.0f, Math.min(0.98f, value));
    }

    private static float clampHudScale(float value) {
        return Math.max(0.75f, Math.min(1.5f, value));
    }

    static Text hudPositionText() {
        return Text.translatable("screen.mobileclient.hud.position.value",
                Text.translatable("screen.mobileclient.hud.position." + hudPosition));
    }

    private static boolean isValidPosition(String position) {
        return position.equals("top_left") || position.equals("top_right")
                || position.equals("bottom_left") || position.equals("bottom_right");
    }

    private static void trackClicks(MinecraftClient client) {
        long window = client.getWindow().getHandle();
        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        if (!focused) {
            // Avoid counting a held mouse button again after the game regains focus.
            previousLeftDown = false;
            LEFT_CLICKS.clear();
            return;
        }

        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT)
                == GLFW.GLFW_PRESS;
        long now = System.nanoTime();
        if (leftDown && !previousLeftDown) {
            LEFT_CLICKS.addLast(now);
        }
        previousLeftDown = leftDown;
        while (!LEFT_CLICKS.isEmpty()
                && now - LEFT_CLICKS.peekFirst() > 1_000_000_000L) {
            LEFT_CLICKS.removeFirst();
        }
    }

    private static void renderHud(MinecraftClient client,
                                  net.minecraft.client.gui.DrawContext context) {
        if (!hudEnabled || client.player == null || client.world == null) return;

        java.util.List<Text> lines = new java.util.ArrayList<>();
        lines.add(Text.literal("MOBILE CLIENT"));
        if (showFps) lines.add(Text.translatable(
                "hud.mobileclient.fps", client.getCurrentFps()));
        if (showCps) lines.add(Text.translatable(
                "hud.mobileclient.cps_approx", LEFT_CLICKS.size()));
        if (showCoordinates) lines.add(Text.translatable(
                "hud.mobileclient.coordinates",
                String.format(java.util.Locale.ROOT, "%.1f", client.player.getX()),
                String.format(java.util.Locale.ROOT, "%.1f", client.player.getY()),
                String.format(java.util.Locale.ROOT, "%.1f", client.player.getZ())));
        if (showKeys) lines.add(Text.translatable(
                "hud.mobileclient.keys", pressedKeys(client)));
        if (showPing && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                lines.add(Text.translatable("hud.mobileclient.ping", entry.getLatency()));
            }
        }

        int margin = 8;
        int lineHeight = 12;
        int maxWidth = 0;
        for (Text line : lines) {
            maxWidth = Math.max(maxWidth, client.textRenderer.getWidth(line));
        }
        int logicalWidth = (int) (client.getWindow().getScaledWidth() / hudScale);
        int logicalHeight = (int) (client.getWindow().getScaledHeight() / hudScale);
        int x = Math.max(0, Math.min(logicalWidth - maxWidth,
                Math.round(hudX * logicalWidth)));
        int y = Math.max(0, Math.min(logicalHeight - lines.size() * lineHeight,
                Math.round(hudY * logicalHeight)));
        context.getMatrices().push();
        context.getMatrices().scale(hudScale, hudScale, 1.0f);
        for (int i = 0; i < lines.size(); i++) {
            context.drawTextWithShadow(client.textRenderer, lines.get(i), x, y + i * lineHeight,
                    i == 0 ? 0x65B5FF : 0xFFFFFF);
        }
        context.getMatrices().pop();
    }

    private static String pressedKeys(MinecraftClient client) {
        StringBuilder keys = new StringBuilder();
        addKey(keys, "W", client.options.forwardKey.isPressed());
        addKey(keys, "A", client.options.leftKey.isPressed());
        addKey(keys, "S", client.options.backKey.isPressed());
        addKey(keys, "D", client.options.rightKey.isPressed());
        addKey(keys, "SPACE", client.options.jumpKey.isPressed());
        addKey(keys, "SHIFT", client.options.sneakKey.isPressed());
        return keys.length() == 0 ? "-" : keys.toString();
    }

    private static void addKey(StringBuilder out, String key, boolean pressed) {
        if (!pressed) return;
        if (out.length() > 0) out.append(' ');
        out.append(key);
    }
}

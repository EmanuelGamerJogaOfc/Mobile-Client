package br.com.mobileclient.game;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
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

        int x = 8;
        int y = 8;
        int line = 12;
        int white = 0xFFFFFF;
        context.drawTextWithShadow(client.textRenderer, Text.literal("MOBILE CLIENT"),
                x, y, 0x65B5FF);
        y += line;

        if (showFps) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.translatable("hud.mobileclient.fps", client.getCurrentFps()), x, y, white);
            y += line;
        }
        if (showCps) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.translatable("hud.mobileclient.cps_approx", LEFT_CLICKS.size()), x, y, white);
            y += line;
        }
        if (showCoordinates) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.translatable("hud.mobileclient.coordinates",
                            String.format(java.util.Locale.ROOT, "%.1f", client.player.getX()),
                            String.format(java.util.Locale.ROOT, "%.1f", client.player.getY()),
                            String.format(java.util.Locale.ROOT, "%.1f", client.player.getZ())),
                    x, y, white);
            y += line;
        }
        if (showKeys) {
            context.drawTextWithShadow(client.textRenderer,
                    Text.translatable("hud.mobileclient.keys", pressedKeys(client)), x, y, white);
            y += line;
        }
        if (showPing && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                context.drawTextWithShadow(client.textRenderer,
                        Text.translatable("hud.mobileclient.ping", entry.getLatency()), x, y, white);
            }
        }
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

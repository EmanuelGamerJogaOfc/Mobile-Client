package br.com.mobileclient.game;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public final class MobileClientMod implements ClientModInitializer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static boolean hudEnabled = true;
    private static boolean previousLeftDown;
    private static KeyBinding toggleHudKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobileclient.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.mobileclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.wasPressed()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal(
                            "Mobile Client HUD: " + (hudEnabled ? "ativado" : "desativado")
                    ), true);
                }
            }
            trackClicks(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderHud(
                MinecraftClient.getInstance(), drawContext
        ));
    }

    private static void trackClicks(MinecraftClient client) {
        if (client.getWindow() == null) return;
        boolean leftDown = GLFW.glfwGetMouseButton(
                client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT
        ) == GLFW.GLFW_PRESS;
        if (leftDown && !previousLeftDown) {
            long now = System.currentTimeMillis();
            LEFT_CLICKS.addLast(now);
        }
        previousLeftDown = leftDown;
        trimClicks(System.currentTimeMillis());
    }

    private static void trimClicks(long now) {
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) {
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
        int accent = 0x65B5FF;

        context.drawTextWithShadow(client.textRenderer, Text.literal("MOBILE CLIENT"), x, y, accent);
        y += line;
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("FPS: " + client.getCurrentFps()), x, y, white);
        y += line;
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("CPS: " + LEFT_CLICKS.size()), x, y, white);
        y += line;
        context.drawTextWithShadow(client.textRenderer,
                Text.literal(String.format("XYZ: %.1f / %.1f / %.1f",
                        client.player.getX(), client.player.getY(), client.player.getZ())),
                x, y, white);
        y += line;
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("Teclas: " + pressedKeys(client)), x, y, white);
        y += line;

        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                context.drawTextWithShadow(client.textRenderer,
                        Text.literal("Ping: " + entry.getLatency() + " ms"), x, y, white);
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

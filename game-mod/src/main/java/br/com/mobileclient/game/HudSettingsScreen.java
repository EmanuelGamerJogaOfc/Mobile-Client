package br.com.mobileclient.game;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class HudSettingsScreen extends Screen {
    public HudSettingsScreen() {
        super(Text.literal("Mobile Client - HUD"));
    }

    @Override
    protected void init() {
        int buttonWidth = 230;
        int x = (this.width - buttonWidth) / 2;
        int y = Math.max(48, (this.height - 230) / 2);
        int gap = 27;

        addToggle(x, y, buttonWidth, "HUD geral", () -> MobileClientMod.hudEnabled,
                value -> MobileClientMod.hudEnabled = value);
        addToggle(x, y + gap, buttonWidth, "FPS", () -> MobileClientMod.showFps,
                value -> MobileClientMod.showFps = value);
        addToggle(x, y + gap * 2, buttonWidth, "CPS", () -> MobileClientMod.showCps,
                value -> MobileClientMod.showCps = value);
        addToggle(x, y + gap * 3, buttonWidth, "Coordenadas", () -> MobileClientMod.showCoordinates,
                value -> MobileClientMod.showCoordinates = value);
        addToggle(x, y + gap * 4, buttonWidth, "Teclas pressionadas", () -> MobileClientMod.showKeys,
                value -> MobileClientMod.showKeys = value);
        addToggle(x, y + gap * 5, buttonWidth, "Ping", () -> MobileClientMod.showPing,
                value -> MobileClientMod.showPing = value);

        addDrawableChild(ButtonWidget.builder(Text.literal("Fechar"), button -> {
            MobileClientMod.saveConfig();
            close();
        }).dimensions(x, y + gap * 6, buttonWidth, 20).build());
    }

    private void addToggle(int x, int y, int width, String label,
                           BooleanSupplier getter, Consumer<Boolean> setter) {
        ButtonWidget button = ButtonWidget.builder(toggleText(label, getter.getAsBoolean()), widget -> {
            boolean enabled = !getter.getAsBoolean();
            setter.accept(enabled);
            widget.setMessage(toggleText(label, enabled));
            MobileClientMod.saveConfig();
        }).dimensions(x, y, width, 20).build();
        addDrawableChild(button);
    }

    private Text toggleText(String label, boolean enabled) {
        return Text.literal(label + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 24, 0xFFFFFF);
    }

    @Override
    public void close() {
        MobileClientMod.saveConfig();
        if (client != null) client.setScreen(null);
    }
}

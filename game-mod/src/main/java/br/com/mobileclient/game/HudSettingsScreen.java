package br.com.mobileclient.game;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class HudSettingsScreen extends Screen {
    public HudSettingsScreen() {
        super(Text.translatable("screen.mobileclient.hud.title"));
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(230, Math.max(100, width - 16));
        int buttonHeight = Math.max(14, Math.min(20, (height - 62) / 10));
        int gap = Math.max(1, Math.min(5, (height - 58 - buttonHeight * 11) / 10));
        int contentHeight = buttonHeight * 11 + gap * 10;
        int x = (width - buttonWidth) / 2;
        int y = Math.max(28, (height - contentHeight) / 2);

        addToggle(x, y, buttonWidth, buttonHeight, "screen.mobileclient.hud.enabled",
                () -> MobileClientMod.hudEnabled, value -> MobileClientMod.hudEnabled = value);
        addToggle(x, y + (buttonHeight + gap), buttonWidth, buttonHeight, "screen.mobileclient.hud.fps",
                () -> MobileClientMod.showFps, value -> MobileClientMod.showFps = value);
        addToggle(x, y + (buttonHeight + gap) * 2, buttonWidth, buttonHeight, "screen.mobileclient.hud.cps",
                () -> MobileClientMod.showCps, value -> MobileClientMod.showCps = value);
        addToggle(x, y + (buttonHeight + gap) * 3, buttonWidth, buttonHeight, "screen.mobileclient.hud.coordinates",
                () -> MobileClientMod.showCoordinates, value -> MobileClientMod.showCoordinates = value);
        addToggle(x, y + (buttonHeight + gap) * 4, buttonWidth, buttonHeight, "screen.mobileclient.hud.keys",
                () -> MobileClientMod.showKeys, value -> MobileClientMod.showKeys = value);
        addToggle(x, y + (buttonHeight + gap) * 5, buttonWidth, buttonHeight, "screen.mobileclient.hud.ping",
                () -> MobileClientMod.showPing, value -> MobileClientMod.showPing = value);

        addDrawableChild(ButtonWidget.builder(MobileClientMod.hudPositionText(), button -> {
            MobileClientMod.cycleHudPosition();
            button.setMessage(MobileClientMod.hudPositionText());
        }).dimensions(x, y + (buttonHeight + gap) * 6, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(MobileClientMod.hudScaleText(), button -> {
            MobileClientMod.cycleHudScale();
            button.setMessage(MobileClientMod.hudScaleText());
        }).dimensions(x, y + (buttonHeight + gap) * 7, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Editar posição (arrastar)"), button -> {
            if (client != null) client.setScreen(new HudDragEditorScreen());
        }).dimensions(x, y + (buttonHeight + gap) * 8, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.mobileclient.hud.reset"), button -> {
            MobileClientMod.resetHudSettings();
            clearAndInit();
        }).dimensions(x, y + (buttonHeight + gap) * 9, buttonWidth, buttonHeight).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(x, y + (buttonHeight + gap) * 10, buttonWidth, buttonHeight).build());
    }

    private void addToggle(int x, int y, int width, int height, String translationKey,
                           BooleanSupplier getter, Consumer<Boolean> setter) {
        ButtonWidget button = ButtonWidget.builder(toggleText(translationKey, getter.getAsBoolean()), widget -> {
            boolean enabled = !getter.getAsBoolean();
            setter.accept(enabled);
            widget.setMessage(toggleText(translationKey, enabled));
            MobileClientMod.saveConfig();
        }).dimensions(x, y, width, height).build();
        addDrawableChild(button);
    }

    private Text toggleText(String translationKey, boolean enabled) {
        return Text.translatable("screen.mobileclient.toggle",
                Text.translatable(translationKey),
                Text.translatable(enabled ? "options.on" : "options.off"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
    }

    private static final class HudDragEditorScreen extends Screen {
        private boolean dragging;
        private int previewWidth = 150;
        private int previewHeight = 82;

        HudDragEditorScreen() {
            super(Text.literal("Editor do HUD — arraste o quadro"));
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
            int x = Math.round(MobileClientMod.hudX * Math.max(1, width - previewWidth));
            int y = Math.round(MobileClientMod.hudY * Math.max(1, height - previewHeight));
            context.fill(x, y, x + previewWidth, y + previewHeight, 0xAA102040);
            context.drawBorder(x, y, previewWidth, previewHeight, 0xFF65B5FF);
            context.drawTextWithShadow(textRenderer, "MOBILE CLIENT", x + 8, y + 8, 0xFF65B5FF);
            context.drawTextWithShadow(textRenderer, "FPS  CPS  XYZ", x + 8, y + 24, 0xFFFFFFFF);
            context.drawTextWithShadow(textRenderer, "W A S D  PING", x + 8, y + 40, 0xFFFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer,
                    "Arraste o quadro. Clique em Concluir para salvar.", width / 2, height - 32, 0xFFFFFF);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        protected void init() {
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                    .dimensions(width / 2 - 55, height - 20, 110, 20).build());
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0 && mouseY < height - 24) {
                dragging = true;
                updatePosition(mouseX, mouseY);
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
            if (dragging && button == 0) {
                updatePosition(mouseX - previewWidth / 2.0, mouseY - previewHeight / 2.0);
                return true;
            }
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            if (button == 0 && dragging) {
                dragging = false;
                return true;
            }
            return super.mouseReleased(mouseX, mouseY, button);
        }

        private void updatePosition(double x, double y) {
            MobileClientMod.hudX = Math.max(0.0f, Math.min(1.0f - previewWidth / (float) Math.max(1, width),
                    (float) (x / Math.max(1, width))));
            MobileClientMod.hudY = Math.max(0.0f, Math.min(1.0f - previewHeight / (float) Math.max(1, height),
                    (float) (y / Math.max(1, height))));
        }

        @Override
        public void close() {
            MobileClientMod.saveConfig();
            if (client != null) client.setScreen(new HudSettingsScreen());
        }
    }

    @Override
    public void close() {
        MobileClientMod.saveConfig();
        if (client != null) client.setScreen(null);
    }
}

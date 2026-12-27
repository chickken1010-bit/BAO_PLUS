package com.baoplus.ui;

import com.baoplus.config.BaoPlusConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public final class BaoPlusConfigScreen extends Screen {
    private int page;
    private static final int PAGE_COUNT = 5;
    private final String[] pageNames = {"Timing", "Network", "Inventory", "Safety", "HUD"};

    public BaoPlusConfigScreen() {
        super(Text.literal("BAO PLUS - Auto Totem"));
    }

    @Override
    protected void init() {
        clearChildren();
        int center = width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Auto Totem: " + (BaoPlusConfig.enabled ? "ON" : "OFF")), button -> {
            BaoPlusConfig.enabled = !BaoPlusConfig.enabled;
            button.setMessage(Text.literal("Auto Totem: " + (BaoPlusConfig.enabled ? "ON" : "OFF")));
            BaoPlusConfig.save();
        }).dimensions(center - 150, 28, 140, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> {
            page = (page + PAGE_COUNT - 1) % PAGE_COUNT;
            init();
        }).dimensions(center + 92, 28, 28, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> {
            page = (page + 1) % PAGE_COUNT;
            init();
        }).dimensions(center + 124, 28, 28, 20).build());

        int x = center - 150;
        int y = 90;
        switch (page) {
            case 0 -> {
                addDoubleSlider(x, y, "Trigger HP", BaoPlusConfig.triggerHp, 1, 20, v -> BaoPlusConfig.triggerHp = v, " %.1f HP");
                addIntSlider(x, y + 54, "Equip Delay", BaoPlusConfig.equipDelayMs, 0, 2000, v -> BaoPlusConfig.equipDelayMs = v, " %d ms");
                addIntSlider(x, y + 108, "Switch Delay", BaoPlusConfig.switchDelayMs, 0, 2000, v -> BaoPlusConfig.switchDelayMs = v, " %d ms");
            }
            case 1 -> {
                addIntSlider(x, y, "Retry Delay", BaoPlusConfig.retryDelayMs, 100, 5000, v -> BaoPlusConfig.retryDelayMs = v, " %d ms");
                addToggle(x, y + 54, "Ping Mode", () -> BaoPlusConfig.pingMode, v -> BaoPlusConfig.pingMode = v);
                addToggle(x, y + 108, "Inventory Move", () -> BaoPlusConfig.inventoryMove, v -> BaoPlusConfig.inventoryMove = v);
            }
            case 2 -> {
                addToggle(x, y, "Inventory Priority (inventory first)", () -> BaoPlusConfig.inventoryPriority, v -> BaoPlusConfig.inventoryPriority = v);
                addToggle(x, y + 54, "Offhand Check", () -> BaoPlusConfig.offhandCheck, v -> BaoPlusConfig.offhandCheck = v);
                addToggle(x, y + 108, "Ghost Totem Protection", () -> BaoPlusConfig.ghostTotemProtection, v -> BaoPlusConfig.ghostTotemProtection = v);
            }
            case 3 -> {
                addToggle(x, y, "Emergency Mode", () -> BaoPlusConfig.emergencyMode, v -> BaoPlusConfig.emergencyMode = v);
                addToggle(x, y + 54, "Damage Prediction", () -> BaoPlusConfig.damagePrediction, v -> BaoPlusConfig.damagePrediction = v);
                addToggle(x, y + 108, "Packet Sync Check", () -> BaoPlusConfig.packetSync, v -> BaoPlusConfig.packetSync = v);
            }
            case 4 -> {
                addIntSlider(x, y, "Retry Count", BaoPlusConfig.retryCount, 0, 8, v -> BaoPlusConfig.retryCount = v, " %d");
                addToggle(x, y + 54, "Show Totem Count", () -> BaoPlusConfig.showTotemCount, v -> BaoPlusConfig.showTotemCount = v);
                addToggle(x, y + 108, "Show Inventory HUD", () -> BaoPlusConfig.showInventoryHud, v -> BaoPlusConfig.showInventoryHud = v);
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Preset: " + presetName()), button -> {
            BaoPlusConfig.applyPreset((BaoPlusConfig.preset + 1) % 3);
            init();
        }).dimensions(center - 150, height - 58, 94, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), button -> {
            BaoPlusConfig.applyPreset(0);
            init();
        }).dimensions(center - 52, height - 58, 66, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> {
            BaoPlusConfig.save();
            button.setMessage(Text.literal("Saved"));
        }).dimensions(center + 18, height - 58, 66, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close()).dimensions(center + 88, height - 58, 62, 20).build());
    }

    private String presetName() {
        return switch (BaoPlusConfig.preset) {
            case 1 -> "Safe";
            case 2 -> "Fast";
            default -> "Balanced";
        };
    }

    private void addToggle(int x, int y, String label, java.util.function.BooleanSupplier getter, Consumer<Boolean> setter) {
        ButtonWidget widget = ButtonWidget.builder(toggleText(label, getter.getAsBoolean()), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleText(label, next));
            BaoPlusConfig.save();
        }).dimensions(x, y, 300, 24).build();
        addDrawableChild(widget);
    }

    private Text toggleText(String label, boolean value) {
        return Text.literal(label + ": " + (value ? "ON" : "OFF"));
    }

    private void addIntSlider(int x, int y, String label, int current, int min, int max,
                              Consumer<Integer> setter, String suffix) {
        double normalized = (current - min) / (double) (max - min);
        addDrawableChild(new SliderWidget(x, y, 300, 24, Text.empty(), normalized) {
            private int currentValue() {
                return min + (int) Math.round(value * (max - min));
            }
            @Override protected void updateMessage() {
                setMessage(Text.literal(label + String.format(suffix, currentValue())));
            }
            @Override protected void applyValue() {
                setter.accept(BaoPlusConfig.clamp(currentValue(), min, max));
                BaoPlusConfig.save();
            }
        });
    }

    private void addDoubleSlider(int x, int y, String label, double current, double min, double max,
                                 Consumer<Double> setter, String suffix) {
        double normalized = (current - min) / (max - min);
        addDrawableChild(new SliderWidget(x, y, 300, 24, Text.empty(), normalized) {
            private double currentValue() {
                return Math.round((min + value * (max - min)) * 2.0) / 2.0;
            }
            @Override protected void updateMessage() {
                setMessage(Text.literal(label + String.format(suffix, currentValue())));
            }
            @Override protected void applyValue() {
                setter.accept(BaoPlusConfig.clamp(currentValue(), min, max));
                BaoPlusConfig.save();
            }
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xEE080A12);
        context.fill(width / 2 - 160, 12, width / 2 + 160, height - 12, 0xFF171B28);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Page " + (page + 1) + "/" + PAGE_COUNT + " - " + pageNames[page]),
                width / 2, 58, 0xFF9EDBFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Right Shift: toggle  |  F8: settings"), width / 2, height - 28, 0xFFB8B8C8);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        BaoPlusConfig.save();
        if (client != null) client.setScreen(null);
    }
}

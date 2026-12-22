package com.example.utilitymenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class UtilityMenuScreen extends Screen {
    private static final int BTN_W = 150;
    private static final int BTN_H = 20;
    private static final int GAP = 6;

    public UtilityMenuScreen() {
        super(Text.literal("Utility Menu"));
    }

    private static Text toggleLabel(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "AN" : "AUS"));
    }

    private ButtonWidget toggle(int x, int y, String name, BooleanSupplier getter, Consumer<Boolean> setter) {
        return ButtonWidget.builder(toggleLabel(name, getter.getAsBoolean()), button -> {
            setter.accept(!getter.getAsBoolean());
            button.setMessage(toggleLabel(name, getter.getAsBoolean()));
        }).dimensions(x, y, BTN_W, BTN_H).build();
    }

    private ButtonWidget action(int x, int y, String label, Runnable run) {
        return ButtonWidget.builder(Text.literal(label), button -> run.run())
                .dimensions(x, y, BTN_W, BTN_H).build();
    }

    @Override
    protected void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int left = this.width / 2 - BTN_W - GAP / 2;
        int right = this.width / 2 + GAP / 2;
        int y = 50;
        int step = BTN_H + GAP;

        addDrawableChild(toggle(left, y, "Fullbright",
                () -> UtilityMenuClient.fullbright, v -> UtilityMenuClient.fullbright = v));
        addDrawableChild(toggle(right, y, "Fly",
                () -> UtilityMenuClient.fly, v -> UtilityMenuClient.fly = v));
        y += step;

        addDrawableChild(toggle(left, y, "Sprint-Boost",
                () -> UtilityMenuClient.sprintBoost, v -> UtilityMenuClient.sprintBoost = v));
        addDrawableChild(action(right, y, "Heilen + Sättigung", () -> ServerActions.heal(mc)));
        y += step;

        addDrawableChild(action(left, y, "Zeit: Tag", () -> ServerActions.setTime(mc, 1000)));
        addDrawableChild(action(right, y, "Zeit: Nacht", () -> ServerActions.setTime(mc, 13000)));
        y += step;

        addDrawableChild(action(left, y, "Wetter: Klar", () -> ServerActions.setWeather(mc, false, false)));
        addDrawableChild(action(right, y, "Wetter: Regen", () -> ServerActions.setWeather(mc, true, false)));
        y += step;

        addDrawableChild(ButtonWidget.builder(Text.literal("Schließen"), b -> close())
                .dimensions(this.width / 2 - BTN_W / 2, y + 10, BTN_W, BTN_H).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 25, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

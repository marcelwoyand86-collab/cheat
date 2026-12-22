package com.example.utilitymenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class UtilityMenuClient implements ClientModInitializer {
    public static boolean fullbright = false;
    public static boolean fly = false;
    public static boolean sprintBoost = false;

    private static KeyBinding openKey;
    private static boolean wasFullbright = false;
    private static boolean wasFly = false;

    @Override
    public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.utilitymenu.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.utilitymenu"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        while (openKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new UtilityMenuScreen());
            }
        }

        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }

        // Fullbright über clientseitigen Nachtsicht-Effekt
        if (fullbright) {
            StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (current == null || current.getDuration() < 600) {
                player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 1200, 0, false, false));
            }
            wasFullbright = true;
        } else if (wasFullbright) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            wasFullbright = false;
        }

        // Fly (nur Einzelspieler, wird auch am integrierten Server gesetzt)
        if (fly) {
            player.getAbilities().allowFlying = true;
            if (!wasFly) {
                ServerActions.setFlight(client, true);
            }
            wasFly = true;
        } else if (wasFly) {
            ServerActions.setFlight(client, false);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().allowFlying = false;
                player.getAbilities().flying = false;
            }
            wasFly = false;
        }

        // Sprint-Boost
        if (sprintBoost && player.isSprinting() && player.isOnGround()) {
            Vec3d v = player.getVelocity();
            player.setVelocity(v.x * 1.15, v.y, v.z * 1.15);
        }
    }
}

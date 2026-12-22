package com.example.utilitymenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.function.BiConsumer;

/** Aktionen, die nur im Einzelspieler (integrierter Server) funktionieren. */
public final class ServerActions {
    private ServerActions() {}

    private static void run(MinecraftClient client, BiConsumer<IntegratedServer, ServerPlayerEntity> action) {
        IntegratedServer server = client.getServer();
        if (server == null || client.player == null) {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("Nur im Einzelspieler verfügbar."), true);
            }
            return;
        }
        java.util.UUID id = client.player.getUuid();
        server.execute(() -> {
            ServerPlayerEntity sp = server.getPlayerManager().getPlayer(id);
            if (sp != null) {
                action.accept(server, sp);
            }
        });
    }

    public static void setFlight(MinecraftClient client, boolean enabled) {
        IntegratedServer server = client.getServer();
        if (server == null || client.player == null) {
            return;
        }
        java.util.UUID id = client.player.getUuid();
        server.execute(() -> {
            ServerPlayerEntity sp = server.getPlayerManager().getPlayer(id);
            if (sp == null) return;
            PlayerAbilities abilities = sp.getAbilities();
            abilities.allowFlying = enabled || sp.isCreative() || sp.isSpectator();
            if (!abilities.allowFlying) {
                abilities.flying = false;
            }
            sp.sendAbilitiesUpdate();
        });
    }

    public static void setTime(MinecraftClient client, long time) {
        run(client, (server, sp) -> server.getOverworld().setTimeOfDay(time));
    }

    public static void setWeather(MinecraftClient client, boolean rain, boolean thunder) {
        run(client, (server, sp) -> {
            if (rain || thunder) {
                server.getOverworld().setWeather(0, 6000, true, thunder);
            } else {
                server.getOverworld().setWeather(6000, 0, false, false);
            }
        });
    }

    public static void heal(MinecraftClient client) {
        run(client, (server, sp) -> {
            sp.setHealth(sp.getMaxHealth());
            sp.getHungerManager().setFoodLevel(20);
            sp.getHungerManager().setSaturationLevel(20.0f);
        });
    }
}

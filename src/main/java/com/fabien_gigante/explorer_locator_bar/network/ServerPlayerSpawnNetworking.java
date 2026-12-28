package com.fabien_gigante.explorer_locator_bar.network;

import java.util.Optional;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayerSpawnNetworking {
    private ServerPlayerSpawnNetworking() {}

    public static void init() {
        PayloadTypeRegistry.clientboundPlay().register(ServerPlayerSpawnPayload.TYPE, ServerPlayerSpawnPayload.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendPlayerSpawnData(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> sendPlayerSpawnData(newPlayer));
    }

    public static void sendPlayerSpawnData(ServerPlayer player) {
        if (player.connection == null || !player.connection.isAcceptingMessages()) return;
        if (!ServerPlayNetworking.canSend(player, ServerPlayerSpawnPayload.TYPE)) return;
        ServerPlayer.RespawnConfig respawnConfig = player.getRespawnConfig();
        Optional<GlobalPos> playerSpawn = respawnConfig != null ? Optional.of(respawnConfig.respawnData().globalPos()) : Optional.empty();
        ServerPlayNetworking.send(player, new ServerPlayerSpawnPayload(playerSpawn));
    }
}

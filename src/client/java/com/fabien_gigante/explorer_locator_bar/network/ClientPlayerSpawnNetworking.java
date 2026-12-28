package com.fabien_gigante.explorer_locator_bar.network;

import com.fabien_gigante.explorer_locator_bar.ClientPlayerSpawnData;
import com.fabien_gigante.explorer_locator_bar.ExplorerLocatorBarClient;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientPlayerSpawnNetworking {
    private ClientPlayerSpawnNetworking() {}

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(ServerPlayerSpawnPayload.TYPE, (payload, context) -> {
            ClientPlayerSpawnData.setPlayerSpawn(payload.playerSpawn());
            ExplorerLocatorBarClient.waypointTracker.setChanged();
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> clearPlayerSpawnData());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clearPlayerSpawnData());
    }

    private static void clearPlayerSpawnData() {
        ClientPlayerSpawnData.clear();
        ExplorerLocatorBarClient.waypointTracker.reset();
    }
}

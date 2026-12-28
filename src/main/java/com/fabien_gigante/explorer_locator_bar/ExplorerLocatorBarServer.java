package com.fabien_gigante.explorer_locator_bar;

import net.fabricmc.api.ModInitializer;

import com.fabien_gigante.explorer_locator_bar.network.ServerPlayerSpawnNetworking;

public class ExplorerLocatorBarServer implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerPlayerSpawnNetworking.init();
    }
}

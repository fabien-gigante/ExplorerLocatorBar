package com.fabien_gigante.explorer_locator_bar;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fabien_gigante.explorer_locator_bar.network.ServerPlayerSpawnNetworking;

public class ExplorerLocatorBarServer implements ModInitializer {
	public static final String MOD_ID = "explorer_locator_bar";
   	public static final Logger LOGGER = LoggerFactory.getLogger("Explorer Locator Bar");

    @Override
    public void onInitialize() {
		LOGGER.info("Initializing Locator Lodestones (Server)");
        ServerPlayerSpawnNetworking.init();
    }
}

package com.fabien_gigante.explorer_locator_bar.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import com.fabien_gigante.explorer_locator_bar.ExplorerLocatorBarClient;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import org.jetbrains.annotations.Nullable;

public class ConfigManager {
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve(ExplorerLocatorBarClient.MOD_ID + ".json");
    private static Config CONFIG = Config.DEFAULT;
    private static Runnable reloadCallback = null;

    public static void initConfig(@Nullable Runnable reloadCallback) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommands.literal(ExplorerLocatorBarClient.id("reloadconfig").toString()).executes(context -> {
                    reloadConfig();
                    context.getSource().sendFeedback(Component.translatable("explorer_locator_bar.reload"));
                    return 1;
                })
        ));
        reloadConfig();
        ConfigManager.reloadCallback = reloadCallback;
    }

    public static Config getConfig() {
         return CONFIG; 
    }

    public static void setConfig(Config config) {
        CONFIG = config;
        writeConfigToFile(CONFIG);
        if (reloadCallback != null) reloadCallback.run();
    }

    public static void reloadConfig() {
        CONFIG = readConfigFromFile();
        writeConfigToFile(CONFIG);
        if (reloadCallback != null) reloadCallback.run();
    }

    public static Config readConfigFromFile() {
        if (CONFIG_FILE.toFile().exists()) {
            JsonElement element = readObjectFromFile();
            if (element != null && element.isJsonObject()) {
                JsonObject object = element.getAsJsonObject();
                migrateConfigKey(object, "show_spawn", "show_world_spawn");
                JsonElement colorsElement = object.get("colors");
                if (colorsElement != null && colorsElement.isJsonObject())
                    migrateConfigKey(colorsElement.getAsJsonObject(), "spawn_color", "world_spawn_color");
            }
            DataResult<Pair<Config, JsonElement>> result = Config.CODEC.decode(JsonOps.INSTANCE, element);
            if (result.isSuccess()) {
                return result.getOrThrow().getFirst();
            }
        }
        return Config.DEFAULT;
    }

    private static void migrateConfigKey(JsonObject object, String oldKey, String newKey) {
        JsonElement oldValue = object.remove(oldKey);
        if (oldValue != null && !object.has(newKey)) object.add(newKey, oldValue);
    }

    public static JsonElement readObjectFromFile() {
        try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
            return new GsonBuilder().setPrettyPrinting().create().fromJson(reader, JsonElement.class);
        } catch (IOException e) {
            ExplorerLocatorBarClient.LOGGER.error("Could not read config file. Default values will be used instead", e);
            return null;
        } catch (JsonSyntaxException e) {
            ExplorerLocatorBarClient.LOGGER.error("Config file did not use valid syntax. Default config values will be used instead", e);
            return null;
        }
    }

    public static void writeConfigToFile(Config config) {
        DataResult<JsonElement> result = Config.CODEC.encodeStart(JsonOps.INSTANCE, config);
        if (result.isSuccess()) {
            writeObjectToFile(result.getOrThrow());
        } else {
            ExplorerLocatorBarClient.LOGGER.error("Could not create default config object!");
        }
    }

    public static void writeObjectToFile(JsonElement element) {
        try {
            Writer writer = Files.newBufferedWriter(CONFIG_FILE);
            new GsonBuilder().setPrettyPrinting().create().toJson(element, writer);
            writer.close();
        } catch (IOException e) {
            ExplorerLocatorBarClient.LOGGER.error("Could not write configuration file.", e);
        }
    }
}

package com.lypaka.spawnmanager.Commands;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Config.AreaConfigLoader;
import com.lypaka.spawnmanager.Config.SpawnDataLoader;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.SpawnManager;
import net.minecraft.server.command.ServerCommandSource;

import java.nio.file.Path;

public class ReloadSpawnsCommand {

    public static int reload (ServerCommandSource source, String regionName, Area area, SpawnType type) {

        Path directory = AreaConfigLoader.getDirectory(regionName, area);
        try {

            AreaConfigLoader.loadSpawner(area, directory, type);
            source.sendFeedback(() -> FancyTextHandler.getFormattedText("&aSuccessfully reloaded " + type.name().toLowerCase() + " spawns for " + area.getName() + "!"), false);
            return 1;

        } catch (Exception e) {

            source.sendError(FancyTextHandler.getFormattedText("&cFailed to reload spawner: " + e.getMessage()));
            SpawnManager.logger.error("Failed to reload spawner", e);
            return 0;

        }

    }

    public static int reloadFile (ServerCommandSource source, String regionName, Area area, SpawnType type, String filename) {

        if (!SpawnRegistry.hasSpawner(area, type)) {

            source.sendError(FancyTextHandler.getFormattedText("&cThis area does not have that spawner registered!"));
            return 0;

        }
        Path directory = AreaConfigLoader.getDirectory(regionName, area);
        try {

            filename = SpawnDataLoader.normalizeFilename(filename);
            SpawnData data = SpawnDataLoader.loadFile(directory, type, filename);
            if (!SpawnRegistry.registerSpawn(area, type, filename, data)) {

                source.sendError(FancyTextHandler.getFormattedText("&cFailed to register spawn!"));
                return 0;

            }
            String message = "&aSuccessfully reloaded " + filename + "!";
            source.sendFeedback(() -> FancyTextHandler.getFormattedText(message), false);
            return 1;

        } catch (Exception e) {

            source.sendError(FancyTextHandler.getFormattedText("&cFailed to reload spawn: " + e.getMessage()));
            SpawnManager.logger.error("Failed to reload spawn file", e);
            return 0;

        }

    }

}
package com.lypaka.spawnmanager.Config;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Regions.Region;
import com.lypaka.areamanager.Regions.RegionHandler;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.SpawnManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;

public class AreaConfigLoader {

    public static void loadAreas() throws IOException, ObjectMappingException {
        SpawnManager.logger.info("AreaConfigLoader called!");
        SpawnManager.logger.info("Registered regions: " + RegionHandler.regionMap.size());
        SpawnManager.logger.info("[SpawnManager] Loading spawn areas...");
        for (Map.Entry<String, Region> entry : RegionHandler.regionMap.entrySet()) {

            String regionName = entry.getKey();
            Region region = entry.getValue();
            SpawnManager.logger.info("Region: " + regionName);
            SpawnManager.logger.info("Registered areas: " + region.getAreas().size());
            for (Area area : region.getAreas()) {

                loadArea(regionName, area);

            }

        }
        SpawnManager.logger.info("[SpawnManager] Finished loading spawn areas.");

    }

    public static void loadArea (String regionName, Area area) throws IOException, ObjectMappingException {

        Path directory = Paths.get(
                "./config/spawnmanager/regions",
                regionName,
                area.getName()
        );

        SpawnManager.logger.info("Creating directory: " + directory.toAbsolutePath());
        Files.createDirectories(directory);

        for (SpawnType type : SpawnType.values()) {

            loadSpawner(area, directory, type);

        }

    }

    public static void loadSpawner (Area area, Path directory, SpawnType type) throws IOException, ObjectMappingException {

        SpawnerSettings settings = SpawnerSettingsLoader.load(directory, type);
        Map<String, SpawnData> spawns = SpawnDataLoader.load(directory, type);
        SpawnerData data = new SpawnerData(settings, spawns);
        SpawnRegistry.register(area, type, data);
        if (!spawns.isEmpty()) {

            SpawnManager.logger.info("[SpawnManager] Loaded " + spawns.size() + " " + type.name().toLowerCase(Locale.ROOT) + " spawns for " + area.getName());

        }

    }

    public static Path getDirectory (String region, Area area) {

        return Paths.get("./config/spawnmanager/regions", region, area.getName());

    }

}
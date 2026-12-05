package com.lypaka.spawnmanager.Registries;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Config.SpawnDataLoader;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SpawnRegistry {

    private static final Map<Area, Map<SpawnType, SpawnerData>> registry = new HashMap<>();

    public static void register (Area area, SpawnType type, SpawnerData data) {

        registry.computeIfAbsent(area, key -> new EnumMap<>(SpawnType.class)).put(type, data);

    }

    public static SpawnerData get (Area area, SpawnType type) {

        Map<SpawnType, SpawnerData> spawners = registry.get(area);
        if (spawners == null) return null;
        return spawners.get(type);

    }

    public static boolean hasSpawner (Area area, SpawnType type) {

        return get(area, type) != null;

    }

    public static void remove (Area area, SpawnType type) {

        Map<SpawnType, SpawnerData> spawners = registry.get(area);
        if (spawners == null) return;
        spawners.remove(type);
        if (spawners.isEmpty()) registry.remove(area);

    }

    public static boolean registerSpawn (Area area, SpawnType type, String filename, SpawnData data) {

        SpawnerData spawner = get(area, type);
        if (spawner == null) return false;
        filename = SpawnDataLoader.normalizeFilename(filename);
        spawner.spawns().put(filename, data);
        return true;

    }

    public static boolean removeSpawn (Area area, SpawnType type, String filename) {

        SpawnerData spawner = get(area, type);
        if (spawner == null) return false;
        filename = SpawnDataLoader.normalizeFilename(filename);
        return spawner.spawns().remove(filename) != null;

    }

    public static SpawnData getSpawn (Area area, SpawnType type, String filename) {

        SpawnerData spawner = get(area, type);
        if (spawner == null) return null;
        filename = SpawnDataLoader.normalizeFilename(filename);
        return spawner.spawns().get(filename);

    }

    public static boolean hasSpawn (Area area, SpawnType type, String filename) {

        return getSpawn(area, type, filename) != null;

    }

    public static List<String> getSpawnFiles (Area area, SpawnType type) {

        SpawnerData spawner = get(area, type);
        if (spawner == null) return List.of();
        return spawner.spawns().keySet().stream()
                .sorted()
                .toList();

    }

}

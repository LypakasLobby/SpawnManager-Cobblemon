package com.lypaka.spawnmanager.Registries;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.TrackedSpawn;

import java.util.*;

public class SpawnTracker {

    private static final Map<UUID, TrackedSpawn> trackedSpawns = new HashMap<>();

    public static void register (PokemonEntity entity, SpawnContext context) {

        UUID owner = context.player() == null ? null : context.player().getUuid();
        TrackedSpawn spawn = new TrackedSpawn(
                entity,
                owner,
                context.area(),
                context.type(),
                System.currentTimeMillis()
        );
        trackedSpawns.put(entity.getUuid(), spawn);

    }

    public static TrackedSpawn get (UUID uuid) {

        return trackedSpawns.get(uuid);

    }

    public static boolean isTracked (UUID uuid) {

        return trackedSpawns.containsKey(uuid);

    }

    public static void unregister (UUID uuid) {

        trackedSpawns.remove(uuid);

    }

    public static List<TrackedSpawn> getSpawns (UUID owner) {

        return trackedSpawns.values().stream()
                .filter(spawn -> Objects.equals(owner, spawn.owner()))
                .filter(SpawnTracker::isActive)
                .toList();

    }

    public static List<TrackedSpawn> getSpawns (Area area, SpawnType type) {

        return trackedSpawns.values().stream()
                .filter(spawn -> spawn.area().equals(area))
                .filter(spawn -> spawn.type() == type)
                .filter(SpawnTracker::isActive)
                .toList();

    }

    public static int count (Area area, SpawnType type) {

        return (int) trackedSpawns.values().stream()
                .filter(spawn -> spawn.area().equals(area))
                .filter(spawn -> spawn.type() == type)
                .filter(SpawnTracker::isActive)
                .count();

    }

    public static int count (UUID owner, Area area, SpawnType type) {

        return (int) trackedSpawns.values().stream()
                .filter(spawn -> Objects.equals(owner, spawn.owner()))
                .filter(spawn -> spawn.area().equals(area))
                .filter(spawn -> spawn.type() == type)
                .filter(SpawnTracker::isActive)
                .count();

    }

    public static void cleanup () {

        trackedSpawns.values().removeIf(spawn -> !isActive(spawn));

    }

    private static boolean isActive (TrackedSpawn spawn) {

        return !spawn.entity().isRemoved() && spawn.entity().isAlive();

    }

    public static void clear () {

        trackedSpawns.clear();

    }

    public static void unregisterPokemon (UUID pokemonUUID) {

        trackedSpawns.entrySet().removeIf(entry -> entry.getValue().entity().getPokemon().getUuid().equals(pokemonUUID));

    }

}

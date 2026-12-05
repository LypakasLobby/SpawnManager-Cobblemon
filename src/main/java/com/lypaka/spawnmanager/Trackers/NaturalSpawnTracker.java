package com.lypaka.spawnmanager.Trackers;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.Spawners.NaturalSpawner;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NaturalSpawnTracker {

    private static final Map<UUID, TimerData> trackers = new HashMap<>();

    private record TimerData (
            Area area,
            ServerWorld world,
            int seconds
    ) {}

    public static void tick (MinecraftServer server) {

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

            track(player);

        }

    }

    private static void track (ServerPlayerEntity player) {

        UUID uuid = player.getUuid();

        if (!player.isAlive() || player.isSpectator()) {

            reset(uuid);
            return;

        }
        Area area = AreaHandler.getLowestPriorityArea(player);
        if (area == null) {

            reset(uuid);
            return;

        }
        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.NATURAL);
        if (spawner == null || spawner.spawns().isEmpty()) {

            reset(uuid);
            return;

        }
        SpawnerSettings settings = spawner.settings();
        if (settings.spawnAttemptChance() <= 0.0) {

            reset(uuid);
            return;

        }
        ServerWorld world = player.getServerWorld();
        TimerData previous = trackers.get(uuid);
        int seconds = 0;
        if (previous != null && previous.area().equals(area) && previous.world() == world) {

            seconds = previous.seconds();

        }
        seconds++;
        if (seconds >= settings.secondsBetweenAttempts()) {

            trackers.put(uuid, new TimerData(area, world, 0));
            NaturalSpawner.attemptSpawn(player, area);
            return;

        }
        trackers.put(uuid, new TimerData(area, world, seconds));

    }

    public static void reset (UUID uuid) {

        trackers.remove(uuid);

    }

    public static void clear () {

        trackers.clear();

    }

}

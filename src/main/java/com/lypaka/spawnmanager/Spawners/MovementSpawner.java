package com.lypaka.spawnmanager.Spawners;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.Handlers.SpawnHandler;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.Trackers.SpawnStepTracker;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class MovementSpawner {

    public static void attemptSpawn (ServerPlayerEntity player, Area area, SpawnType type, int stepsTaken) {

        if (area == null) {

            SpawnStepTracker.reset(player.getUuid(), type);
            return;

        }
        SpawnerData spawner = SpawnRegistry.get(area, type);
        if (spawner == null || spawner.spawns().isEmpty()) {

            SpawnStepTracker.reset(player.getUuid(), type);
            return;

        }
        SpawnerSettings settings = spawner.settings();
        if (settings.spawnAttemptChance() <= 0) {

            SpawnStepTracker.reset(player.getUuid(), type);
            return;

        }
        ServerWorld world = player.getServerWorld();
        BlockPos position = player.getBlockPos();
        BlockPos triggerPosition = type == SpawnType.CAVE ? position.down() : position;
        String block = Registries.BLOCK.getId(world.getBlockState(triggerPosition).getBlock()).toString();
        if (!settings.blockIDs().contains(block)) {

            SpawnStepTracker.reset(player.getUuid(), type);
            return;

        }
        SpawnContext context = SpawnContextFactory.create(player, world, position, area, type);
        if (type == SpawnType.CAVE && !context.location().equalsIgnoreCase("underground")) {

            SpawnStepTracker.reset(player.getUuid(), type);
            return;

        }
        if (!SpawnStepTracker.increment(player, area, type, stepsTaken, settings.stepsBetweenAttempts())) return;
        SpawnHandler.attemptSpawn(context);

    }

}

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
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class SurfSpawner {

    public static void attemptSpawn (ServerPlayerEntity player, Area area, BlockPos position, int stepsTaken) {

        if (area == null) {

            SpawnStepTracker.reset(player.getUuid(), SpawnType.SURF);
            return;

        }
        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.SURF);
        if (spawner == null || spawner.spawns().isEmpty()) {

            SpawnStepTracker.reset(player.getUuid(), SpawnType.SURF);
            return;

        }
        SpawnerSettings settings = spawner.settings();
        if (settings.spawnAttemptChance() <= 0) {

            SpawnStepTracker.reset(player.getUuid(), SpawnType.SURF);
            return;

        }
        ServerWorld world = player.getServerWorld();
        if (!world.getFluidState(position).isIn(FluidTags.WATER)) {

            SpawnStepTracker.reset(player.getUuid(), SpawnType.SURF);
            return;

        }
        String block = Registries.BLOCK.getId(world.getBlockState(position).getBlock()).toString();
        if (!settings.blockIDs().isEmpty() && !settings.blockIDs().contains(block)) {

            SpawnStepTracker.reset(player.getUuid(), SpawnType.SURF);
            return;

        }
        if (!SpawnStepTracker.increment(player, area, SpawnType.SURF, stepsTaken, settings.stepsBetweenAttempts())) return;
        SpawnContext context = SpawnContextFactory.create(player, world, position, area, SpawnType.SURF);
        SpawnHandler.attemptSpawn(context);

    }

}

package com.lypaka.spawnmanager.Spawners;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.Handlers.SpawnHandler;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class NaturalSpawner {

    public static void attemptSpawn (ServerPlayerEntity player, Area area) {

        if (area == null) return;

        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.NATURAL);
        if (spawner == null || spawner.spawns().isEmpty()) return;
        if (spawner.settings().spawnAttemptChance() <= 0.0) return;
        ServerWorld world = player.getServerWorld();
        BlockPos position = player.getBlockPos();
        SpawnContext context = SpawnContextFactory.create(player, world, position, area, SpawnType.NATURAL);
        SpawnHandler.attemptSpawn(context);

    }

}
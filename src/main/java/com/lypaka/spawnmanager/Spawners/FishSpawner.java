package com.lypaka.spawnmanager.Spawners;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.Handlers.SpawnHandler;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class FishSpawner {

    public static boolean isManaged (ServerPlayerEntity player, BlockPos position) {

        ServerWorld world = player.getServerWorld();
        position = resolveWaterPosition(world, position);
        if (position == null) return false;

        Area area = resolveArea(world, position);
        if (area == null) return false;

        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.FISH);
        return spawner != null;

    }

    public static boolean attemptSpawn (ServerPlayerEntity player, BlockPos position) {

        return attemptSpawn(player, position, "none");

    }

    public static boolean attemptSpawn (ServerPlayerEntity player, BlockPos position, String fishingRod) {

        ServerWorld world = player.getServerWorld();
        position = resolveWaterPosition(world, position);
        if (position == null) return false;

        Area area = resolveArea(world, position);
        if (area == null) return false;

        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.FISH);
        if (spawner == null || spawner.spawns().isEmpty()) return false;

        SpawnerSettings settings = spawner.settings();
        if (settings.spawnAttemptChance() <= 0.0) return false;

        String block = Registries.BLOCK.getId(world.getBlockState(position).getBlock()).toString();
        if (!settings.blockIDs().isEmpty() && !settings.blockIDs().contains(block)) return false;

        SpawnContext context = SpawnContextFactory.create(
                player,
                world,
                position,
                area,
                SpawnType.FISH,
                fishingRod
        );
        return !SpawnHandler.attemptSpawn(context).isEmpty();

    }

    private static BlockPos resolveWaterPosition (ServerWorld world, BlockPos position) {

        if (world.getFluidState(position).isIn(FluidTags.WATER)) {

            return position;

        }
        if (world.getFluidState(position.down()).isIn(FluidTags.WATER)) {

            return position.down();

        }
        return null;

    }

    private static Area resolveArea (ServerWorld world, BlockPos position) {

        List<Area> areas = AreaHandler.getSortedAreas(
                position.getX(),
                position.getY(),
                position.getZ(),
                world
        );
        return areas.isEmpty() ? null : areas.getFirst();

    }

}
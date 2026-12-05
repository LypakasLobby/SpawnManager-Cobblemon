package com.lypaka.spawnmanager.Trackers;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Spawners.SurfSpawner;
import net.minecraft.entity.Entity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SurfMovementTracker {

    private static final Map<UUID, MovementData> trackers = new HashMap<>();
    private record MovementData (ServerWorld world, BlockPos position, Area area) {}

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
        ServerWorld world = player.getServerWorld();
        BlockPos position = getWaterPosition(player);
        if (position == null) {

            reset(uuid);
            return;

        }
        Area area = AreaHandler.getLowestPriorityArea(player);
        if (area == null) {

            reset(uuid);
            return;

        }
        MovementData previous = trackers.put(uuid, new MovementData(world, position.toImmutable(), area));
        if (previous == null || previous.world() != world || !previous.area().equals(area)) {

            SpawnStepTracker.reset(uuid, SpawnType.SURF);
            return;

        }
        int x = Math.abs(position.getX() - previous.position().getX());
        int z = Math.abs(position.getZ() - previous.position().getZ());
        int steps = Math.max(x, z);
        if (steps == 0) return;
        if (steps > 4) {

            SpawnStepTracker.reset(uuid, SpawnType.SURF);
            return;

        }

        SurfSpawner.attemptSpawn(player, area, position, steps);

    }

    private static BlockPos getWaterPosition (ServerPlayerEntity player) {

        ServerWorld world = player.getServerWorld();
        Entity entity = player.hasVehicle() ? player.getVehicle() : player;
        BlockPos position = entity.getBlockPos();
        if (world.getFluidState(position).isIn(FluidTags.WATER)) {

            return position;

        }
        if (player.hasVehicle() && world.getFluidState(position.down()).isIn(FluidTags.WATER)) {

            return position.down();

        }
        return null;

    }

    public static void reset (UUID uuid) {

        trackers.remove(uuid);
        SpawnStepTracker.reset(uuid, SpawnType.SURF);

    }

    public static void clear () {

        trackers.clear();

    }

}
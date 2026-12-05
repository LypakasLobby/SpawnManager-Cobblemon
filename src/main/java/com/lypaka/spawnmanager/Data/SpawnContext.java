package com.lypaka.spawnmanager.Data;

import com.lypaka.areamanager.Areas.Area;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public record SpawnContext (
        ServerPlayerEntity player,
        ServerWorld world,
        BlockPos position,
        Area area,
        SpawnType type,
        String time,
        String weather,
        String location,
        String block,
        String season,
        String fishingRod
) {}
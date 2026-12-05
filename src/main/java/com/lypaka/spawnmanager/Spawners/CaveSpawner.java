package com.lypaka.spawnmanager.Spawners;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Data.SpawnType;
import net.minecraft.server.network.ServerPlayerEntity;

public class CaveSpawner {

    public static void attemptSpawn (ServerPlayerEntity player, Area area, int stepsTaken) {

        MovementSpawner.attemptSpawn(player, area, SpawnType.CAVE, stepsTaken);

    }

}

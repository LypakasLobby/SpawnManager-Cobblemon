package com.lypaka.spawnmanager.Listeners;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.lypakautils.API.PlayerLandMovementCallback;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Spawners.CaveSpawner;
import com.lypaka.spawnmanager.Spawners.GrassSpawner;
import com.lypaka.spawnmanager.Trackers.SpawnStepTracker;
import net.minecraft.server.network.ServerPlayerEntity;

public class MovementSpawnerListener implements PlayerLandMovementCallback {

    @Override
    public void onPlayerMove (ServerPlayerEntity player, int steps) {

        if (steps <= 0) return;
        if (player.isCreative() || player.isSpectator()) return;
        Area area = AreaHandler.getLowestPriorityArea(player);
        if (area == null) {

            SpawnStepTracker.reset(player.getUuid(), SpawnType.GRASS);
            SpawnStepTracker.reset(player.getUuid(), SpawnType.CAVE);
            return;

        }
        GrassSpawner.attemptSpawn(player, area, steps);
        CaveSpawner.attemptSpawn(player, area, steps);

    }

}

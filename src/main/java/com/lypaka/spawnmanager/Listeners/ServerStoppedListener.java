package com.lypaka.spawnmanager.Listeners;

import com.lypaka.spawnmanager.Handlers.AutoBattleHandler;
import com.lypaka.spawnmanager.Registries.SpawnTracker;
import com.lypaka.spawnmanager.Trackers.InteractionCooldownTracker;
import com.lypaka.spawnmanager.Trackers.NaturalSpawnTracker;
import com.lypaka.spawnmanager.Trackers.SpawnStepTracker;
import com.lypaka.spawnmanager.Trackers.SurfMovementTracker;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

public class ServerStoppedListener implements ServerLifecycleEvents.ServerStopped {

    @Override
    public void onServerStopped (MinecraftServer server) {

        InteractionCooldownTracker.clear();
        NaturalSpawnTracker.clear();
        SurfMovementTracker.clear();
        SpawnStepTracker.clear();
        SpawnTracker.clear();
        AutoBattleHandler.clear();

    }

}

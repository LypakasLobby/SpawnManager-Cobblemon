package com.lypaka.spawnmanager.Listeners;

import com.lypaka.spawnmanager.Handlers.AutoBattleHandler;
import com.lypaka.spawnmanager.Registries.SpawnTracker;
import com.lypaka.spawnmanager.Trackers.NaturalSpawnTracker;
import com.lypaka.spawnmanager.Trackers.SurfMovementTracker;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public class ServerTickListener implements ServerTickEvents.EndTick {

    private int ticks = 0;

    @Override
    public void onEndTick (MinecraftServer server) {

        AutoBattleHandler.tick(server);
        SurfMovementTracker.tick(server);
        this.ticks++;
        if (this.ticks % 20 == 0) {

            NaturalSpawnTracker.tick(server);

        }
        if (this.ticks < 100) return;
        this.ticks = 0;
        SpawnTracker.cleanup();

    }

}

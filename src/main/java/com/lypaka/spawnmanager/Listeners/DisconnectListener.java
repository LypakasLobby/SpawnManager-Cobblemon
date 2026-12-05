package com.lypaka.spawnmanager.Listeners;

import com.lypaka.spawnmanager.Trackers.InteractionCooldownTracker;
import com.lypaka.spawnmanager.Trackers.NaturalSpawnTracker;
import com.lypaka.spawnmanager.Trackers.SpawnStepTracker;
import com.lypaka.spawnmanager.Trackers.SurfMovementTracker;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;

public class DisconnectListener implements ServerPlayConnectionEvents.Disconnect {

    @Override
    public void onPlayDisconnect (ServerPlayNetworkHandler handler, MinecraftServer server) {

        InteractionCooldownTracker.reset(handler.player.getUuid());
        NaturalSpawnTracker.reset(handler.player.getUuid());
        SurfMovementTracker.reset(handler.player.getUuid());
        SpawnStepTracker.reset(handler.player.getUuid());

    }

}

package com.lypaka.spawnmanager.Listeners;

import com.lypaka.areamanager.API.FinishedLoadingCallback;
import com.lypaka.lypakautils.API.PlayerLandMovementCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

public class ServerStartedListener implements ServerLifecycleEvents.ServerStarted {

    @Override
    public void onServerStarted (MinecraftServer minecraftServer) {

        FinishedLoadingCallback.EVENT.invoker().onFinishedLoading();
        PlayerLandMovementCallback.EVENT.register(new MovementSpawnerListener());
        UseBlockCallback.EVENT.register(new HeadbuttSpawnerListener());
        BattleEndedListener.register();
        PokemonCapturedListener.register();
        CobblemonSpawnListener.register();
        if (FabricLoader.getInstance().isModLoaded("deskribe")) {

            RockSmashSpawnerListener.register();

        }

    }

}

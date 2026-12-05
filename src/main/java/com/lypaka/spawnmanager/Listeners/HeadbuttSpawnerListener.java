package com.lypaka.spawnmanager.Listeners;

import com.lypaka.deskribe.API.HeadbuttCallback;
import com.lypaka.spawnmanager.Spawners.HeadbuttSpawner;

public class HeadbuttSpawnerListener {

    public static void register () {

        HeadbuttCallback.EVENT.register((player, world, position, state, pokemon) -> {

            HeadbuttSpawner.attemptSpawn(player, world, position, state);

        });

    }

}

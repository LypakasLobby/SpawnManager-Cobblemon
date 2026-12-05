package com.lypaka.spawnmanager.Listeners;

import com.lypaka.deskribe.API.RockSmashCallback;
import com.lypaka.spawnmanager.Spawners.RockSmashSpawner;

public class RockSmashSpawnerListener {

    public static void register() {

        RockSmashCallback.EVENT.register((player, world, position, state, pokemon) -> {

            RockSmashSpawner.attemptSpawn(player, world, position, state);

        });

    }

}
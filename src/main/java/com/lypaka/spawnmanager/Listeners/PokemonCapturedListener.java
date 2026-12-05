package com.lypaka.spawnmanager.Listeners;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.lypaka.spawnmanager.Registries.SpawnTracker;
import kotlin.Unit;

public class PokemonCapturedListener {

    public static void register() {

        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, event -> {

            SpawnTracker.unregisterPokemon(event.getPokemon().getUuid());
            return Unit.INSTANCE;

        });

    }

}

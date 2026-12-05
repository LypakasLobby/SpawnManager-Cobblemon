package com.lypaka.spawnmanager.Listeners;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.TrackedSpawn;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.Registries.SpawnTracker;
import kotlin.Unit;

public class BattleEndedListener {

    public static void register() {

        CobblemonEvents.BATTLE_ENDED.subscribe(Priority.NORMAL, event -> {

            if (!event.isPvW()) return Unit.INSTANCE;
            for (BattleActor actor : event.getBattle().getActors()) {

                for (BattlePokemon pokemon : actor.getPokemonList()) {

                    PokemonEntity entity = pokemon.getEntity();
                    if (entity == null) continue;
                    TrackedSpawn tracked = SpawnTracker.get(entity.getUuid());
                    if (tracked == null) continue;
                    if (event.getWasCapture()) {

                        continue;

                    }
                    SpawnerData spawner = SpawnRegistry.get(tracked.area(), tracked.type());
                    if (spawner == null) continue;
                    if (!spawner.settings().despawnAfterBattle()) continue;
                    SpawnTracker.unregister(entity.getUuid());
                    if (!entity.isRemoved()) {

                        entity.discard();

                    }

                }

            }
            return Unit.INSTANCE;

        });

    }

}

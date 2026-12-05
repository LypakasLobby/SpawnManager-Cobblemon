package com.lypaka.spawnmanager.Listeners;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import kotlin.Unit;
import net.minecraft.entity.Entity;

public class CobblemonSpawnListener {

    public static void register() {

        CobblemonEvents.ENTITY_SPAWN.subscribe(Priority.NORMAL, event -> {

            Entity entity = event.getEntity();
            if (!(entity instanceof PokemonEntity)) return Unit.INSTANCE;
            var position = event.getSpawnablePosition().getPosition();
            Area area = AreaHandler.getLowestPriorityArea(position.getX(), position.getY(), position.getZ(), entity.getEntityWorld());
            if (area == null) return Unit.INSTANCE;
            for (SpawnType type : SpawnType.values()) {

                SpawnerData spawner = SpawnRegistry.get(area, type);
                if (spawner == null) continue;
                if (spawner.settings().preventCobblemonSpawns()) {

                    event.cancel();
                    return Unit.INSTANCE;

                }

            }
            return Unit.INSTANCE;

        });

    }

}

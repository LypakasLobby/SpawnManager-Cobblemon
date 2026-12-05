package com.lypaka.spawnmanager.Handlers;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Abilities.ExternalAbilityHandler;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Factories.PokemonEntityFactory;
import com.lypaka.spawnmanager.Factories.PokemonFactory;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.Filters.SpawnConditionFilter;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.Registries.SpawnTracker;
import com.lypaka.spawnmanager.Resolvers.SpawnPositionResolver;
import com.lypaka.spawnmanager.Selectors.WeightedSpawnSelector;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SpawnHandler {

    private static final int MAX_PLACEMENT_ATTEMPTS = 3;

    public static List<PokemonEntity> attemptSpawn (SpawnContext context) {

        SpawnerData spawner = SpawnRegistry.get(context.area(), context.type());
        if (spawner == null) return List.of();
        SpawnerSettings settings = spawner.settings();
        if (settings.autoBattle() && !AutoBattleHandler.canBattle(context.player())) return List.of();
        int available = getAvailableSpawns(context, settings);
        if (available <= 0) return List.of();
        Pokemon lead = ExternalAbilityHandler.getLeadPokemon(context.player());
        ExternalAbility ability = ExternalAbilityHandler.getAbility(lead);
        double chance = ability.modifyEncounterChance(context, lead, settings.spawnAttemptChance());
        if (ThreadLocalRandom.current().nextDouble() >= chance) return List.of();
        List<SpawnData> eligible = SpawnConditionFilter.filter(spawner.spawns().values(), context);
        if (eligible.isEmpty()) return List.of();
        eligible = ability.modifySpawnPool(context, lead, eligible);
        SpawnData selected = WeightedSpawnSelector.select(eligible);
        if (selected == null) return List.of();
        int amount = settings.autoBattle() ? 1 : Math.min(selected.groupSize(), available);
        List<PokemonEntity> spawned = new ArrayList<>();
        for (int i = 0; i < amount; i++) {

            Pokemon pokemon = PokemonFactory.create(selected, settings, lead, ability);
            if (!ability.allowSpawn(lead, pokemon)) continue;
            PokemonEntity entity = spawnPokemon(pokemon, selected, context, settings);
            if (entity != null) spawned.add(entity);

        }
        return spawned;

    }

    private static PokemonEntity spawnPokemon (Pokemon pokemon, SpawnData data, SpawnContext context, SpawnerSettings settings) {

        for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {

            BlockPos position;
            if (settings.autoBattle()) {

                position = context.player().getBlockPos();

            } else {

                position = SpawnPositionResolver.resolve(context, settings, candidate -> {

                    Area candidateArea = AreaHandler.getLowestPriorityArea(candidate.getX(), candidate.getY(), candidate.getZ(), context.world());
                    if (candidateArea != context.area()) return false;
                    SpawnContext candidateContext = createContext(context, candidate);
                    return SpawnConditionFilter.matches(data, candidateContext);

                });

            }
            if (position == null) return null;
            SpawnContext spawnContext = createContext(context, position);
            PokemonEntity entity = PokemonEntityFactory.create(pokemon, spawnContext, settings);
            if (entity == null) {

                if (settings.autoBattle()) return null;
                continue;

            }
            if (spawnContext.world().spawnEntity(entity)) {

                SpawnTracker.register(entity, spawnContext);
                if (settings.autoBattle()) {

                    AutoBattleHandler.scheduleBattle(context.player(), entity);

                }
                SpawnMessageHandler.send(entity, spawnContext, settings);
                return entity;

            }
            if (settings.autoBattle()) return null;

        }
        return null;

    }

    private static SpawnContext createContext (SpawnContext context, BlockPos position) {

        return SpawnContextFactory.create(
                context.player(),
                context.world(),
                position,
                context.area(),
                context.type(),
                context.fishingRod()
        );

    }

    private static int getAvailableSpawns (SpawnContext context, SpawnerSettings settings) {

        int current;
        if (context.player() != null) {

            current = SpawnTracker.count(context.player().getUuid(), context.area(), context.type());

        } else {

            current = SpawnTracker.count(context.area(), context.type());

        }
        return Math.max(0, settings.spawnLimit() - current);

    }

    private static boolean rollChance (double chance) {

        if (chance <= 0.0) return false;
        if (chance >= 1.0) return true;
        return ThreadLocalRandom.current().nextDouble() < chance;

    }

}

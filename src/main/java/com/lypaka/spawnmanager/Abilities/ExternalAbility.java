package com.lypaka.spawnmanager.Abilities;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnData;

import java.util.List;

public interface ExternalAbility {

    default double modifyEncounterChance (SpawnContext context, Pokemon lead, double chance) {

        return chance;

    }

    default List<SpawnData> modifySpawnPool (SpawnContext context, Pokemon lead, List<SpawnData> spawns) {

        return spawns;

    }

    default int modifyLevel (Pokemon lead, SpawnData data, int level) {

        return level;

    }

    default boolean allowSpawn (Pokemon lead, Pokemon wild) {

        return true;

    }

    default void modifyPokemon (Pokemon lead, Pokemon wild) {

    }

    default double modifyHeldItemChance (double chance) {

        return chance;

    }

    default double getSelectionChance (SpawnData data, List<SpawnData> eligible) {

        double totalWeight = eligible.stream().mapToDouble(SpawnData::weight).sum();
        if (totalWeight <= 0 || !Double.isFinite(totalWeight)) return 0.0;

        return data.weight() / totalWeight;

    }

    default double getAcceptanceChance (Pokemon lead, SpawnData data) {

        return 1.0;

    }

}
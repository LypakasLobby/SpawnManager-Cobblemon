package com.lypaka.spawnmanager.Abilities;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnData;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class TypeAttractionAbility implements ExternalAbility {

    private final ElementalType type;
    private static final double ATTRACTION_CHANCE = 0.5;

    protected TypeAttractionAbility (ElementalType type) {

        this.type = type;

    }

    @Override
    public List<SpawnData> modifySpawnPool (SpawnContext context, Pokemon lead, List<SpawnData> spawns) {

        if (ThreadLocalRandom.current().nextDouble() >= ATTRACTION_CHANCE) return spawns;
        List<SpawnData> matching = spawns.stream().filter(this::matchesType).toList();
        return matching.isEmpty() ? spawns : matching;

    }

    @Override
    public double getSelectionChance (SpawnData data, List<SpawnData> eligible) {

        double baseChance = ExternalAbility.super.getSelectionChance(data, eligible);
        double matchingWeight = eligible.stream().filter(this::matchesType).mapToDouble(SpawnData::weight).sum();
        if (matchingWeight <= 0 || !Double.isFinite(matchingWeight)) return baseChance;
        double chance = baseChance * (1.0 - ATTRACTION_CHANCE);
        if (matchesType(data)) {

            chance += (data.weight() / matchingWeight) * ATTRACTION_CHANCE;

        }
        return chance;

    }

    private boolean matchesType (SpawnData data) {

        Species species = PokemonSpecies.getByName(data.species());
        if (species == null) return false;
        FormData form = species.getStandardForm();
        if (!data.form().equalsIgnoreCase("default")) {

            form = species.getForms().stream()
                    .filter(entry -> entry.getName().equalsIgnoreCase(data.form())
                            || entry.formOnlyShowdownId().equalsIgnoreCase(data.form()))
                    .findFirst()
                    .orElse(form);

        }

        return form.getPrimaryType().equals(this.type) || this.type.equals(form.getSecondaryType());

    }

}

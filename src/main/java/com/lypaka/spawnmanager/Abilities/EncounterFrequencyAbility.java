package com.lypaka.spawnmanager.Abilities;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Data.SpawnContext;

public abstract class EncounterFrequencyAbility implements ExternalAbility {

    private final double multiplier;

    protected EncounterFrequencyAbility (double multiplier) {

        this.multiplier = multiplier;

    }

    @Override
    public double modifyEncounterChance (SpawnContext context, Pokemon lead, double chance) {

        return Math.max(0.0, Math.min(1.0, chance * this.multiplier));

    }

}

package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.EncounterFrequencyAbility;
import com.lypaka.spawnmanager.Data.SpawnContext;

public class SandVeil extends EncounterFrequencyAbility {

    public SandVeil () {

        super(0.5);

    }

    @Override
    public double modifyEncounterChance (SpawnContext context, Pokemon lead, double chance) {

        if (!context.weather().equalsIgnoreCase("sandstorm")) return chance;

        return super.modifyEncounterChance(context, lead, chance);

    }

}

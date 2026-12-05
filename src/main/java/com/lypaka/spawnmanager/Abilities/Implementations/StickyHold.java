package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.EncounterFrequencyAbility;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;

public class StickyHold extends EncounterFrequencyAbility {

    public StickyHold () {

        super(2.0);

    }

    @Override
    public double modifyEncounterChance (SpawnContext context, Pokemon lead, double chance) {

        if (context.type() != SpawnType.FISH) return chance;

        return super.modifyEncounterChance(context, lead, chance);

    }

}

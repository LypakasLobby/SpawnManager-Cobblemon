package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;

public class Synchronize implements ExternalAbility {

    @Override
    public void modifyPokemon (Pokemon lead, Pokemon wild) {

        if (lead == null || wild == null) return;
        wild.setNature(lead.getNature());

    }

}

package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;

import java.util.concurrent.ThreadLocalRandom;

public class CuteCharm implements ExternalAbility {

    @Override
    public void modifyPokemon (Pokemon lead, Pokemon wild) {

        if (lead.getGender() == Gender.GENDERLESS) return;
        if (wild.getGender() == Gender.GENDERLESS) return;
        float maleRatio = wild.getForm().getMaleRatio();
        if (maleRatio <= 0 || maleRatio >= 1) return;
        if (ThreadLocalRandom.current().nextDouble() >= 0.6667) return;
        Gender opposite = lead.getGender() == Gender.MALE ? Gender.FEMALE : Gender.MALE;
        wild.setGender(opposite);

    }

}

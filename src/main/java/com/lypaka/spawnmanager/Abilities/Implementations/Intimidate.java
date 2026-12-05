package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Data.SpawnData;

import java.util.concurrent.ThreadLocalRandom;

public class Intimidate implements ExternalAbility {

    private static final int LEVEL_DIFFERENCE = 5;
    private static final double REJECTION_CHANCE = 0.5;

    @Override
    public boolean allowSpawn (Pokemon lead, Pokemon wild) {

        if (lead == null) return true;
        int difference = lead.getLevel() - wild.getLevel();
        if (difference < LEVEL_DIFFERENCE) return true;
        return ThreadLocalRandom.current().nextDouble() >= REJECTION_CHANCE;

    }

    @Override
    public double getAcceptanceChance (Pokemon lead, SpawnData data) {

        if (lead == null || data.levels().isEmpty()) return 1.0;
        long affectedLevels = data.levels().stream().filter(level -> lead.getLevel() - level >= LEVEL_DIFFERENCE).count();
        double affectedChance = (double) affectedLevels / data.levels().size();
        return 1.0 - (affectedChance * REJECTION_CHANCE);

    }

}
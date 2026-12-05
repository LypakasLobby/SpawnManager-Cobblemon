package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Data.SpawnData;

import java.util.concurrent.ThreadLocalRandom;

public class Hustle implements ExternalAbility {

    @Override
    public int modifyLevel (Pokemon lead, SpawnData data, int level) {

        if (!ThreadLocalRandom.current().nextBoolean()) return level;
        return data.levels().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(level);

    }

}

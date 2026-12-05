package com.lypaka.spawnmanager.Abilities.Implementations;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.EncounterFrequencyAbility;
import com.lypaka.spawnmanager.Data.SpawnContext;
import net.minecraft.world.biome.Biome;

public class SnowCloak extends EncounterFrequencyAbility {

    public SnowCloak () {

        super(0.5);

    }

    @Override
    public double modifyEncounterChance (SpawnContext context, Pokemon lead, double chance) {

        String weather = context.weather();
        if (weather.equalsIgnoreCase("snow")) {

            return super.modifyEncounterChance(context, lead, chance);

        }
        if (!weather.equalsIgnoreCase("rain") && !weather.equalsIgnoreCase("thunder")) return chance;
        Biome biome = context.world().getBiome(context.position()).value();
        if (biome.getPrecipitation(context.position()) != Biome.Precipitation.SNOW) return chance;
        return super.modifyEncounterChance(context, lead, chance);

    }

}

package com.lypaka.spawnmanager.Factories;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Abilities.ExternalAbilityHandler;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Resolvers.HeldItemResolver;
import com.lypaka.spawnmanager.SpawnManager;
import net.minecraft.item.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class PokemonFactory {

    public static Pokemon create (SpawnData data, SpawnerSettings settings) {

        return create(data, settings, null, ExternalAbilityHandler.getAbility(null));

    }

    public static Pokemon create (SpawnData data, SpawnerSettings settings, Pokemon lead, ExternalAbility ability) {

        ThreadLocalRandom random = ThreadLocalRandom.current();
        int level = data.levels().get(random.nextInt(data.levels().size()));
        level = ability.modifyLevel(lead, data, level);
        PokemonProperties properties = PokemonProperties.Companion.parse(data.species());
        properties.setLevel(level);
        properties.setShiny(random.nextDouble() < getShinyChance(settings));
        if (!data.form().equalsIgnoreCase("default")) {

            properties.setForm(data.form());

        }
        Pokemon pokemon = properties.create();
        if (!data.form().equalsIgnoreCase("default")) {

            FormData form = pokemon.getSpecies().getForms().stream()
                    .filter(entry -> entry.getName().equalsIgnoreCase(data.form())
                            || entry.formOnlyShowdownId().equalsIgnoreCase(data.form()))
                    .findFirst()
                    .orElse(null);

            if (form != null) {

                Set<String> aspects = new HashSet<>(pokemon.getForcedAspects());
                aspects.addAll(form.getAspects());
                pokemon.setForcedAspects(aspects);

            } else {

                SpawnManager.logger.warn("Invalid form '" + data.form() + "' for Pokemon '" + data.species() + "'!");

            }

        }
        ability.modifyPokemon(lead, pokemon);
        ItemStack heldItem = HeldItemResolver.resolve(pokemon, ability);
        if (!heldItem.isEmpty()) {

            pokemon.setHeldItem$common(heldItem);

        }
        return pokemon;

    }

    private static double getShinyChance (SpawnerSettings settings) {

        if (settings.shinyChance() == -1.0) {

            return 1.0 / Cobblemon.INSTANCE.getConfig().getShinyRate();

        }

        return settings.shinyChance();

    }

}

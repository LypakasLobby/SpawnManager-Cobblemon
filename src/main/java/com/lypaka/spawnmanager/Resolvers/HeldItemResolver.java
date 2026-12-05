package com.lypaka.spawnmanager.Resolvers;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.Data.HeldItemData;
import com.lypaka.spawnmanager.SpawnManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleUnaryOperator;

public class HeldItemResolver {

    public static ItemStack resolve (Pokemon pokemon) {

        return resolve(pokemon, 1.0);

    }

    public static ItemStack resolve (Pokemon pokemon, double chanceModifier) {

        return resolve(pokemon, chance -> chance * chanceModifier);

    }

    public static ItemStack resolve (Pokemon pokemon, ExternalAbility ability) {

        return resolve(pokemon, ability::modifyHeldItemChance);

    }

    private static ItemStack resolve (Pokemon pokemon, DoubleUnaryOperator modifier) {

        Map<Item, Double> chances = getChances(pokemon, modifier);
        if (chances.isEmpty()) return ItemStack.EMPTY;
        double roll = ThreadLocalRandom.current().nextDouble();
        double cumulative = 0.0;
        for (Map.Entry<Item, Double> entry : chances.entrySet()) {

            cumulative += entry.getValue();
            if (roll < cumulative) {

                return new ItemStack(entry.getKey());

            }

        }
        return ItemStack.EMPTY;

    }

    public static Map<Item, Double> getChances (Pokemon pokemon) {

        return getChances(pokemon, chance -> chance);

    }

    public static Map<Item, Double> getChances (Pokemon pokemon, ExternalAbility ability) {

        return getChances(pokemon, ability::modifyHeldItemChance);

    }

    private static Map<Item, Double> getChances (Pokemon pokemon, DoubleUnaryOperator modifier) {

        List<HeldItemData> entries = getEntries(pokemon);
        Map<Item, Double> chances = new LinkedHashMap<>();
        double previousChance = 0.0;
        for (HeldItemData entry : entries) {

            double chance = modifier.applyAsDouble(entry.chance());
            if (!Double.isFinite(chance)) continue;
            chance = Math.max(0.0, Math.min(1.0, chance));
            if (chance <= previousChance) continue;
            List<Item> items = resolveItems(entry.items());
            if (items.isEmpty()) continue;
            double tierChance = chance - previousChance;
            double itemChance = tierChance / items.size();
            for (Item item : items) {

                chances.merge(item, itemChance, Double::sum);

            }
            previousChance = chance;

        }

        return chances;

    }

    public static List<HeldItemData> getEntries (Pokemon pokemon) {

        String species = pokemon.getSpecies().getName().toLowerCase(Locale.ROOT);
        if (pokemon.getForm() != pokemon.getSpecies().getStandardForm()) {

            String form = pokemon.getForm().getName().toLowerCase(Locale.ROOT);
            List<HeldItemData> entries = ConfigGetters.getHeldItems(species + "-" + form);
            if (!entries.isEmpty()) return entries;
            String formID = pokemon.getForm().formOnlyShowdownId().toLowerCase(Locale.ROOT);
            entries = ConfigGetters.getHeldItems(species + "-" + formID);
            if (!entries.isEmpty()) return entries;

        }
        return ConfigGetters.getHeldItems(species);

    }

    private static List<Item> resolveItems (List<String> ids) {

        List<Item> items = new ArrayList<>();
        for (String id : ids) {

            Identifier identifier = Identifier.tryParse(id);
            if (identifier == null || !Registries.ITEM.containsId(identifier)) {

                SpawnManager.logger.warn("Invalid held item ID: {}", id);
                continue;

            }
            Item item = Registries.ITEM.get(identifier);
            if (item == Items.AIR) continue;
            items.add(item);

        }
        return items;

    }

}
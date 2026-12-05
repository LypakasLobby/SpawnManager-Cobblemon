package com.lypaka.spawnmanager.GUIs.Builders;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.item.PokemonItem;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.Data.SpawnConditions;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.GUIs.CommonButtons;
import com.lypaka.spawnmanager.GUIs.Data.MenuData;
import com.lypaka.spawnmanager.GUIs.Data.SpawnMenuEntry;
import com.lypaka.spawnmanager.Resolvers.HeldItemResolver;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class SpawnItemBuilder {

    public static ItemStack build (SpawnMenuEntry entry, String menu) {

        SpawnData data = entry.data();
        MenuData menuData = ConfigGetters.getMenu(menu);
        Pokemon pokemon = createPokemon(data);
        ItemStack stack = PokemonItem.from(pokemon);
        Map<String, String> placeholders = getPlaceholders(entry, pokemon);
        CommonButtons.applyFormatting(stack, menuData.formatName(), menuData.formatLore(), placeholders);
        return stack;

    }

    private static Pokemon createPokemon (SpawnData data) {

        PokemonProperties properties = PokemonProperties.Companion.parse(data.species());
        properties.setShiny(false);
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

            }

        }
        return pokemon;

    }

    private static Map<String, String> getPlaceholders (SpawnMenuEntry entry, Pokemon pokemon) {

        SpawnData data = entry.data();
        SpawnConditions conditions = data.conditions();
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("%pokemonName%", pokemon.getSpecies().getName());
        placeholders.put("%form%", pokemon.getForm().getName());
        placeholders.put("%levels%", formatLevels(data.levels()));
        placeholders.put("%area%", entry.area().getDisplayName());
        placeholders.put("%spawner%", formatSpawner(entry));
        placeholders.put("%time%", formatConditions(conditions.times()));
        placeholders.put("%weather%", formatConditions(conditions.weathers()));
        placeholders.put("%location%", formatConditions(conditions.locations()));
        placeholders.put("%blocks%", formatConditions(conditions.blocks()));
        placeholders.put("%weight%", String.valueOf(data.weight()));
        placeholders.put("%groupSize%", String.valueOf(data.groupSize()));
        placeholders.put("%spawnChance%", formatChance(entry.selectionChance()));
        placeholders.put("%encounterChance%", formatChance(entry.encounterChance()));
        placeholders.put("%acceptanceChance%", formatChance(entry.acceptanceChance()));
        placeholders.put("%effectiveChance%", formatChance(entry.effectiveChance()));
        placeholders.put("%externalAbility%", formatAbility(entry));
        placeholders.put("%heldItems%", formatHeldItems(entry, pokemon));
        return placeholders;

    }

    private static String formatLevels (List<Integer> levels) {

        List<Integer> sorted = levels.stream().distinct().sorted().toList();
        List<String> ranges = new ArrayList<>();
        int index = 0;
        while (index < sorted.size()) {

            int start = sorted.get(index);
            int end = start;
            while (index + 1 < sorted.size() && sorted.get(index + 1) == end + 1) {

                index++;
                end = sorted.get(index);

            }
            ranges.add(start == end ? String.valueOf(start) : start + "-" + end);
            index++;

        }
        return String.join(", ", ranges);

    }

    private static String formatConditions (List<String> values) {

        if (values == null || values.isEmpty()) return "Any";
        if (values.stream().anyMatch(value -> value.equalsIgnoreCase("any"))) return "Any";
        return String.join(", ", values);

    }

    private static String formatSpawner (SpawnMenuEntry entry) {

        String name = entry.type().name().toLowerCase(Locale.ROOT);
        return Arrays.stream(name.split("_")).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1)).collect(Collectors.joining(" ")) + " Spawner";

    }

    private static String formatChance (double chance) {

        if (chance < 0 || !Double.isFinite(chance)) return "N/A";
        if (chance > 0 && chance < 0.0001) return "<0.01%";
        return String.format(Locale.ROOT, "%.2f%%", chance * 100);

    }

    private static String formatAbility (SpawnMenuEntry entry) {

        if (entry.abilityName().isEmpty()) return "&7None";
        return "&b" + entry.abilityName();

    }

    private static String formatHeldItems (SpawnMenuEntry entry, Pokemon pokemon) {

        Map<Item, Double> chances = HeldItemResolver.getChances(pokemon, entry.ability());
        if (chances.isEmpty()) return "&cNone";
        List<String> lines = new ArrayList<>();
        for (Map.Entry<Item, Double> itemEntry : chances.entrySet()) {

            ItemStack stack = new ItemStack(itemEntry.getKey());
            String name = stack.getName().getString();
            lines.add("&7- &f" + name + " &7(" + formatChance(itemEntry.getValue()) + ")");

        }
        return String.join("\n", lines);

    }

}

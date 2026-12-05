package com.lypaka.spawnmanager.Commands;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Regions.Region;
import com.lypaka.areamanager.Regions.RegionHandler;
import com.lypaka.spawnmanager.Commands.Arguments.CommandArgumentResolver;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.ServerCommandSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class CommandSuggestions {

    public static CompletableFuture<Suggestions> suggestRegions (CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {

        return CommandSource.suggestMatching(RegionHandler.regionMap.keySet(), builder);

    }

    public static CompletableFuture<Suggestions> suggestAreas (CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {

        String regionName = CommandArgumentResolver.getRegionName(context);
        Region region = RegionHandler.regionMap.get(regionName);
        if (region == null) return builder.buildFuture();
        return CommandSource.suggestMatching(region.getAreas().stream().map(Area::getName).sorted().toList(), builder);

    }

    public static CompletableFuture<Suggestions> suggestTypes (CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {

        Area area = CommandArgumentResolver.getArea(context);
        if (area == null) return builder.buildFuture();
        return CommandSource.suggestMatching(
                Arrays.stream(SpawnType.values())
                        .filter(type -> SpawnRegistry.hasSpawner(area, type))
                        .map(type -> type.name().toLowerCase(Locale.ROOT).replace("_", "-"))
                        .toList(),
                builder
        );

    }

    public static CompletableFuture<Suggestions> suggestFiles (CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {

        Area area = CommandArgumentResolver.getArea(context);
        SpawnType type = CommandArgumentResolver.getType(context);
        if (area == null || type == null) return builder.buildFuture();
        return CommandSource.suggestMatching(SpawnRegistry.getSpawnFiles(area, type), builder);

    }

    public static CompletableFuture<Suggestions> suggestSpecies (CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {

        return CommandSource.suggestMatching(PokemonSpecies.getSpecies().stream().map(Species::getName).sorted().toList(), builder);

    }

    public static CompletableFuture<Suggestions> suggestForms (CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) {

        String name = StringArgumentType.getString(context, "pokemon");
        Species species = PokemonSpecies.getSpecies().stream()
                .filter(entry -> entry.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
        if (species == null) return builder.buildFuture();
        List<String> forms = new ArrayList<>();
        forms.add("default");
        species.getForms().forEach(form -> {

            forms.add(form.getName());

        });
        return CommandSource.suggestMatching(forms.stream().distinct().toList(), builder);

    }

}

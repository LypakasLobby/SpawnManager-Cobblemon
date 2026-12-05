package com.lypaka.spawnmanager.Commands;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Commands.Arguments.LevelArgumentParser;
import com.lypaka.spawnmanager.Config.AreaConfigLoader;
import com.lypaka.spawnmanager.Config.SpawnDataLoader;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.SpawnManager;
import net.minecraft.server.command.ServerCommandSource;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class AddSpawnCommand {

    public static int add (ServerCommandSource source, String regionName, Area area, SpawnType type, String speciesName, String form, String levelArgument, double weight) {

        return add(source, regionName, area, type, speciesName, form, levelArgument, weight, null);

    }

    public static int add (ServerCommandSource source, String regionName, Area area, SpawnType type, String speciesName, String form, String levelArgument, double weight, String customFilename) {

        Species species = PokemonSpecies.getByName(speciesName.toLowerCase(Locale.ROOT));

        if (species == null) {

            source.sendError(FancyTextHandler.getFormattedText("&cInvalid Pokemon species: " + speciesName));
            return 0;

        }
        if (!SpawnRegistry.hasSpawner(area, type)) {

            source.sendError(FancyTextHandler.getFormattedText("&cThis area does not have that spawner registered!"));
            return 0;

        }
        Path directory = AreaConfigLoader.getDirectory(regionName, area);
        try {

            List<Integer> levels = LevelArgumentParser.parse(levelArgument);
            String filename;

            if (customFilename != null) {

                filename = customFilename;

            } else {

                filename = species.getName().toLowerCase(Locale.ROOT);
                if (!form.equalsIgnoreCase("default")) {

                    filename += "_" + form.toLowerCase(Locale.ROOT);

                }

            }
            filename = SpawnDataLoader.normalizeFilename(filename);
            SpawnData data = SpawnDataLoader.createFile(
                    directory,
                    type,
                    filename,
                    species.getName(),
                    form,
                    levels,
                    weight
            );
            if (!SpawnRegistry.registerSpawn(area, type, filename, data)) {

                source.sendError(FancyTextHandler.getFormattedText("&cFailed to register spawn!"));
                return 0;

            }
            String savedFilename = filename;
            source.sendFeedback(() -> FancyTextHandler.getFormattedText(
                    "&aSuccessfully added " + species.getName() +
                            " (" + form + ") to " + area.getName() + "'s " +
                            type.name().toLowerCase(Locale.ROOT) + " spawns!" +
                            " &7(" + savedFilename + ")"
            ), false);
            return 1;

        } catch (Exception e) {

            source.sendError(FancyTextHandler.getFormattedText("&cFailed to add spawn: " + e.getMessage()));
            SpawnManager.logger.error("Failed to add spawn", e);
            return 0;

        }

    }

}

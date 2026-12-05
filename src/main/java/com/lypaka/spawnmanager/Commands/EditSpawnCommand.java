package com.lypaka.spawnmanager.Commands;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Config.AreaConfigLoader;
import com.lypaka.spawnmanager.Config.SpawnDataLoader;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.SpawnManager;
import net.minecraft.server.command.ServerCommandSource;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EditSpawnCommand {

    private static final Pattern EDIT_PATTERN = Pattern.compile(
            "\\s*([a-zA-Z][a-zA-Z0-9-]*)\\s*=\\s*(?:\"([^\"]*)\"|([^\\s\"]+))(?=\\s|$)"
    );

    public static int edit (ServerCommandSource source, String regionName, Area area, SpawnType type, String filename, String arguments) {

        if (!SpawnRegistry.hasSpawner(area, type)) {

            source.sendError(FancyTextHandler.getFormattedText("&cThis area does not have that spawner registered!"));
            return 0;

        }
        Path directory = AreaConfigLoader.getDirectory(regionName, area);
        try {

            filename = SpawnDataLoader.normalizeFilename(filename);
            Map<String, String> edits = parseEdits(arguments);
            SpawnData data = SpawnDataLoader.editFile(directory, type, filename, edits);

            if (!SpawnRegistry.registerSpawn(area, type, filename, data)) {

                source.sendError(FancyTextHandler.getFormattedText("&cSpawn file was saved, but failed to update the spawn registry!"));
                return 0;

            }
            String message = "&aSuccessfully edited " + filename + " in " + area.getName() + "'s " + type.name().toLowerCase(Locale.ROOT) + " spawns!";
            source.sendFeedback(() -> FancyTextHandler.getFormattedText(message), false);

            for (Map.Entry<String, String> entry : edits.entrySet()) {

                String propertyMessage = "&7 - &e" + entry.getKey() + "&7: &f" + entry.getValue();
                source.sendFeedback(() -> FancyTextHandler.getFormattedText(propertyMessage), false);

            }
            return 1;

        } catch (Exception e) {

            source.sendError(FancyTextHandler.getFormattedText("&cFailed to edit spawn: " + e.getMessage()));
            SpawnManager.logger.error("Failed to edit spawn file", e);
            return 0;

        }

    }

    private static Map<String, String> parseEdits (String arguments) {

        arguments = arguments.trim();
        Map<String, String> edits = new LinkedHashMap<>();
        Matcher matcher = EDIT_PATTERN.matcher(arguments);
        int position = 0;

        while (matcher.find()) {

            if (matcher.start() != position) {

                throw new IllegalArgumentException("Invalid property assignment near: " + arguments.substring(position).trim());

            }
            String property = matcher.group(1).toLowerCase(Locale.ROOT);
            String value = matcher.group(2) != null ? matcher.group(2) : matcher.group(3);

            if (property.equals("fishing-rod")) {

                property = "fishing-rods";

            }
            if (edits.containsKey(property)) {

                throw new IllegalArgumentException("Duplicate property: " + property);

            }
            if (value.isBlank()) {

                throw new IllegalArgumentException("No value provided for " + property + "!");

            }
            edits.put(property, value);
            position = matcher.end();

        }
        if (position != arguments.length()) {

            throw new IllegalArgumentException("Invalid property assignment near: " + arguments.substring(position).trim());

        }
        if (edits.isEmpty()) {

            throw new IllegalArgumentException("No spawn properties were provided!");

        }
        return edits;

    }

}
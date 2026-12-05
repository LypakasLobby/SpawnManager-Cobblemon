package com.lypaka.spawnmanager.Config;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.lypaka.lypakautils.ConfigurationLoaders.ComplexConfigManager;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.shadow.google.common.reflect.TypeToken;
import com.lypaka.spawnmanager.Commands.Arguments.LevelArgumentParser;
import com.lypaka.spawnmanager.Data.SpawnConditions;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.SpawnManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public class SpawnDataLoader {

    public static Map<String, SpawnData> load (Path directory, SpawnType type) throws IOException, ObjectMappingException {

        Path spawnDirectory = directory.resolve(type.getDirectory());
        Files.createDirectories(spawnDirectory);
        List<String> files;
        try (Stream<Path> stream = Files.list(spawnDirectory)) {

            files = stream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".conf"))
                    .sorted()
                    .toList();

        }
        Map<String, SpawnData> spawns = new LinkedHashMap<>();
        if (files.isEmpty()) return spawns;
        ComplexConfigManager ccm = new ComplexConfigManager(
                new ArrayList<>(files),
                type.getDirectory(),
                "spawnTemplate.conf",
                directory,
                SpawnManager.class,
                SpawnManager.MOD_NAME,
                SpawnManager.MOD_ID,
                SpawnManager.logger
        );
        ccm.init();
        for (int i = 0; i < files.size(); i++) {

            SpawnData data = parse(ccm, i);
            spawns.put(files.get(i), data);

        }
        return spawns;

    }

    public static SpawnData loadFile (Path directory, SpawnType type, String filename) throws IOException, ObjectMappingException {

        filename = normalizeFilename(filename);
        Path file = directory.resolve(type.getDirectory()).resolve(filename);
        if (!Files.isRegularFile(file)) {

            throw new IOException("Spawn file does not exist: " + filename);

        }
        ComplexConfigManager ccm = new ComplexConfigManager(
                new ArrayList<>(List.of(filename)),
                type.getDirectory(),
                "spawnTemplate.conf",
                directory,
                SpawnManager.class,
                SpawnManager.MOD_NAME,
                SpawnManager.MOD_ID,
                SpawnManager.logger
        );
        ccm.init();
        return parse(ccm, 0);

    }

    public static String normalizeFilename (String filename) {

        if (!filename.matches("[a-zA-Z0-9_-]+(\\.conf)?")) {

            throw new IllegalArgumentException("Invalid spawn filename: " + filename);

        }
        if (!filename.endsWith(".conf")) {

            filename += ".conf";

        }
        return filename;

    }

    private static SpawnData parse (ComplexConfigManager ccm, int index) throws ObjectMappingException {

        String species = ccm.getConfigNode(index, "Species").getString();
        String form = ccm.getConfigNode(index, "Form").getString("default");
        List<Integer> levels = ccm.getConfigNode(index, "Levels").getList(TypeToken.of(Integer.class));
        double weight = ccm.getConfigNode(index, "Weight").getDouble(100.0);
        int groupSize = ccm.getConfigNode(index, "Group-Size").getInt(1);
        SpawnConditions conditions = new SpawnConditions(
                getCondition(ccm, index, "Time"),
                getCondition(ccm, index, "Weather"),
                getCondition(ccm, index, "Location"),
                getCondition(ccm, index, "Blocks"),
                getCondition(ccm, index, "Season"),
                getCondition(ccm, index, "Fishing-Rods")
        );
        return new SpawnData(species, form, levels, weight, groupSize, conditions);

    }

    private static List<String> getCondition (ComplexConfigManager ccm, int index, String key) throws ObjectMappingException {

        if (ccm.getConfigNode(index, "Conditions", key).isVirtual()) {

            return List.of("any");

        }
        List<String> values = ccm.getConfigNode(index, "Conditions", key).getList(TypeToken.of(String.class));
        return values == null || values.isEmpty() ? List.of("any") : values;

    }

    public static SpawnData createFile (Path directory, SpawnType type, String filename, String species, String form, List<Integer> levels, double weight) throws IOException, ObjectMappingException {

        filename = normalizeFilename(filename);
        if (!Double.isFinite(weight) || weight < 0) {

            throw new IllegalArgumentException("Invalid spawn weight!");

        }
        Path spawnDirectory = directory.resolve(type.getDirectory());
        Files.createDirectories(spawnDirectory);
        Path file = spawnDirectory.resolve(filename);
        if (Files.exists(file)) {

            throw new IOException("Spawn file already exists: " + filename);

        }
        ComplexConfigManager ccm = new ComplexConfigManager(
                new ArrayList<>(List.of(filename)),
                type.getDirectory(),
                "spawnTemplate.conf",
                directory,
                SpawnManager.class,
                SpawnManager.MOD_NAME,
                SpawnManager.MOD_ID,
                SpawnManager.logger
        );
        ccm.init();
        ccm.getConfigNode(0, "Species").setValue(species);
        ccm.getConfigNode(0, "Form").setValue(form);
        ccm.getConfigNode(0, "Levels").setValue(levels);
        ccm.getConfigNode(0, "Weight").setValue(weight);
        ccm.save();
        return parse(ccm, 0);

    }

    public static SpawnData editFile (Path directory, SpawnType type, String filename, Map<String, String> edits) throws IOException, ObjectMappingException {

        filename = normalizeFilename(filename);
        Path file = directory.resolve(type.getDirectory()).resolve(filename);

        if (!Files.isRegularFile(file)) {

            throw new IOException("Spawn file does not exist: " + filename);

        }
        if (edits.isEmpty()) {

            throw new IllegalArgumentException("No spawn properties were provided!");

        }
        ComplexConfigManager ccm = new ComplexConfigManager(
                new ArrayList<>(List.of(filename)),
                type.getDirectory(),
                "spawnTemplate.conf",
                directory,
                SpawnManager.class,
                SpawnManager.MOD_NAME,
                SpawnManager.MOD_ID,
                SpawnManager.logger
        );
        ccm.init();

        for (Map.Entry<String, String> entry : edits.entrySet()) {

            editProperty(ccm, entry.getKey(), entry.getValue());

        }
        SpawnData data = parse(ccm, 0);
        ccm.save();
        return data;

    }

    private static void editProperty (ComplexConfigManager ccm, String property, String value) {

        property = property.trim().toLowerCase(Locale.ROOT);
        value = value.trim();

        if (value.isEmpty()) {

            throw new IllegalArgumentException("No value provided for " + property + "!");

        }
        switch (property) {

            case "species" -> {

                var species = PokemonSpecies.getByName(value.toLowerCase(Locale.ROOT));
                if (species == null) {

                    throw new IllegalArgumentException("Invalid Pokemon species: " + value);

                }
                ccm.getConfigNode(0, "Species").setValue(species.getName());

            }

            case "form" -> {

                ccm.getConfigNode(0, "Form").setValue(value);

            }

            case "levels" -> {

                List<Integer> levels = LevelArgumentParser.parse(value.replaceAll("\\s+", ""));
                ccm.getConfigNode(0, "Levels").setValue(levels);

            }

            case "weight" -> {

                double weight = Double.parseDouble(value);
                if (!Double.isFinite(weight) || weight < 0) {

                    throw new IllegalArgumentException("Invalid spawn weight: " + value);

                }
                ccm.getConfigNode(0, "Weight").setValue(weight);

            }

            case "group-size" -> {

                int groupSize = Integer.parseInt(value);
                if (groupSize < 1) {

                    throw new IllegalArgumentException("Group size must be at least 1!");

                }
                ccm.getConfigNode(0, "Group-Size").setValue(groupSize);

            }

            case "time" -> {

                ccm.getConfigNode(0, "Conditions", "Time").setValue(parseConditionValues(value));

            }

            case "weather" -> {

                ccm.getConfigNode(0, "Conditions", "Weather").setValue(parseConditionValues(value));

            }

            case "location" -> {

                ccm.getConfigNode(0, "Conditions", "Location").setValue(parseConditionValues(value));

            }

            case "blocks" -> {

                ccm.getConfigNode(0, "Conditions", "Blocks").setValue(parseConditionValues(value));

            }

            case "season" -> {

                ccm.getConfigNode(0, "Conditions", "Season").setValue(parseConditionValues(value));

            }

            case "fishing-rod", "fishing-rods" -> {

                ccm.getConfigNode(0, "Conditions", "Fishing-Rods").setValue(parseConditionValues(value));

            }

            default -> {

                throw new IllegalArgumentException("Unknown spawn property: " + property);

            }

        }

    }

    private static List<String> parseConditionValues (String value) {

        List<String> values = Arrays.stream(value.split(",", -1))
                .map(String::trim)
                .map(entry -> entry.toLowerCase(Locale.ROOT))
                .distinct()
                .toList();

        if (values.stream().anyMatch(String::isEmpty)) {

            throw new IllegalArgumentException("Condition values cannot be empty!");

        }
        if (values.contains("any")) {

            return List.of("any");

        }
        return values;

    }

}
package com.lypaka.spawnmanager.Config;

import com.lypaka.lypakautils.ConfigurationLoaders.ComplexConfigManager;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.shadow.google.common.reflect.TypeToken;
import com.lypaka.spawnmanager.Data.SpawnConditions;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.SpawnManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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

    private static List<String> loadCondition (ComplexConfigManager ccm, int index, String condition) throws ObjectMappingException {

        if (ccm.getConfigNode(index, "Conditions", condition).isVirtual()) {

            return List.of("any");

        }
        return ccm.getConfigNode(index, "Conditions", condition).getList(TypeToken.of(String.class));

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
                getCondition(ccm, index, "Blocks")
        );
        return new SpawnData(species, form, levels, weight, groupSize, conditions);

    }

    private static List<String> getCondition (ComplexConfigManager ccm, int index, String key) throws ObjectMappingException {

        List<String> values = ccm.getConfigNode(index, "Conditions", key).getList(TypeToken.of(String.class));
        return values.isEmpty() ? List.of("any") : values;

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

}
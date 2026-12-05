package com.lypaka.spawnmanager.Config;

import com.lypaka.lypakautils.ConfigurationLoaders.BasicConfigManager;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.shadow.google.common.reflect.TypeToken;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.SpawnManager;

import java.nio.file.Path;
import java.util.Map;

public class SpawnerSettingsLoader {

    public static SpawnerSettings load (Path directory, SpawnType type) throws ObjectMappingException {

        BasicConfigManager bcm = new BasicConfigManager(
                new String[]{type.getSettingsFile()},
                directory,
                SpawnManager.class,
                SpawnManager.MOD_NAME,
                SpawnManager.MOD_ID,
                SpawnManager.logger
        );

        bcm.init();

        return new SpawnerSettings(
                bcm.getConfigNode(0, "Auto-Battle").getBoolean(),
                bcm.getConfigNode(0, "Despawn-After-Battle").getBoolean(),
                bcm.getConfigNode(0, "Prevent-Cobblemon-Spawns").getBoolean(),
                bcm.getConfigNode(0, "Spawn-Attempt-Chance").getDouble(),
                bcm.getConfigNode(0, "Shiny-Chance").getDouble(),
                bcm.getConfigNode(0, "Sleep-Chance").getDouble(),
                bcm.getConfigNode(0, "Spawn-Limit").getInt(),
                bcm.getConfigNode(0, "Spawn-Radius").getInt(),
                Math.max(1, bcm.getConfigNode(0, "Steps-Between-Attempts").getInt(5)),
                Math.max(1, bcm.getConfigNode(0, "Seconds-Between-Attempts").getInt(10)),
                bcm.getConfigNode(0, "Require-Move").getBoolean(false),
                bcm.getConfigNode(0, "Use-Dialogue").getBoolean(false),
                bcm.getConfigNode(0, "Block-IDs").getList(TypeToken.of(String.class)),
                bcm.getConfigNode(0, "Messages").getValue(new TypeToken<Map<String, String>>() {})
        );

    }

}

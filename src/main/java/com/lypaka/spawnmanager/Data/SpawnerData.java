package com.lypaka.spawnmanager.Data;

import java.util.Map;

public record SpawnerData (
        SpawnerSettings settings,
        Map<String, SpawnData> spawns
) {}

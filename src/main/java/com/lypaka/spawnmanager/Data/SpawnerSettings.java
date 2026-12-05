package com.lypaka.spawnmanager.Data;

import java.util.List;
import java.util.Map;

public record SpawnerSettings (

        boolean autoBattle,
        boolean despawnAfterBattle,
        boolean preventCobblemonSpawns,
        double spawnAttemptChance,
        double shinyChance,
        double sleepChance,
        int spawnLimit,
        int spawnRadius,
        int stepsBetweenAttempts,
        int secondsBetweenAttempts,
        boolean requireMove,
        boolean useDialogue,
        List<String> blockIDs,
        Map<String, String> messages

) {}
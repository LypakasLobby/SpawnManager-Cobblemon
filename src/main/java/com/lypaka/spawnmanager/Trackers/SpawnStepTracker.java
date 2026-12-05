package com.lypaka.spawnmanager.Trackers;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Data.SpawnType;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpawnStepTracker {

    private static final Map<UUID, Map<SpawnType, StepData>> trackers = new HashMap<>();

    private record StepData (Area area, int steps) {}

    public static boolean increment (ServerPlayerEntity player, Area area, SpawnType type, int stepsTaken, int required) {

        if (stepsTaken <= 0) return false;
        required = Math.max(1, required);
        UUID uuid = player.getUuid();
        Map<SpawnType, StepData> playerTrackers = trackers.computeIfAbsent(uuid, key -> new EnumMap<>(SpawnType.class));
        StepData previous = playerTrackers.get(type);
        int current = 0;
        if (previous != null && previous.area().equals(area)) {

            current = previous.steps();

        }
        current += stepsTaken;
        boolean attempt = current >= required;
        playerTrackers.put(type, new StepData(area, current % required));
        return attempt;

    }

    public static int getSteps (UUID uuid, SpawnType type) {

        Map<SpawnType, StepData> playerTrackers = trackers.get(uuid);
        if (playerTrackers == null) return 0;
        StepData data = playerTrackers.get(type);
        return data == null ? 0 : data.steps();

    }

    public static void reset (UUID uuid, SpawnType type) {

        Map<SpawnType, StepData> playerTrackers = trackers.get(uuid);
        if (playerTrackers == null) return;
        playerTrackers.remove(type);
        if (playerTrackers.isEmpty()) {

            trackers.remove(uuid);

        }

    }

    public static void reset (UUID uuid) {

        trackers.remove(uuid);

    }

    public static void clear () {

        trackers.clear();

    }

}

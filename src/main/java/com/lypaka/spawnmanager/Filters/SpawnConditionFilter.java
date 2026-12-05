package com.lypaka.spawnmanager.Filters;

import com.lypaka.spawnmanager.Data.SpawnConditions;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnData;

import java.util.Collection;
import java.util.List;

public class SpawnConditionFilter {

    public static List<SpawnData> filter (Collection<SpawnData> spawns, SpawnContext context) {

        return spawns.stream()
                .filter(data -> matches(data.conditions(), context))
                .toList();

    }

    public static boolean matches (SpawnConditions conditions, SpawnContext context) {

        return matchesCondition(conditions.times(), context.time())
                && matchesCondition(conditions.weathers(), context.weather())
                && matchesCondition(conditions.locations(), context.location())
                && matchesCondition(conditions.blocks(), context.block())
                && matchesCondition(conditions.seasons(), context.season());

    }

    private static boolean matchesCondition (List<String> conditions, String value) {

        if (conditions == null || conditions.isEmpty()) return true;
        for (String condition : conditions) {

            if (condition.equalsIgnoreCase("any")) return true;
            if (condition.equalsIgnoreCase(value)) return true;

        }
        return false;

    }

}

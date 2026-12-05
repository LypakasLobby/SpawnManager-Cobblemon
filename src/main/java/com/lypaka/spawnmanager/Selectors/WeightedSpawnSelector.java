package com.lypaka.spawnmanager.Selectors;

import com.lypaka.spawnmanager.Data.SpawnData;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class WeightedSpawnSelector {

    public static SpawnData select (List<SpawnData> spawns) {

        double totalWeight = 0.0;
        for (SpawnData data : spawns) {

            if (!isValidWeight(data.weight())) continue;

            totalWeight += data.weight();

        }
        if (totalWeight <= 0.0 || !Double.isFinite(totalWeight)) return null;
        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        for (SpawnData data : spawns) {

            if (!isValidWeight(data.weight())) continue;
            roll -= data.weight();
            if (roll < 0.0) return data;

        }
        return null;

    }

    private static boolean isValidWeight (double weight) {

        return Double.isFinite(weight) && weight > 0.0;

    }

}

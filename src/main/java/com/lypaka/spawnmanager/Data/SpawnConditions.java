package com.lypaka.spawnmanager.Data;

import java.util.List;

public record SpawnConditions (
        List<String> times,
        List<String> weathers,
        List<String> locations,
        List<String> blocks,
        List<String> seasons,
        List<String> fishingRods
) { }

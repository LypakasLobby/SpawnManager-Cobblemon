package com.lypaka.spawnmanager.Data;

import java.util.List;

public record SpawnData (String species, String form, List<Integer> levels, double weight, int groupSize, SpawnConditions conditions) {}

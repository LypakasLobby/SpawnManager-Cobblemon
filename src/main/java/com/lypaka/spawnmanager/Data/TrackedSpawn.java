package com.lypaka.spawnmanager.Data;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.lypaka.areamanager.Areas.Area;

import java.util.UUID;

public record TrackedSpawn (
        PokemonEntity entity,
        UUID owner,
        Area area,
        SpawnType type,
        long spawnTime
) {}

package com.lypaka.spawnmanager.GUIs.Data;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Abilities.ExternalAbilityHandler;
import com.lypaka.spawnmanager.Data.SpawnData;
import com.lypaka.spawnmanager.Data.SpawnType;

public record SpawnMenuEntry (

        Area area,
        SpawnType type,
        SpawnData data,
        double selectionChance,
        double encounterChance,
        double acceptanceChance,
        ExternalAbility ability,
        String abilityName

) {

    public SpawnMenuEntry (Area area, SpawnType type, SpawnData data, double selectionChance) {

        this(
                area,
                type,
                data,
                selectionChance,
                -1.0,
                1.0,
                ExternalAbilityHandler.getAbility(null),
                ""
        );

    }

    public double effectiveChance () {

        if (selectionChance < 0 || encounterChance < 0) return -1.0;
        return selectionChance * encounterChance * acceptanceChance;

    }

}
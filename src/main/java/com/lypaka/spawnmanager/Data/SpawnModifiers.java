package com.lypaka.spawnmanager.Data;

public record SpawnModifiers (

        double encounterChanceMultiplier,
        double heldItemChanceMultiplier,
        String preferredType,
        double preferredTypeChance,
        boolean preferHighestLevel,
        boolean suppressLowerLevels,
        String preferredNature,
        String preferredGender

) {

    public static SpawnModifiers defaults () {

        return new SpawnModifiers(
                1.0,
                1.0,
                null,
                0.0,
                false,
                false,
                null,
                null
        );

    }

}

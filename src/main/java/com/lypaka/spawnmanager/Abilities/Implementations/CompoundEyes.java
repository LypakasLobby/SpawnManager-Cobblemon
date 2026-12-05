package com.lypaka.spawnmanager.Abilities.Implementations;

import com.lypaka.spawnmanager.Abilities.ExternalAbility;

public class CompoundEyes implements ExternalAbility {

    @Override
    public double modifyHeldItemChance (double chance) {

        if (chance <= 0.0) return 0.0;
        if (chance >= 1.0) return 1.0;
        if (chance <= 0.01) {

            return interpolate(chance, 0.0, 0.01, 0.0, 0.05);

        }
        if (chance <= 0.05) {

            return interpolate(chance, 0.01, 0.05, 0.05, 0.20);

        }
        if (chance <= 0.50) {

            return interpolate(chance, 0.05, 0.50, 0.20, 0.60);

        }
        return interpolate(chance, 0.50, 1.0, 0.60, 1.0);

    }

    private double interpolate (double value, double min, double max, double newMin, double newMax) {

        return newMin + ((value - min) / (max - min)) * (newMax - newMin);

    }

}

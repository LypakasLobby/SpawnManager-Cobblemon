package com.lypaka.spawnmanager.Factories;

import com.cobblemon.mod.common.CobblemonEntities;
import com.cobblemon.mod.common.entity.PoseType;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.status.statuses.persistent.SleepStatus;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.concurrent.ThreadLocalRandom;

public class PokemonEntityFactory {

    public static PokemonEntity create (Pokemon pokemon, SpawnContext context, SpawnerSettings settings) {

        ServerWorld world = context.world();
        BlockPos position = context.position();
        PokemonEntity entity = new PokemonEntity(world, pokemon, CobblemonEntities.POKEMON);
        if (shouldSleep(context, settings)) {

            pokemon.applyStatus(new SleepStatus());
            entity.getDataTracker().set(PokemonEntity.getPOSE_TYPE(), PoseType.SLEEP);

        }
        float yaw = ThreadLocalRandom.current().nextFloat() * 360.0F;
        entity.refreshPositionAndAngles(
                position.getX() + 0.5,
                position.getY(),
                position.getZ() + 0.5,
                yaw,
                0.0F
        );
        entity.calculateDimensions();
        if (!isValid(entity, world)) return null;
        return entity;

    }

    private static boolean isValid (PokemonEntity entity, ServerWorld world) {

        if (!world.getWorldBorder().contains(entity.getBoundingBox())) return false;
        return world.isSpaceEmpty(entity, entity.getBoundingBox());

    }

    private static boolean shouldSleep (SpawnContext context, SpawnerSettings settings) {

        if (!context.time().equalsIgnoreCase("night")) return false;
        double chance = settings.sleepChance();
        if (chance <= 0.0) return false;
        if (chance >= 1.0) return true;
        return ThreadLocalRandom.current().nextDouble() < chance;

    }

}

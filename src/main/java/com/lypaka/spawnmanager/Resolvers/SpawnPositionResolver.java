package com.lypaka.spawnmanager.Resolvers;

import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public class SpawnPositionResolver {

    private static final int MAX_ATTEMPTS = 20;
    private static final int VERTICAL_RANGE = 4;

    public static BlockPos resolve (SpawnContext context, SpawnerSettings settings, Predicate<BlockPos> validator) {

        ThreadLocalRandom random = ThreadLocalRandom.current();
        BlockPos origin = context.position();
        int radius = settings.spawnRadius();
        if (radius < 0) return null;
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {

            int x = random.nextInt(-radius, radius + 1);
            int z = random.nextInt(-radius, radius + 1);
            if ((long) x * x + (long) z * z > (long) radius * radius) continue;
            BlockPos position = origin.add(x, 0, z);
            for (int offset = 0; offset <= VERTICAL_RANGE; offset++) {

                BlockPos above = position.up(offset);
                if (isValid(context, above) && validator.test(above)) {

                    return above;

                }
                if (offset == 0) continue;
                BlockPos below = position.down(offset);
                if (isValid(context, below) && validator.test(below)) {

                    return below;

                }

            }

        }
        return null;

    }

    public static boolean isValid (SpawnContext context, BlockPos position) {

        ServerWorld world = context.world();
        if (world.isOutOfHeightLimit(position)) return false;
        if (world.isOutOfHeightLimit(position.up())) return false;
        if (!world.getWorldBorder().contains(position)) return false;
        if (!world.isChunkLoaded(position)) return false;
        if (context.type() == SpawnType.SURF || context.type() == SpawnType.FISH) {

            return isValidWaterPosition(world, position);

        }
        if (context.type() == SpawnType.CAVE && world.isSkyVisible(position)) {

            return false;

        }
        if (context.type() == SpawnType.NATURAL) {

            return isValidLandPosition(world, position) || isValidWaterPosition(world, position);

        }
        return isValidLandPosition(world, position);

    }

    private static boolean isValidLandPosition (ServerWorld world, BlockPos position) {

        BlockState feet = world.getBlockState(position);
        BlockState head = world.getBlockState(position.up());
        BlockState ground = world.getBlockState(position.down());
        if (!feet.getCollisionShape(world, position).isEmpty()) return false;
        if (!head.getCollisionShape(world, position.up()).isEmpty()) return false;
        if (!feet.getFluidState().isEmpty()) return false;
        if (!head.getFluidState().isEmpty()) return false;
        return ground.isSideSolidFullSquare(world, position.down(), Direction.UP);

    }

    private static boolean isValidWaterPosition (ServerWorld world, BlockPos position) {

        return world.getFluidState(position).isIn(FluidTags.WATER) && world.getBlockState(position).getCollisionShape(world, position).isEmpty();

    }

}

package com.lypaka.spawnmanager.Factories;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Regions.Region;
import com.lypaka.areamanager.Regions.RegionHandler;
import com.lypaka.deskribe.DeskribeEnvironmentAPI;
import com.lypaka.lypakautils.Handlers.WorldHandlers;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Locale;

public class SpawnContextFactory {

    private static final boolean DESKRIBE_LOADED = FabricLoader.getInstance().isModLoaded("deskribe");

    public static SpawnContext create (ServerPlayerEntity player, ServerWorld world, BlockPos position, Area area, SpawnType type) {

        return create(player, world, position, area, type, "none");

    }

    public static SpawnContext create (ServerPlayerEntity player, ServerWorld world, BlockPos position, Area area, SpawnType type, String fishingRod) {

        return new SpawnContext(
                player,
                world,
                position.toImmutable(),
                area,
                type,
                getTime(player, world),
                getWeather(player, world, position),
                getLocation(world, position),
                getBlock(world, position),
                getSeason(player, world, position),
                fishingRod == null || fishingRod.isBlank() ? "none" : fishingRod.trim().toLowerCase(Locale.ROOT)
        );

    }

    private static String getTime (ServerPlayerEntity player, ServerWorld world) {

        long time = world.getTimeOfDay();
        if (DESKRIBE_LOADED && player != null) {

            Long override = DeskribeEnvironmentAPI.getTime(player);
            if (override != null) {

                time = override;

            }

        }
        time = Math.floorMod(time, 24000L);
        if (time >= 12000 && time < 13000) return "dusk";
        if (time >= 13000 && time < 23000) return "night";
        if (time >= 23000) return "dawn";
        return "day";

    }

    private static String getWeather (ServerPlayerEntity player, ServerWorld world, BlockPos position) {

        if (DESKRIBE_LOADED && player != null) {

            var weather = DeskribeEnvironmentAPI.getWeather(player);
            if (weather != null) {

                return weather.name().toLowerCase(Locale.ROOT);

            }

        }
        if (world.hasRain(position)) {

            if (world.isThundering()) return "thunder";

            return "rain";

        }
        return "clear";

    }

    private static String getSeason (ServerPlayerEntity player, ServerWorld world, BlockPos position) {

        if (!DESKRIBE_LOADED || player == null) return null;

        Region region = RegionHandler.getRegionAtLocation(
                WorldHandlers.getWorldName(world),
                position.getX(),
                position.getY(),
                position.getZ()
        );

        if (region == null) return null;

        var season = DeskribeEnvironmentAPI.getSeason(player, region.getName());

        return season == null ? null : season.name().toLowerCase(Locale.ROOT);

    }

    private static String getLocation (ServerWorld world, BlockPos position) {

        if (world.getFluidState(position).isIn(FluidTags.WATER)) return "water";
        if (!world.isSkyVisible(position)) return "underground";
        return "land";

    }

    private static String getBlock (ServerWorld world, BlockPos position) {

        return Registries.BLOCK.getId(world.getBlockState(position).getBlock()).toString();

    }

}
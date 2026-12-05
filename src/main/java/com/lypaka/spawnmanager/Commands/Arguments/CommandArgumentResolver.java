package com.lypaka.spawnmanager.Commands.Arguments;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Regions.Region;
import com.lypaka.areamanager.Regions.RegionHandler;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.command.ServerCommandSource;

import java.util.Locale;

public class CommandArgumentResolver {

    public static String getRegionName (CommandContext<ServerCommandSource> context) {

        return StringArgumentType.getString(context, "region");

    }

    public static Area getArea (CommandContext<ServerCommandSource> context) {

        String regionName = getRegionName(context);
        String areaName = StringArgumentType.getString(context, "area");
        Region region = RegionHandler.regionMap.get(regionName);
        if (region == null) return null;
        return region.getAreas().stream()
                .filter(area -> area.getName().equalsIgnoreCase(areaName))
                .findFirst()
                .orElse(null);

    }

    public static SpawnType getType (CommandContext<ServerCommandSource> context) {

        String type = StringArgumentType.getString(context, "type");
        try {

            return SpawnType.valueOf(type.toUpperCase(Locale.ROOT).replace("-", "_"));

        } catch (IllegalArgumentException e) {

            return null;

        }

    }

}

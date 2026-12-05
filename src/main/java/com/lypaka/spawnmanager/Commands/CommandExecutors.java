package com.lypaka.spawnmanager.Commands;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Regions.RegionHandler;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Commands.Arguments.CommandArgumentResolver;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.command.ServerCommandSource;

public class CommandExecutors {

    public static int reload (CommandContext<ServerCommandSource> context) {

        if (!validate(context)) return 0;
        return ReloadSpawnsCommand.reload(
                context.getSource(),
                CommandArgumentResolver.getRegionName(context),
                CommandArgumentResolver.getArea(context),
                CommandArgumentResolver.getType(context)
        );

    }

    public static int reloadFile (CommandContext<ServerCommandSource> context) {

        if (!validate(context)) return 0;
        return ReloadSpawnsCommand.reloadFile(
                context.getSource(),
                CommandArgumentResolver.getRegionName(context),
                CommandArgumentResolver.getArea(context),
                CommandArgumentResolver.getType(context),
                StringArgumentType.getString(context, "file")
        );

    }

    public static int add (CommandContext<ServerCommandSource> context) {

        return executeAdd(context, null);

    }

    public static int addWithFilename (CommandContext<ServerCommandSource> context) {

        return executeAdd(context, StringArgumentType.getString(context, "filename"));

    }

    private static int executeAdd (CommandContext<ServerCommandSource> context, String filename) {

        if (!validate(context)) return 0;
        return AddSpawnCommand.add(
                context.getSource(),
                CommandArgumentResolver.getRegionName(context),
                CommandArgumentResolver.getArea(context),
                CommandArgumentResolver.getType(context),
                StringArgumentType.getString(context, "pokemon"),
                StringArgumentType.getString(context, "form"),
                StringArgumentType.getString(context, "levels"),
                DoubleArgumentType.getDouble(context, "weight"),
                filename
        );

    }

    public static int edit (CommandContext<ServerCommandSource> context) {

        if (!validate(context)) return 0;
        return EditSpawnCommand.edit(
                context.getSource(),
                CommandArgumentResolver.getRegionName(context),
                CommandArgumentResolver.getArea(context),
                CommandArgumentResolver.getType(context),
                StringArgumentType.getString(context, "file"),
                StringArgumentType.getString(context, "edits")
        );

    }

    private static boolean validate (CommandContext<ServerCommandSource> context) {

        ServerCommandSource source = context.getSource();
        String regionName = CommandArgumentResolver.getRegionName(context);

        if (!RegionHandler.regionMap.containsKey(regionName)) {

            source.sendError(FancyTextHandler.getFormattedText("&cInvalid region: " + regionName));
            return false;

        }
        Area area = CommandArgumentResolver.getArea(context);
        if (area == null) {

            source.sendError(FancyTextHandler.getFormattedText("&cInvalid area!"));
            return false;

        }
        SpawnType type = CommandArgumentResolver.getType(context);
        if (type == null) {

            source.sendError(FancyTextHandler.getFormattedText("&cInvalid spawner type!"));
            return false;

        }
        if (!SpawnRegistry.hasSpawner(area, type)) {

            source.sendError(FancyTextHandler.getFormattedText("&cThis spawner is not registered in " + area.getName() + "!"));
            return false;

        }
        return true;

    }

    public static int menu (CommandContext<ServerCommandSource> context) {

        return MenuCommand.open(context.getSource());

    }

}

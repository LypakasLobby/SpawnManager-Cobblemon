package com.lypaka.spawnmanager.Commands;

import com.lypaka.lypakautils.Handlers.PermissionHandler;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public class SpawnManagerCommand {

    public static void register (CommandDispatcher<ServerCommandSource> dispatcher) {

        dispatcher.register(
                CommandManager.literal("spawnmanager")
                        .then(
                                CommandManager.literal("menu")
                                        .executes(CommandExecutors::menu)
                        )
                        .then(CommandManager.literal("reload")
                                .requires(source -> hasPermission(source, "spawnmanager.command.reload"))
                                .then(CommandManager.argument("region", StringArgumentType.word())
                                        .suggests(CommandSuggestions::suggestRegions)
                                        .then(CommandManager.argument("area", StringArgumentType.word())
                                                .suggests(CommandSuggestions::suggestAreas)
                                                .then(CommandManager.argument("type", StringArgumentType.word())
                                                        .suggests(CommandSuggestions::suggestTypes)
                                                        .executes(CommandExecutors::reload)
                                                        .then(CommandManager.argument("file", StringArgumentType.word())
                                                                .suggests(CommandSuggestions::suggestFiles)
                                                                .executes(CommandExecutors::reloadFile)
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(CommandManager.literal("add")
                                .requires(source -> hasPermission(source, "spawnmanager.command.add"))
                                .then(CommandManager.argument("region", StringArgumentType.word())
                                        .suggests(CommandSuggestions::suggestRegions)
                                        .then(CommandManager.argument("area", StringArgumentType.word())
                                                .suggests(CommandSuggestions::suggestAreas)
                                                .then(CommandManager.argument("type", StringArgumentType.word())
                                                        .suggests(CommandSuggestions::suggestTypes)
                                                        .then(CommandManager.argument("pokemon", StringArgumentType.word())
                                                                .suggests(CommandSuggestions::suggestSpecies)
                                                                .then(CommandManager.argument("form", StringArgumentType.string())
                                                                        .suggests(CommandSuggestions::suggestForms)
                                                                        .then(CommandManager.argument("levels", StringArgumentType.string())
                                                                                .then(CommandManager.argument("weight", DoubleArgumentType.doubleArg(0))
                                                                                        .executes(CommandExecutors::add)
                                                                                        .then(CommandManager.argument("filename", StringArgumentType.word())
                                                                                                .executes(CommandExecutors::addWithFilename)
                                                                                        )
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(CommandManager.literal("edit")
                                .requires(source -> hasPermission(source, "spawnmanager.command.edit"))
                                .then(CommandManager.argument("region", StringArgumentType.word())
                                        .suggests(CommandSuggestions::suggestRegions)
                                        .then(CommandManager.argument("area", StringArgumentType.word())
                                                .suggests(CommandSuggestions::suggestAreas)
                                                .then(CommandManager.argument("type", StringArgumentType.word())
                                                        .suggests(CommandSuggestions::suggestTypes)
                                                        .then(CommandManager.argument("file", StringArgumentType.word())
                                                                .suggests(CommandSuggestions::suggestFiles)
                                                                .then(CommandManager.argument("edits", StringArgumentType.greedyString())
                                                                        .suggests(CommandSuggestions::suggestEditProperties)
                                                                        .executes(CommandExecutors::edit)
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
        );

    }

    private static boolean hasPermission (ServerCommandSource source, String permission) {

        if (source.getEntity() instanceof ServerPlayerEntity player) {

            return PermissionHandler.hasPermission(player, permission);

        }
        return source.hasPermissionLevel(4);

    }

}

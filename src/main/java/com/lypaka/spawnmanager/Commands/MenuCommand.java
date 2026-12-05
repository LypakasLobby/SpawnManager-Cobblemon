package com.lypaka.spawnmanager.Commands;

import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.GUIs.MainMenu;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public class MenuCommand {

    public static int open (ServerCommandSource source) {

        if (!(source.getEntity() instanceof ServerPlayerEntity player)) {

            source.sendError(FancyTextHandler.getFormattedText("&cThis command can only be executed by a player!"));
            return 0;

        }
        MainMenu.open(player);
        return 1;

    }

}

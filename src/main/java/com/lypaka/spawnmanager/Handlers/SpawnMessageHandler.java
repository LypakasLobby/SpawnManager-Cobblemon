package com.lypaka.spawnmanager.Handlers;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import net.minecraft.server.network.ServerPlayerEntity;

public class SpawnMessageHandler {

    public static void send (PokemonEntity entity, SpawnContext context, SpawnerSettings settings) {

        ServerPlayerEntity player = context.player();
        if (player == null) return;
        String key = entity.getPokemon().getShiny() ? "Spawn-Message-Shiny" : "Spawn-Message";
        String message = settings.messages().get(key);
        if (message == null || message.isBlank()) return;
        message = message.replace("%pokemon%", entity.getPokemon().getSpecies().getName());
        message = message.replace("%level%", String.valueOf(entity.getPokemon().getLevel()));
        message = message.replace("%player%", player.getName().getString());
        message = message.replace("%area%", context.area().getName());
        player.sendMessage(FancyTextHandler.getFormattedText(message), true);

    }

}

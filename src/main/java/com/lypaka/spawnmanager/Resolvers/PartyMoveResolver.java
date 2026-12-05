package com.lypaka.spawnmanager.Resolvers;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.network.ServerPlayerEntity;

public class PartyMoveResolver {

    public static Pokemon resolve (ServerPlayerEntity player, String moveName) {

        PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);

        for (int i = 0; i < 6; i++) {

            Pokemon pokemon = party.get(i);

            if (pokemon == null) continue;
            if (pokemon.isFainted()) continue;

            for (Move move : pokemon.getMoveSet()) {

                if (move.getName().equalsIgnoreCase(moveName)) {

                    return pokemon;

                }

            }

        }

        return null;

    }

}

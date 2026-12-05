package com.lypaka.spawnmanager.Handlers;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.battles.BattleBuilder;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.BattleStartResult;
import com.cobblemon.mod.common.battles.SuccessfulBattleStart;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.spawnmanager.Registries.SpawnTracker;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class AutoBattleHandler {

    private static final int BATTLE_DELAY = 2;
    private static final Map<UUID, PendingBattle> pendingBattles = new HashMap<>();

    private record PendingBattle (
            ServerPlayerEntity player,
            PokemonEntity entity,
            int startTick
    ) {}

    public static boolean canBattle (ServerPlayerEntity player) {

        if (player == null) return false;
        if (hasPendingBattle(player)) return false;
        if (!player.isAlive()) return false;
        if (BattleRegistry.getBattleByParticipatingPlayer(player) != null) return false;
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(player)) {

            if (pokemon != null && !pokemon.isFainted()) return true;

        }
        return false;

    }

    public static boolean startBattle (ServerPlayerEntity player, PokemonEntity entity) {

        if (!canBattle(player)) return false;
        BattleStartResult result = BattleBuilder.INSTANCE.pve(player, entity);
        return result instanceof SuccessfulBattleStart;

        /*
        BattleBuilder.INSTANCE.pve(player, entity).ifSuccessful(function -> {

                                                        BattleUtils.autoBattlePlayerUUIDs.add(player.getUuid());
                                                        return Unit.INSTANCE;

                                                    });
         */

    }

    public static boolean hasPendingBattle (ServerPlayerEntity player) {

        return pendingBattles.containsKey(player.getUuid());

    }

    public static void scheduleBattle (ServerPlayerEntity player, PokemonEntity entity) {

        pendingBattles.put(
                player.getUuid(),
                new PendingBattle(player, entity, player.getServer().getTicks() + BATTLE_DELAY)
        );

    }

    public static void tick (MinecraftServer server) {

        Iterator<PendingBattle> iterator = pendingBattles.values().iterator();

        while (iterator.hasNext()) {

            PendingBattle pending = iterator.next();

            if (server.getTicks() < pending.startTick()) continue;

            iterator.remove();

            ServerPlayerEntity player = pending.player();
            PokemonEntity entity = pending.entity();

            boolean valid = server.getPlayerManager().getPlayer(player.getUuid()) == player
                    && player.getWorld() == entity.getWorld()
                    && entity.isAlive()
                    && !entity.isRemoved();

            if (!valid || !startBattle(player, entity)) {

                SpawnTracker.unregister(entity.getUuid());

                if (!entity.isRemoved()) {

                    entity.discard();

                }

            }

        }

    }

    public static void clear () {

        pendingBattles.clear();

    }

}
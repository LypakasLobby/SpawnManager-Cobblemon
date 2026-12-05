package com.lypaka.spawnmanager.Spawners;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.Handlers.AutoBattleHandler;
import com.lypaka.spawnmanager.Handlers.SpawnHandler;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.Trackers.InteractionCooldownTracker;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class HeadbuttSpawner {

    public static boolean attemptSpawn (ServerPlayerEntity player, ServerWorld world, BlockPos position, BlockState state) {

        if (player.getServerWorld() != world) return false;
        if (!player.isAlive() || player.isSpectator()) return false;
        if (!world.isChunkLoaded(position)) return false;

        List<Area> areas = AreaHandler.getSortedAreas(
                position.getX(),
                position.getY(),
                position.getZ(),
                world
        );

        if (areas.isEmpty()) return false;

        Area area = areas.getFirst();

        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.HEADBUTT);

        if (spawner == null || spawner.spawns().isEmpty()) return false;

        SpawnerSettings settings = spawner.settings();

        if (settings.spawnAttemptChance() <= 0.0) return false;

        String block = Registries.BLOCK.getId(state.getBlock()).toString();

        if (!settings.blockIDs().isEmpty() && !settings.blockIDs().contains(block)) return false;

        if (settings.autoBattle() && !AutoBattleHandler.canBattle(player)) return false;

        if (!InteractionCooldownTracker.canInteract(player, SpawnType.HEADBUTT)) {

            sendMessage(
                    player,
                    settings,
                    "Cooldown",
                    "This tree needs some time before it can be shaken again."
            );

            return false;

        }

        InteractionCooldownTracker.setCooldown(
                player,
                SpawnType.HEADBUTT,
                settings.secondsBetweenAttempts()
        );

        SpawnContext context = SpawnContextFactory.create(
                player,
                world,
                position,
                area,
                SpawnType.HEADBUTT
        );

        boolean spawned = !SpawnHandler.attemptSpawn(context).isEmpty();

        if (!spawned) {

            sendMessage(
                    player,
                    settings,
                    "No-Encounter",
                    "Nothing happened..."
            );

        }

        return spawned;

    }

    private static void sendMessage (ServerPlayerEntity player, SpawnerSettings settings, String key, String fallback) {

        String message = settings.messages() == null
                ? fallback
                : settings.messages().getOrDefault(key, fallback);

        if (message == null || message.isBlank()) return;

        player.sendMessage(Text.literal(message), false);

    }

}
package com.lypaka.spawnmanager.Spawners;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.Data.SpawnContext;
import com.lypaka.spawnmanager.Data.SpawnType;
import com.lypaka.spawnmanager.Data.SpawnerData;
import com.lypaka.spawnmanager.Data.SpawnerSettings;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.Handlers.AutoBattleHandler;
import com.lypaka.spawnmanager.Handlers.SpawnDialogueHandler;
import com.lypaka.spawnmanager.Handlers.SpawnHandler;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import com.lypaka.spawnmanager.Resolvers.PartyMoveResolver;
import com.lypaka.spawnmanager.Trackers.InteractionCooldownTracker;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class HeadbuttSpawner {

    public static boolean attemptSpawn (ServerPlayerEntity player, BlockPos position) {

        ServerWorld world = player.getServerWorld();

        Area area = getArea(world, position);

        if (area == null) return false;

        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.HEADBUTT);

        if (spawner == null || spawner.spawns().isEmpty()) return false;

        SpawnerSettings settings = spawner.settings();

        if (settings.spawnAttemptChance() <= 0.0) return false;
        if (!isValidBlock(world, position, settings)) return false;

        if (SpawnDialogueHandler.hasDialogue(player)) return true;

        if (!InteractionCooldownTracker.canInteract(player, SpawnType.HEADBUTT)) {

            return true;

        }

        if (settings.autoBattle() && !AutoBattleHandler.canBattle(player)) return true;

        Pokemon pokemon = PartyMoveResolver.resolve(player, "headbutt");

        if (settings.requireMove() && pokemon == null) {

            showMessage(
                    player,
                    settings,
                    getMessage(settings, "No-Pokemon", "None of your Pokémon can use Headbutt."),
                    () -> {}
            );

            return true;

        }

        if (!settings.useDialogue()) {

            execute(player, world, position);
            return true;

        }

        SpawnDialogueHandler.confirm(
                player,
                List.of(
                        getMessage(settings, "Prompt", "This tree looks like it could be shaken."),
                        getMessage(settings, "Question", "Would you like to use Headbutt?")
                ),
                getMessage(settings, "Yes", "Yes"),
                getMessage(settings, "No", "No"),
                () -> execute(player, world, position)
        );

        return true;

    }

    private static void execute (ServerPlayerEntity player, ServerWorld world, BlockPos position) {

        if (player.getServerWorld() != world) return;
        if (!player.isAlive() || player.isSpectator()) return;
        if (player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(position)) > 36.0) return;

        Area area = getArea(world, position);

        if (area == null) return;

        SpawnerData spawner = SpawnRegistry.get(area, SpawnType.HEADBUTT);

        if (spawner == null || spawner.spawns().isEmpty()) return;

        SpawnerSettings settings = spawner.settings();

        if (settings.spawnAttemptChance() <= 0.0) return;
        if (!isValidBlock(world, position, settings)) return;
        if (!InteractionCooldownTracker.canInteract(player, SpawnType.HEADBUTT)) return;
        if (settings.autoBattle() && !AutoBattleHandler.canBattle(player)) return;

        Pokemon pokemon = PartyMoveResolver.resolve(player, "headbutt");

        if (settings.requireMove() && pokemon == null) return;

        InteractionCooldownTracker.setCooldown(
                player,
                SpawnType.HEADBUTT,
                settings.secondsBetweenAttempts()
        );

        String message;

        if (pokemon != null) {

            message = getMessage(settings, "Used-Move", "%pokemon% used Headbutt!")
                    .replace("%pokemon%", pokemon.getDisplayName(false).getString());

        } else {

            message = getMessage(settings, "Used-Without-Pokemon", "You shook the tree!");

        }

        player.sendMessage(Text.literal(message), false);

        SpawnContext context = SpawnContextFactory.create(
                player,
                world,
                position,
                area,
                SpawnType.HEADBUTT
        );

        if (SpawnHandler.attemptSpawn(context).isEmpty()) {

            showMessage(
                    player,
                    settings,
                    getMessage(settings, "No-Encounter", "Nothing happened..."),
                    () -> {}
            );

        }

    }

    private static Area getArea (ServerWorld world, BlockPos position) {

        List<Area> areas = AreaHandler.getSortedAreas(
                position.getX(),
                position.getY(),
                position.getZ(),
                world
        );

        return areas.isEmpty() ? null : areas.getFirst();

    }

    private static boolean isValidBlock (ServerWorld world, BlockPos position, SpawnerSettings settings) {

        String block = Registries.BLOCK.getId(
                world.getBlockState(position).getBlock()
        ).toString();

        return settings.blockIDs().contains(block);

    }

    private static String getMessage (SpawnerSettings settings, String key, String fallback) {

        if (settings.messages() == null) return fallback;

        return settings.messages().getOrDefault(key, fallback);

    }

    private static void showMessage (ServerPlayerEntity player, SpawnerSettings settings, String message, Runnable action) {

        if (settings.useDialogue()) {

            SpawnDialogueHandler.message(
                    player,
                    List.of(message),
                    getMessage(settings, "Continue", "Continue"),
                    action
            );

        } else {

            player.sendMessage(Text.literal(message), false);
            action.run();

        }

    }

}

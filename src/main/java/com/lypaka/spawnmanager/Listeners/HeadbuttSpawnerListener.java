package com.lypaka.spawnmanager.Listeners;

import com.lypaka.spawnmanager.Spawners.HeadbuttSpawner;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public class HeadbuttSpawnerListener implements UseBlockCallback {

    @Override
    public ActionResult interact (PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {

        if (world.isClient()) return ActionResult.PASS;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
        if (player.isSpectator()) return ActionResult.PASS;
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!player.getStackInHand(hand).isEmpty()) return ActionResult.PASS;
        boolean handled = HeadbuttSpawner.attemptSpawn(serverPlayer, hitResult.getBlockPos());

        return handled ? ActionResult.SUCCESS : ActionResult.PASS;

    }

}

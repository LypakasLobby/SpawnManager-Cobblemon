package com.lypaka.spawnmanager.GUIs;

import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.spawnmanager.GUIs.Builders.SpawnMenuBuilder;
import com.lypaka.spawnmanager.GUIs.Data.SpawnMenuEntry;
import com.lypaka.spawnmanager.GUIs.Providers.SpawnListProvider;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class PossibleSpawnsMenu {

    public static void open (ServerPlayerEntity player) {

        BlockPos position = player.getBlockPos();
        List<Area> areas = AreaHandler.getSortedAreas(position.getX(), position.getY(), position.getZ(), player.getServerWorld());
        List<SpawnMenuEntry> entries = SpawnListProvider.getPossibleSpawns(player, areas);
        SpawnMenuBuilder.open(player, "Spawns-Possible", entries, () -> MainMenu.open(player));

    }

}

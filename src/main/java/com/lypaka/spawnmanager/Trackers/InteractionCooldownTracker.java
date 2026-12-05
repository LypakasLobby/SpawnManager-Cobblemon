package com.lypaka.spawnmanager.Trackers;

import com.lypaka.spawnmanager.Data.SpawnType;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InteractionCooldownTracker {

    private static final Map<UUID, Map<SpawnType, Long>> cooldowns = new HashMap<>();

    public static boolean canInteract (ServerPlayerEntity player, SpawnType type) {

        Map<SpawnType, Long> playerCooldowns = cooldowns.get(player.getUuid());
        if (playerCooldowns == null) return true;
        long expires = playerCooldowns.getOrDefault(type, 0L);
        return System.currentTimeMillis() >= expires;

    }

    public static void setCooldown (ServerPlayerEntity player, SpawnType type, int seconds) {

        Map<SpawnType, Long> playerCooldowns = cooldowns.computeIfAbsent(player.getUuid(), key -> new EnumMap<>(SpawnType.class));
        long expires = System.currentTimeMillis() + Math.max(0, seconds) * 1000L;
        playerCooldowns.put(type, expires);

    }

    public static long getRemainingSeconds (ServerPlayerEntity player, SpawnType type) {

        Map<SpawnType, Long> playerCooldowns = cooldowns.get(player.getUuid());
        if (playerCooldowns == null) return 0;
        long expires = playerCooldowns.getOrDefault(type, 0L);
        long remaining = Math.max(0, expires - System.currentTimeMillis());
        return (remaining + 999L) / 1000L;

    }

    public static void reset (UUID uuid) {

        cooldowns.remove(uuid);

    }

    public static void clear () {

        cooldowns.clear();

    }

}

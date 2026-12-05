package com.lypaka.spawnmanager.GUIs.Providers;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.spawnmanager.Abilities.ExternalAbility;
import com.lypaka.spawnmanager.Abilities.ExternalAbilityHandler;
import com.lypaka.spawnmanager.Data.*;
import com.lypaka.spawnmanager.Factories.SpawnContextFactory;
import com.lypaka.spawnmanager.GUIs.Data.SpawnMenuEntry;
import com.lypaka.spawnmanager.Registries.SpawnRegistry;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

public class SpawnListProvider {

    public static List<SpawnMenuEntry> getAllSpawns (List<Area> areas) {

        List<SpawnMenuEntry> entries = new ArrayList<>();
        for (Area area : areas) {

            for (SpawnType type : SpawnType.values()) {

                SpawnerData spawner = SpawnRegistry.get(area, type);
                if (spawner == null) continue;
                for (SpawnData data : spawner.spawns().values()) {

                    entries.add(new SpawnMenuEntry(area, type, data, -1));

                }

            }

        }
        return entries;

    }

    public static List<SpawnMenuEntry> getPossibleSpawns (ServerPlayerEntity player, List<Area> areas) {

        List<SpawnMenuEntry> entries = new ArrayList<>();
        Pokemon lead = ExternalAbilityHandler.getLeadPokemon(player);
        ExternalAbility ability = ExternalAbilityHandler.getAbility(lead);
        String abilityName = ability == ExternalAbilityHandler.getAbility(null) ? "" : lead.getAbility().getName();
        for (Area area : areas) {

            for (SpawnType type : SpawnType.values()) {

                SpawnerData spawner = SpawnRegistry.get(area, type);
                if (spawner == null) continue;
                SpawnContext context = SpawnContextFactory.create(
                        player,
                        player.getServerWorld(),
                        player.getBlockPos(),
                        area,
                        type
                );
                double encounterChance = ability.modifyEncounterChance(context, lead, spawner.settings().spawnAttemptChance());
                if (encounterChance <= 0 || !Double.isFinite(encounterChance)) continue;
                List<SpawnData> eligible = spawner.spawns().values().stream().filter(data -> isEligible(data, context)).toList();
                double totalWeight = eligible.stream().mapToDouble(SpawnData::weight).sum();
                if (totalWeight <= 0 || !Double.isFinite(totalWeight)) continue;
                for (SpawnData data : eligible) {

                    double selectionChance = ability.getSelectionChance(data, eligible);
                    double acceptanceChance = ability.getAcceptanceChance(lead, data);
                    entries.add(new SpawnMenuEntry(
                            area,
                            type,
                            data,
                            selectionChance,
                            encounterChance,
                            acceptanceChance,
                            ability,
                            abilityName
                    ));

                }

            }

        }
        return entries;

    }

    private static boolean isEligible (SpawnData data, SpawnContext context) {

        if (data.weight() <= 0 || !Double.isFinite(data.weight())) return false;
        SpawnConditions conditions = data.conditions();
        return matches(conditions.times(), context.time()) && matches(conditions.weathers(), context.weather()) && matches(conditions.locations(), context.location());

    }

    private static boolean matches (List<String> values, String current) {

        if (values == null || values.isEmpty()) return true;
        return values.stream().anyMatch(value -> value.equalsIgnoreCase("any") || value.equalsIgnoreCase(current));

    }

}
package com.lypaka.spawnmanager.Config;

import com.lypaka.shadow.configurate.ConfigurationNode;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.shadow.google.common.reflect.TypeToken;
import com.lypaka.spawnmanager.Data.HeldItemData;
import com.lypaka.spawnmanager.GUIs.Data.ButtonData;
import com.lypaka.spawnmanager.GUIs.Data.MenuData;
import com.lypaka.spawnmanager.SpawnManager;

import java.util.*;

public class ConfigGetters {

    private static Map<String, MenuData> menus = Map.of();
    private static Map<String, List<HeldItemData>> heldItems = Map.of();

    public static void load() throws ObjectMappingException {

        loadHeldItems();
        loadGUISettings();

    }

    public static void loadGUISettings() throws ObjectMappingException {

        Map<String, MenuData> loadedMenus = new LinkedHashMap<>();

        for (String menu : List.of("Main-Menu", "Spawn-Main-Menu", "Spawns-All", "Spawns-Possible")) {

            ConfigurationNode node = SpawnManager.configManager.getConfigNode(1, menu);
            loadedMenus.put(menu, loadMenu(node));

        }

        menus = Map.copyOf(loadedMenus);

    }

    private static MenuData loadMenu (ConfigurationNode node) throws ObjectMappingException {

        int rows = node.getNode("General", "Rows").getInt(6);
        String title = node.getNode("General", "Title").getString("");

        ConfigurationNode slots = node.getNode("Slots");
        ConfigurationNode border = slots.getNode("Border");

        String borderID = border.getNode("ID").getString("minecraft:red_stained_glass_pane");
        List<Integer> borderSlots = border.getNode("Slots").getList(TypeToken.of(Integer.class));

        Map<String, ButtonData> buttons = new LinkedHashMap<>();

        for (Map.Entry<Object, ? extends ConfigurationNode> entry : slots.getChildrenMap().entrySet()) {

            String key = entry.getKey().toString();
            if (key.equalsIgnoreCase("Border")) continue;

            buttons.put(key, loadButton(key, entry.getValue()));

        }

        String formatName = node.getNode("Format", "Display-Name").getString("");
        List<String> formatLore = node.getNode("Format", "Lore").getList(TypeToken.of(String.class));

        return new MenuData(
                rows,
                title,
                borderID,
                List.copyOf(borderSlots),
                Map.copyOf(buttons),
                formatName,
                List.copyOf(formatLore)
        );

    }

    private static ButtonData loadButton (String key, ConfigurationNode node) throws ObjectMappingException {

        String id = node.getNode("ID").getString("minecraft:paper");
        String displayName = node.getNode("Display-Name").getString("");
        List<String> lore = node.getNode("Lore").getList(TypeToken.of(String.class));
        String opens = node.getNode("Opens").getString("");

        int slot;

        if (key.startsWith("Slot-")) {

            slot = Integer.parseInt(key.substring(5));

        } else {

            slot = node.getNode("Slot").getInt(-1);

        }

        return new ButtonData(id, displayName, List.copyOf(lore), slot, opens);

    }

    public static MenuData getMenu (String menu) {

        return menus.get(menu);

    }

    public static void loadHeldItems () throws ObjectMappingException {

        ConfigurationNode node = SpawnManager.configManager.getConfigNode(0, "Items");
        Map<String, List<HeldItemData>> loadedItems = new HashMap<>();
        for (Map.Entry<Object, ? extends ConfigurationNode> entry : node.getChildrenMap().entrySet()) {

            String pokemon = entry.getKey().toString().toLowerCase(Locale.ROOT);
            List<HeldItemData> entries = new ArrayList<>();
            for (Map.Entry<Object, ? extends ConfigurationNode> itemEntry : entry.getValue().getChildrenMap().entrySet()) {

                String key = itemEntry.getKey().toString();
                double chance;
                try {

                    chance = Double.parseDouble(key.replace("%", "").trim()) / 100.0;

                } catch (NumberFormatException e) {

                    SpawnManager.logger.warn("Invalid held item chance for {}: {}", pokemon, key);
                    continue;

                }
                if (!Double.isFinite(chance) || chance <= 0 || chance > 1) {

                    SpawnManager.logger.warn("Invalid held item chance for {}: {}", pokemon, key);
                    continue;

                }
                List<String> items = itemEntry.getValue().getList(TypeToken.of(String.class));
                if (items.isEmpty()) continue;
                entries.add(new HeldItemData(chance, items));

            }
            entries.sort(Comparator.comparingDouble(HeldItemData::chance));
            loadedItems.put(pokemon, List.copyOf(entries));

        }
        heldItems = Map.copyOf(loadedItems);

    }

    public static List<HeldItemData> getHeldItems (String pokemon) {

        return heldItems.getOrDefault(pokemon.toLowerCase(Locale.ROOT), List.of());

    }

}

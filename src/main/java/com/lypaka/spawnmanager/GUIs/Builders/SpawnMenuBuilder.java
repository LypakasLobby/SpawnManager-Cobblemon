package com.lypaka.spawnmanager.GUIs.Builders;

import ca.landonjw.gooeylibs2.api.UIManager;
import ca.landonjw.gooeylibs2.api.button.Button;
import ca.landonjw.gooeylibs2.api.button.GooeyButton;
import ca.landonjw.gooeylibs2.api.button.PlaceholderButton;
import ca.landonjw.gooeylibs2.api.helpers.PaginationHelper;
import ca.landonjw.gooeylibs2.api.page.LinkedPage;
import ca.landonjw.gooeylibs2.api.template.types.ChestTemplate;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.GUIs.CommonButtons;
import com.lypaka.spawnmanager.GUIs.Data.MenuData;
import com.lypaka.spawnmanager.GUIs.Data.SpawnMenuEntry;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.*;

public class SpawnMenuBuilder {

    public static void open (ServerPlayerEntity player, String menu, List<SpawnMenuEntry> entries, Runnable mainMenuAction) {

        MenuData data = ConfigGetters.getMenu(menu);
        List<Button> buttons = buildButtons(entries, menu);
        if (buttons.isEmpty()) {

            player.sendMessage(FancyTextHandler.getFormattedText("&eThere are no spawns to display!"));
            return;

        }
        PlaceholderButton placeholder = new PlaceholderButton();
        ChestTemplate template = ChestTemplate.builder(data.rows())
                .rectangle(0, 0, data.rows() - 1, 9, placeholder)
                .fill(CommonButtons.getBorderButton(menu))
                .set(data.buttons().get("Main-Menu").slot(), CommonButtons.getMainMenuButton(menu, mainMenuAction))
                .set(data.buttons().get("Next-Page").slot(), CommonButtons.getNextPageButton(menu))
                .set(data.buttons().get("Prev-Page").slot(), CommonButtons.getPreviousPageButton(menu))
                .build();
        LinkedPage page = PaginationHelper.createPagesFromPlaceholders(template, buttons, null);
        setTitles(page, data.title());
        UIManager.openUIForcefully(player, page);

    }

    private static List<Button> buildButtons (List<SpawnMenuEntry> entries, String menu) {

        List<Button> buttons = new ArrayList<>();
        for (SpawnMenuEntry entry : sortEntries(entries)) {

            buttons.add(GooeyButton.builder()
                    .display(SpawnItemBuilder.build(entry, menu))
                    .build());

        }

        return buttons;

    }

    private static List<SpawnMenuEntry> sortEntries (List<SpawnMenuEntry> entries) {

        Map<String, Integer> dexNumbers = new HashMap<>();
        for (Species species : PokemonSpecies.getSpecies()) {

            dexNumbers.put(species.getName().toLowerCase(Locale.ROOT), species.getNationalPokedexNumber());

        }
        return entries.stream()
                .sorted(Comparator
                        .comparingInt((SpawnMenuEntry entry) -> dexNumbers.getOrDefault(
                                entry.data().species().toLowerCase(Locale.ROOT),
                                Integer.MAX_VALUE
                        ))
                        .thenComparing(entry -> entry.data().form(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(entry -> entry.area().getName(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(entry -> entry.type().name())
                )
                .toList();

    }

    private static void setTitles (LinkedPage page, String title) {

        LinkedPage current = page;
        while (current != null) {

            current.setTitle(FancyTextHandler.getFormattedText(title));
            current = current.getNext();

        }

    }

}

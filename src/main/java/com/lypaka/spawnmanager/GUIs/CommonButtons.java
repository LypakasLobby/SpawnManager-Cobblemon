package com.lypaka.spawnmanager.GUIs;

import ca.landonjw.gooeylibs2.api.button.GooeyButton;
import ca.landonjw.gooeylibs2.api.button.linked.LinkType;
import ca.landonjw.gooeylibs2.api.button.linked.LinkedPageButton;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.lypakautils.Handlers.ItemStackHandler;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.GUIs.Data.ButtonData;
import com.lypaka.spawnmanager.GUIs.Data.MenuData;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CommonButtons {

    public static ItemStack getBorderStack (String id) {

        ItemStack stack = ItemStackHandler.buildFromStringID(id);
        stack.set(DataComponentTypes.CUSTOM_NAME, FancyTextHandler.getFormattedText(""));
        return stack;

    }

    public static GooeyButton getBorderButton (String menu) {

        MenuData data = ConfigGetters.getMenu(menu);
        return GooeyButton.builder().display(getBorderStack(data.borderID())).build();

    }

    public static ItemStack buildStack (ButtonData data, Map<String, String> placeholders) {

        ItemStack stack = ItemStackHandler.buildFromStringID(data.id());
        applyFormatting(stack, data.displayName(), data.lore(), placeholders);
        return stack;

    }

    public static ItemStack buildStack (ButtonData data) {

        return buildStack(data, Map.of());

    }

    public static void applyFormatting (ItemStack stack, String name, List<String> lines, Map<String, String> placeholders) {

        if (!name.isEmpty()) {

            String formatted = replacePlaceholders(name, placeholders);
            stack.set(DataComponentTypes.CUSTOM_NAME, FancyTextHandler.getFormattedText(formatted));

        }

        if (!lines.isEmpty()) {

            List<Text> lore = new ArrayList<>();

            for (String line : lines) {

                String formatted = replacePlaceholders(line, placeholders);

                for (String part : formatted.split("\n", -1)) {

                    lore.add(FancyTextHandler.getFormattedText(part));

                }

            }

            stack.set(DataComponentTypes.LORE, new LoreComponent(lore));

        }

    }

    public static GooeyButton getMainMenuButton (String menu, Runnable action) {

        ButtonData data = ConfigGetters.getMenu(menu).buttons().get("Main-Menu");
        return GooeyButton.builder().display(buildStack(data)).onClick(action).build();

    }

    public static LinkedPageButton getNextPageButton (String menu) {

        ButtonData data = ConfigGetters.getMenu(menu).buttons().get("Next-Page");
        return LinkedPageButton.builder().display(buildStack(data)).linkType(LinkType.Next).build();

    }

    public static LinkedPageButton getPreviousPageButton (String menu) {

        ButtonData data = ConfigGetters.getMenu(menu).buttons().get("Prev-Page");
        return LinkedPageButton.builder().display(buildStack(data)).linkType(LinkType.Previous).build();

    }

    public static String replacePlaceholders (String text, Map<String, String> placeholders) {

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {

            text = text.replace(entry.getKey(), entry.getValue());

        }

        return text;

    }

}

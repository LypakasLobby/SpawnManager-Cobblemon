package com.lypaka.spawnmanager.GUIs;

import ca.landonjw.gooeylibs2.api.UIManager;
import ca.landonjw.gooeylibs2.api.button.GooeyButton;
import ca.landonjw.gooeylibs2.api.page.GooeyPage;
import ca.landonjw.gooeylibs2.api.template.types.ChestTemplate;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.GUIs.Data.ButtonData;
import com.lypaka.spawnmanager.GUIs.Data.MenuData;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public class SpawnMainMenu {

    public static void open (ServerPlayerEntity player) {

        MenuData data = ConfigGetters.getMenu("Spawn-Main-Menu");
        ChestTemplate template = ChestTemplate.builder(data.rows()).build();
        GooeyPage page = GooeyPage.builder()
                .template(template)
                .title(FancyTextHandler.getFormattedText(data.title()))
                .build();
        GooeyButton border = CommonButtons.getBorderButton("Spawn-Main-Menu");
        for (int slot : data.borderSlots()) {

            page.getTemplate().getSlot(slot).setButton(border);

        }
        for (ButtonData buttonData : data.buttons().values()) {

            ItemStack stack = CommonButtons.buildStack(buttonData);
            GooeyButton button = GooeyButton.builder().display(stack).onClick(() -> handleClick(player, buttonData)).build();
            page.getTemplate().getSlot(buttonData.slot()).setButton(button);

        }
        UIManager.openUIForcefully(player, page);

    }

    private static void handleClick (ServerPlayerEntity player, ButtonData data) {

        switch (data.opens()) {

            case "Spawns-Possible" -> PossibleSpawnsMenu.open(player);
            case "Spawns-All" -> AllSpawnsMenu.open(player);
            case "Main-Menu" -> MainMenu.open(player);

        }

    }

}

package com.lypaka.spawnmanager.GUIs;

import ca.landonjw.gooeylibs2.api.UIManager;
import ca.landonjw.gooeylibs2.api.button.GooeyButton;
import ca.landonjw.gooeylibs2.api.page.GooeyPage;
import ca.landonjw.gooeylibs2.api.template.types.ChestTemplate;
import com.lypaka.areamanager.Areas.Area;
import com.lypaka.areamanager.Areas.AreaHandler;
import com.lypaka.lypakautils.Handlers.FancyTextHandler;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.GUIs.Data.ButtonData;
import com.lypaka.spawnmanager.GUIs.Data.MenuData;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.Map;

public class MainMenu {

    public static void open (ServerPlayerEntity player) {

        BlockPos position = player.getBlockPos();
        List<Area> areas = AreaHandler.getSortedAreas(position.getX(), position.getY(), position.getZ(), player.getServerWorld());
        if (areas.isEmpty()) {

            player.sendMessage(FancyTextHandler.getFormattedText("&eNot currently in any Areas!"));
            return;

        }
        Area currentArea = areas.getFirst();
        List<String> subAreas = areas.stream().skip(1).map(Area::getDisplayName).toList();
        Map<String, String> placeholders = Map.of("%currentArea%", currentArea.getDisplayName(), "%subAreas%", subAreas.isEmpty() ? "&cNone" : String.join("\n", subAreas));
        MenuData data = ConfigGetters.getMenu("Main-Menu");
        ChestTemplate template = ChestTemplate.builder(data.rows()).build();
        GooeyPage page = GooeyPage.builder().template(template).title(FancyTextHandler.getFormattedText(data.title())).build();
        GooeyButton border = CommonButtons.getBorderButton("Main-Menu");
        for (int slot : data.borderSlots()) {

            page.getTemplate().getSlot(slot).setButton(border);

        }
        for (ButtonData buttonData : data.buttons().values()) {

            ItemStack stack = CommonButtons.buildStack(buttonData, placeholders);
            GooeyButton button = GooeyButton.builder().display(stack).onClick(() -> handleClick(player, buttonData)).build();
            page.getTemplate().getSlot(buttonData.slot()).setButton(button);

        }
        UIManager.openUIForcefully(player, page);

    }

    private static void handleClick (ServerPlayerEntity player, ButtonData data) {

        if (data.opens().equalsIgnoreCase("Spawn-Main-Menu")) {

            SpawnMainMenu.open(player);

        }

    }

}

package com.lypaka.spawnmanager.GUIs.Data;

import java.util.List;
import java.util.Map;

public record MenuData (

        int rows,
        String title,
        String borderID,
        List<Integer> borderSlots,
        Map<String, ButtonData> buttons,
        String formatName,
        List<String> formatLore

) {}

package com.lypaka.spawnmanager.GUIs.Data;

import java.util.List;

public record ButtonData (

        String id,
        String displayName,
        List<String> lore,
        int slot,
        String opens

) {}

package com.lypaka.spawnmanager.Data;

import java.util.List;

public record HeldItemData (

        double chance,
        List<String> items

) {

    public HeldItemData {

        items = List.copyOf(items);

    }

}

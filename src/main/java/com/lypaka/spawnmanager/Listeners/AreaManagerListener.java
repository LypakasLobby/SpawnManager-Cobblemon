package com.lypaka.spawnmanager.Listeners;

import com.lypaka.areamanager.API.FinishedLoadingCallback;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.spawnmanager.Config.AreaConfigLoader;

import java.io.IOException;

public class AreaManagerListener implements FinishedLoadingCallback {

    @Override
    public void onFinishedLoading() {

        try {

            AreaConfigLoader.loadAreas();

        } catch (IOException | ObjectMappingException e) {

            throw new RuntimeException(e);

        }

    }

}
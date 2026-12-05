package com.lypaka.spawnmanager;

import com.lypaka.areamanager.API.FinishedLoadingCallback;
import com.lypaka.lypakautils.ConfigurationLoaders.BasicConfigManager;
import com.lypaka.lypakautils.ConfigurationLoaders.ConfigUtils;
import com.lypaka.shadow.configurate.objectmapping.ObjectMappingException;
import com.lypaka.spawnmanager.Abilities.ExternalAbilityHandler;
import com.lypaka.spawnmanager.Commands.SpawnManagerCommand;
import com.lypaka.spawnmanager.Config.ConfigGetters;
import com.lypaka.spawnmanager.Listeners.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SpawnManager implements ModInitializer {

    public static final String MOD_ID = "spawnmanager";
    public static final String MOD_NAME = "SpawnManager";
    public static final Logger logger = LogManager.getLogger(MOD_NAME);
    public static BasicConfigManager configManager;
    public static ExecutorService spawnerLogicThread = Executors.newSingleThreadExecutor();

    @Override
    public void onInitialize() {

        Path dir = ConfigUtils.checkDir(Paths.get("./config/spawnmanager"));
        String[] files = new String[]{"heldItems.conf", "guiSettings.conf"};
        configManager = new BasicConfigManager(files, dir, SpawnManager.class, MOD_NAME, MOD_ID, logger);
        configManager.init();
        try {

            ConfigGetters.load();

        } catch (ObjectMappingException e) {

            throw new RuntimeException(e);

        }
        ExternalAbilityHandler.init();
        FinishedLoadingCallback.EVENT.register(new AreaManagerListener());
        ServerPlayConnectionEvents.DISCONNECT.register(new DisconnectListener());
        ServerLifecycleEvents.SERVER_STOPPED.register(new ServerStoppedListener());
        ServerLifecycleEvents.SERVER_STARTED.register(new ServerStartedListener());
        ServerTickEvents.END_SERVER_TICK.register(new ServerTickListener());

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

                    SpawnManagerCommand.register(dispatcher);

                }
        );

    }

}

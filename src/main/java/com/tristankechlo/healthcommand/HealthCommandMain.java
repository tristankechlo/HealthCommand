package com.tristankechlo.healthcommand;

import com.tristankechlo.healthcommand.commands.HealthCommand;
import com.tristankechlo.healthcommand.commands.ModCommand;
import com.tristankechlo.healthcommand.config.ConfigManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;


public class HealthCommandMain implements ModInitializer {

    public static final String MOD_ID = "healthcommand";

    @Override
    public void onInitialize() {
        // setup configs
        ServerLifecycleEvents.SERVER_STARTING.register((server) -> {
            ConfigManager.loadAndVerifyConfig(FabricLoader.getInstance().getConfigDir());
        });

        // register commands
        CommandRegistrationCallback.EVENT.register((dispatcher, environment) -> {
            ModCommand.register(dispatcher);
            HealthCommand.register(dispatcher);
        });
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics;

import com.spektrsoyuz.basics.command.player.*;
import com.spektrsoyuz.basics.controller.*;
import com.spektrsoyuz.basics.listener.PlayerListener;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class.
 *
 * @since 1.0.0
 */
public final class BasicsPlugin extends JavaPlugin {

    @Getter
    private final ConfigController configController = new ConfigController(this);

    // Called when this plugin is enabled
    @Override
    public void onEnable() {
        this.configController.init();

        this.registerCommands();
        this.registerListeners();
    }

    // Called when this plugin is disabled
    @Override
    public void onDisable() {

    }

    // Registers commands
    private void registerCommands() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands registrar = event.registrar();

            // Player commands
            new FlyCommand(this).register(registrar);
            new HealCommand(this).register(registrar);
            new PingCommand(this).register(registrar);
        });
    }

    // Registers listeners
    private void registerListeners() {
        new PlayerListener(this).register();
    }

}
/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics;

import com.spektrsoyuz.basics.controller.*;
import com.spektrsoyuz.basics.listener.PlayerListener;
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

    }

    // Registers listeners
    private void registerListeners() {
        new PlayerListener(this).register();
    }

}
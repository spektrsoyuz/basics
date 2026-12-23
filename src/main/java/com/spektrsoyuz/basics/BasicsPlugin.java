/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics;

import com.spektrsoyuz.basics.command.CommandManager;
import com.spektrsoyuz.basics.config.ConfigManager;
import com.spektrsoyuz.basics.player.PlayerManager;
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
    private CommandManager commandManager;
    @Getter
    private ConfigManager configManager;
    @Getter
    private PlayerManager playerManager;

    // Called when this plugin is enabled
    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.init();

        this.playerManager = new PlayerManager(this);

        this.commandManager = new CommandManager(this);
        this.commandManager.registerCommands();

        this.registerListeners();
    }

    // Called when this plugin is disabled
    @Override
    public void onDisable() {

    }

    // Registers listeners
    private void registerListeners() {
        new PlayerListener(this).register();
    }

}
/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics;

import com.spektrsoyuz.basics.command.item.*;
import com.spektrsoyuz.basics.command.player.*;
import com.spektrsoyuz.basics.command.spawn.*;
import com.spektrsoyuz.basics.config.ConfigManager;
import com.spektrsoyuz.basics.player.*;
import com.spektrsoyuz.basics.listener.PlayerListener;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.Getter;
import org.bukkit.GameMode;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class.
 *
 * @since 1.0.0
 */
public final class BasicsPlugin extends JavaPlugin {

    @Getter
    private final ConfigManager configManager = new ConfigManager(this);
    @Getter
    private final PlayerManager playerManager = new PlayerManager(this);

    // Called when this plugin is enabled
    @Override
    public void onEnable() {
        this.configManager.init();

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

            // Item commands
            new EnchantCommand(this).register(registrar);
            new ItemCommand(this).register(registrar);
            new PlayerHeadCommand(this).register(registrar);
            new RecolorCommand(this).register(registrar);
            new RenameCommand(this).register(registrar);
            new RepairCommand(this).register(registrar);
            new UnbreakableCommand(this).register(registrar);
            new UnenchantCommand(this).register(registrar);

            // Player commands
            new BackCommand(this).register(registrar);
            new FeedCommand(this).register(registrar);
            new FlyCommand(this).register(registrar);
            new GameModeCommand(this).register(registrar);
            new GameModeSingleCommand(
                    this,
                    "gma",
                    GameMode.ADVENTURE,
                    Permission.COMMAND_GAMEMODE_ADVENTURE
            ).register(registrar);
            new GameModeSingleCommand(
                    this,
                    "gmc",
                    GameMode.CREATIVE,
                    Permission.COMMAND_GAMEMODE_CREATIVE
            ).register(registrar);
            new GameModeSingleCommand(
                    this,
                    "gms",
                    GameMode.SURVIVAL,
                    Permission.COMMAND_GAMEMODE_SURVIVAL
            ).register(registrar);
            new GameModeSingleCommand(
                    this,
                    "gmsp",
                    GameMode.SPECTATOR,
                    Permission.COMMAND_GAMEMODE_SPECTATOR
            ).register(registrar);
            new HatCommand(this).register(registrar);
            new HealCommand(this).register(registrar);
            new JumpCommand(this).register(registrar);
            new PingCommand(this).register(registrar);
            new SpeedCommand(this).register(registrar);
            new TopCommand(this).register(registrar);

            // Spawn commands
            new SetSpawnCommand(this).register(registrar);
            new SpawnCommand(this).register(registrar);
        });
    }

    // Registers listeners
    private void registerListeners() {
        new PlayerListener(this).register();
    }

}
/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.command.fawe.ReplaceBlockCommand;
import com.spektrsoyuz.basics.command.inventory.*;
import com.spektrsoyuz.basics.command.item.*;
import com.spektrsoyuz.basics.command.player.*;
import com.spektrsoyuz.basics.command.spawn.*;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.event.inventory.InventoryType;

import java.util.List;

/**
 * Manager class for command registration.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class CommandManager {

    private final BasicsPlugin plugin;

    // Registers all commands
    public void registerCommands() {
        this.plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands registrar = event.registrar();

            // FAWE commands
            if (this.plugin.getServer().getPluginManager().isPluginEnabled("FastAsyncWorldEdit")) {
                this.plugin.getComponentLogger().info("FastAsyncWorldEdit is enabled, registering FAWE commands");

                new ReplaceBlockCommand(this.plugin).register(registrar);
            }

            this.registerInventoryCommands(registrar);
            this.registerItemCommands(registrar);
            this.registerPlayerCommands(registrar);

            // Register spawn commands
            if (this.plugin.getConfigManager().getPrimaryConfig().spawn().enabled()) {
                new SetSpawnCommand(this.plugin).register(registrar);
                new SpawnCommand(this.plugin).register(registrar);
            }
        });
    }

    // Registers inventory commands
    private void registerInventoryCommands(final Commands registrar) {
        new GenericInventoryCommand(
                this.plugin,
                "anvil",
                InventoryType.ANVIL,
                Permission.COMMAND_ANVIL,
                null
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "cartography-table",
                InventoryType.CARTOGRAPHY,
                Permission.COMMAND_CARTOGRAPHY_TABLE,
                List.of("cartography")
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "enchanting-table",
                InventoryType.ENCHANTING,
                Permission.COMMAND_ENCHANTING_TABLE,
                List.of("enchanting")
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "grindstone",
                InventoryType.GRINDSTONE,
                Permission.COMMAND_GRINDSTONE,
                null
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "loom",
                InventoryType.LOOM,
                Permission.COMMAND_LOOM,
                null
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "smithing-table",
                InventoryType.SMITHING,
                Permission.COMMAND_SMITHING_TABLE,
                List.of("smithing")
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "stonecutter",
                InventoryType.STONECUTTER,
                Permission.COMMAND_STONECUTTER,
                null
        ).register(registrar);
        new GenericInventoryCommand(
                this.plugin,
                "workbench",
                InventoryType.WORKBENCH,
                Permission.COMMAND_WORKBENCH,
                List.of("crafting-table", "crafting")
        ).register(registrar);

        new EnderChestCommand(this.plugin).register(registrar);
        new TrashCommand(this.plugin).register(registrar);
    }

    // Registers item commands
    private void registerItemCommands(final Commands registrar) {
        new EnchantCommand(this.plugin).register(registrar);
        new ItemCommand(this.plugin).register(registrar);
        new LoreCommand(this.plugin).register(registrar);
        new PlayerHeadCommand(this.plugin).register(registrar);
        new RecolorCommand(this.plugin).register(registrar);
        new RenameCommand(this.plugin).register(registrar);
        new RepairCommand(this.plugin).register(registrar);
        new UnbreakableCommand(this.plugin).register(registrar);
        new UnenchantCommand(this.plugin).register(registrar);
    }

    // Registers player commands
    private void registerPlayerCommands(final Commands registrar) {
        new BackCommand(this.plugin).register(registrar);
        new FeedCommand(this.plugin).register(registrar);
        new FlyCommand(this.plugin).register(registrar);
        new GameModeCommand(this.plugin).register(registrar);
        new GameModeSingleCommand(
                this.plugin,
                "gma",
                GameMode.ADVENTURE,
                Permission.COMMAND_GAMEMODE_ADVENTURE
        ).register(registrar);
        new GameModeSingleCommand(
                this.plugin,
                "gmc",
                GameMode.CREATIVE,
                Permission.COMMAND_GAMEMODE_CREATIVE
        ).register(registrar);
        new GameModeSingleCommand(
                this.plugin,
                "gms",
                GameMode.SURVIVAL,
                Permission.COMMAND_GAMEMODE_SURVIVAL
        ).register(registrar);
        new GameModeSingleCommand(
                this.plugin,
                "gmsp",
                GameMode.SPECTATOR,
                Permission.COMMAND_GAMEMODE_SPECTATOR
        ).register(registrar);
        new HatCommand(this.plugin).register(registrar);
        new HealCommand(this.plugin).register(registrar);
        new JumpCommand(this.plugin).register(registrar);
        new PingCommand(this.plugin).register(registrar);
        new SpeedCommand(this.plugin).register(registrar);
        new TopCommand(this.plugin).register(registrar);
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.inventory;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.util.List;

/**
 * Command class for a generic inventory command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class GenericInventoryCommand {

    private final BasicsPlugin plugin;
    private final String literal;
    private final InventoryType inventoryType;
    private final Permission permission;
    private final List<String> aliases;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal(this.literal)
                .requires(s -> this.permission.has(s.getSender()))
                .executes(this::execute)
                .build();

        final String description = "Open a " + this.inventoryType.toString() + " inventory";

        if (this.aliases != null && !(this.aliases.isEmpty())) {
            registrar.register(command, description, this.aliases);
        } else {
            registrar.register(command, description);
        }
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final Inventory inventory = this.plugin.getServer()
                .createInventory(player, this.inventoryType, this.inventoryType.defaultTitle());

        // Open the inventory
        player.openInventory(inventory);

        return Command.SINGLE_SUCCESS;
    }

}

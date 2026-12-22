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
import org.bukkit.inventory.Inventory;

import java.util.List;

/**
 * Command class for the /ender-chest command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class EnderChestCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("ender-chest")
                .requires(s -> Permission.COMMAND_ENDER_CHEST.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Open an Ender Chest inventory", List.of("echest", "ec"));
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final Inventory inventory = player.getEnderChest();

        // Open the inventory
        player.openInventory(inventory);

        return Command.SINGLE_SUCCESS;
    }

}

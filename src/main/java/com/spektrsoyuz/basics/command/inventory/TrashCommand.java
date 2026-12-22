/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.inventory;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

/**
 * Command class for the /trash command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class TrashCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("trash")
                .requires(s -> Permission.COMMAND_TRASH.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Open a Trash inventory");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final Component title = this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.inventory.trash",
                FormatUtils.UNRESTRICTED
        );

        final InventoryType type = InventoryType.CHEST;
        final Inventory inventory = this.plugin.getServer().createInventory(player, type, title);

        // Open the inventory
        player.openInventory(inventory);

        return Command.SINGLE_SUCCESS;
    }

}

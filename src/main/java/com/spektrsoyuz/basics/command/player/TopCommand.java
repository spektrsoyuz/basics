/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.model.Permission;
import com.spektrsoyuz.basics.utils.CommandUtils;
import com.spektrsoyuz.basics.utils.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Command class for the /top command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class TopCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("top")
                .requires(s -> Permission.COMMAND_TOP.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Teleport to the highest block");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final int x = (int) player.getX();
        final int z = (int) player.getZ();
        final Location location = player.getWorld().getHighestBlockAt(x, z).getLocation().add(0, 1, 0);

        location.setDirection(player.getLocation().getDirection());

        // Send message to player
        if (location.getY() > player.getLocation().getY()) {
            // Valid position
            player.teleportAsync(location).thenAccept(success -> {
                final String key = success
                        ? "command.player.top"
                        : "error.teleport.cancelled";

                // Send message to player
                player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                        player.locale(),
                        key,
                        FormatUtils.UNRESTRICTED
                ));
            });
        } else {
            // Invalid position
            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "error.teleport.invalid-location",
                    FormatUtils.UNRESTRICTED
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * Command class for the /back command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class BackCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("back")
                .requires(s -> Permission.COMMAND_BACK.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Teleport to a previous location");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final Location currentLocation = player.getLocation();

        // Attempt to teleport to the previous location
        this.plugin.getPlayerManager().getLocation(player.getUniqueId()).ifPresentOrElse(location -> {
            // Previous location found
            player.teleportAsync(location).thenAccept(success -> {
                if (success) {
                    // Teleport successful
                    this.plugin.getPlayerManager().addLocation(player.getUniqueId(), currentLocation);

                    player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                            player.locale(),
                            "command.player.back.teleport",
                            FormatUtils.UNRESTRICTED
                    ));
                } else {
                    // Teleport canceled
                    player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                            player.locale(),
                            "error.teleport.cancelled",
                            FormatUtils.UNRESTRICTED
                    ));
                }
            });
        }, () -> {
            // No previous location
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "command.player.back.none",
                    FormatUtils.UNRESTRICTED
            ));
        });

        return Command.SINGLE_SUCCESS;
    }

}

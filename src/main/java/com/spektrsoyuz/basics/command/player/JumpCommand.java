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
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

/**
 * Command class for the /jump command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class JumpCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("jump")
                .requires(s -> Permission.COMMAND_JUMP.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Teleport to a target block");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        // Get top location
        final Block targetBlock = player.getTargetBlockExact(100);

        if (targetBlock != null) {
            // Target block found
            final Location location = targetBlock.getLocation().add(0, 1, 0);

            location.setDirection(player.getLocation().getDirection());

            // Teleport player to block
            player.teleportAsync(location, PlayerTeleportEvent.TeleportCause.COMMAND).thenAccept(success -> {
                final String key = success
                        ? "command.player.jump"
                        : "error.teleport.cancelled";

                // Send message to player
                player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                        player.locale(),
                        key,
                        FormatUtils.UNRESTRICTED
                ));
            });
        } else {
            // No target block
            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "error.teleport.invalid-location",
                    FormatUtils.UNRESTRICTED
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

}

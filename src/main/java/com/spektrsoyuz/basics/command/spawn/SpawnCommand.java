/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.spawn;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

/**
 * Command class for the /spawn command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class SpawnCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("spawn")
                .requires(s -> Permission.COMMAND_SPAWN.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Teleport to the spawn location");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        // Attempt to deserialize spawn location
        this.plugin.getConfigManager().getSpawnLocation().ifPresentOrElse(location -> {
            // Spawn location found, check if world exists
            if (location.getWorld() == null) {
                // Location does not exist
                player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                        player.locale(),
                        "error.invalid-spawn-location",
                        FormatUtils.UNRESTRICTED
                ));
            } else {
                // Attempt to teleport player to spawn
                this.plugin.getPlayerManager().teleportAsync(player, location, PlayerTeleportEvent.TeleportCause.COMMAND).thenAccept(success -> {
                    final String key = success
                            ? "command.spawn.spawn"
                            : "error.teleport-cancelled";

                    // Send message to player
                    player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                            player.locale(),
                            key,
                            FormatUtils.UNRESTRICTED
                    ));
                });
            }
        }, () -> {
            // Spawn location is undefined
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "command.spawn.spawn-undefined",
                    FormatUtils.UNRESTRICTED
            ));

            if (Permission.COMMAND_SPAWN_SET.has(player)) {
                // Send define message to player
                player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                        player.locale(),
                        "command.spawn.spawn-define",
                        FormatUtils.UNRESTRICTED
                ));
            }
        });

        return Command.SINGLE_SUCCESS;
    }

}

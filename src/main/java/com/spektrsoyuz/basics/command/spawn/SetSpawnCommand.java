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
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.text.DecimalFormat;
import java.text.NumberFormat;

/**
 * Command class for the /setspawn command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class SetSpawnCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("setspawn")
                .requires(s -> Permission.COMMAND_SPAWN_SET.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Set the server spawn location");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final Location location = player.getLocation();

        final NumberFormat formatter = DecimalFormat.getInstance(player.locale());

        // Set spawn location
        this.plugin.getConfigManager().setSpawnLocation(player.getLocation());

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.spawn.spawn-set",
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("world", location.getWorld().getName()),
                Placeholder.parsed("x", formatter.format(location.x())),
                Placeholder.parsed("y", formatter.format(location.y())),
                Placeholder.parsed("z", formatter.format(location.z())),
                Placeholder.parsed("yaw", formatter.format(location.getYaw())),
                Placeholder.parsed("pitch", formatter.format(location.getPitch()))
        ));

        // Teleport player to the new spawn location
        player.teleportAsync(location, PlayerTeleportEvent.TeleportCause.COMMAND);

        return Command.SINGLE_SUCCESS;
    }

}
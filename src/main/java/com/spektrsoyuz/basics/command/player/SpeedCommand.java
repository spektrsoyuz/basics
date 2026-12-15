/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.model.Permission;
import com.spektrsoyuz.basics.utils.CommandUtils;
import com.spektrsoyuz.basics.utils.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;

/**
 * Command class for the /speed command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class SpeedCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("speed")
                .requires(s -> Permission.COMMAND_SPEED.has(s.getSender()))
                .then(Commands.argument("value", DoubleArgumentType.doubleArg(0, 10))
                        .executes(this::execute))
                .then(Commands.literal("@reset")
                        .executes(this::executeReset))
                .build();

        registrar.register(command, "Set your speed");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final DecimalFormat format = new DecimalFormat("0.#");
        final double value = ctx.getArgument("value", Double.class);
        final String displayedValue = format.format(value);

        // Check if the player is flying
        if (player.isFlying()) {
            // Set flight speed
            player.setFlySpeed((float) (value / 10));

            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "command.player.speed.fly",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("value", displayedValue)
            ));
        } else {
            // Set walk speed
            final double newValue = scaleValue(value);
            player.setWalkSpeed((float) newValue);

            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "command.player.speed.walk",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("value", displayedValue)
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

    // Executes the '@reset' sub-command
    private int executeReset(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        // Check if the player is flying
        if (player.isFlying()) {
            // Reset flight speed
            player.setFlySpeed(0.1f);

            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "command.player.speed.fly-reset",
                    FormatUtils.UNRESTRICTED
            ));
        } else {
            // Reset walk speed
            player.setWalkSpeed(0.2f);

            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "command.player.speed.walk-reset",
                    FormatUtils.UNRESTRICTED
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

    // Scales a double value using a log function
    private double scaleValue(final double value) {
        if (value == 0) return 0;

        return 0.2 * Math.pow(value, Math.log10(5.0));
    }

}

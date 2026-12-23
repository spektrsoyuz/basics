/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.Permission;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Command class for the /fly command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class FlyCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("fly")
                .requires(s -> Permission.COMMAND_FLY.has(s.getSender()))
                .then(Commands.argument("player", ArgumentTypes.players())
                        .requires(s -> Permission.COMMAND_FLY_OTHER.has(s.getSender()))
                        .executes(this::executeOther))
                .executes(this::executeSelf)
                .build();

        registrar.register(command, "Toggle player flight");
    }

    // Executes the command for the sender
    private int executeSelf(final CommandContext<CommandSourceStack> ctx) {
        final CommandSourceStack source = ctx.getSource();

        // Resolve player
        final Player player = CommandUtils.getPlayerSender(this.plugin, source);
        if (player == null) {
            return 0;
        }

        this.execute(player);
        return Command.SINGLE_SUCCESS;
    }

    // Executes the command for target players
    private int executeOther(final CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        final CommandSender sender = ctx.getSource().getSender();
        final List<Player> targets = ctx.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource());

        if (targets.isEmpty()) {
            // No players were resolved
            return 0;
        }

        for (final Player target : targets) {
            // Execute command for each target player
            this.execute(target);
        }

        // Send message to sender
        final Player target = targets.getFirst();
        final String translationKey = targets.size() == 1
                ? target.getAllowFlight()
                ? "command.player.fly.enable-other"
                : "command.player.fly.disable-other"
                : "command.player.fly.multiple";

        sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                CommandUtils.resolveLocale(this.plugin, sender),
                translationKey,
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("player", target.getName()),
                Placeholder.parsed("count", String.valueOf(targets.size()))
        ));

        return Command.SINGLE_SUCCESS;
    }

    // Toggles flight for a player
    private void execute(final Player target) {
        // Toggle flight
        target.setAllowFlight(!(target.getAllowFlight()));
        target.setFlying(target.getAllowFlight());

        final String translationKey = target.getAllowFlight()
                ? "command.player.fly.enable"
                : "command.player.fly.disable";

        // Send message to target
        target.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                target.locale(),
                translationKey,
                FormatUtils.UNRESTRICTED
        ));
    }

}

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
 * Command class for the /feed command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class FeedCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("feed")
                .requires(s -> Permission.COMMAND_FEED.has(s.getSender()))
                .then(Commands.argument("player", ArgumentTypes.players())
                        .requires(s -> Permission.COMMAND_FEED_OTHER.has(s.getSender()))
                        .executes(this::executeOther))
                .executes(this::executeSelf)
                .build();

        registrar.register(command, "Restore your hunger");
    }

    // Executes the command for the sender
    private int executeSelf(final CommandContext<CommandSourceStack> ctx) {
        final CommandSourceStack source = ctx.getSource();

        // Resolve player
        final Player player = CommandUtils.getPlayerSender(this.plugin, source);
        if (player == null) {
            return 0;
        }

        this.execute(player, player);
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
            this.execute(sender, target);
        }

        // Send message to sender
        final String translationKey = targets.size() == 1
                ? "command.player.feed.other"
                : "command.player.feed.multiple";

        sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                CommandUtils.resolveLocale(this.plugin, sender),
                translationKey,
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("player", targets.getFirst().getName()),
                Placeholder.parsed("count", String.valueOf(targets.size()))
        ));

        return Command.SINGLE_SUCCESS;
    }

    // Restores a player's food level
    private void execute(final CommandSender sender,
                         final Player target) {
        // Restore player to max food level
        target.setFoodLevel(20);
        target.setSaturation(20);

        // Send message to target
        if (sender != target) {
            target.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    target.locale(),
                    "command.player.feed.self",
                    FormatUtils.UNRESTRICTED
            ));
        }
    }

}
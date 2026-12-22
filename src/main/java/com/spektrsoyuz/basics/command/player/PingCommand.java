/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.command.suggestion.PlayerSuggestionProvider;
import com.spektrsoyuz.basics.util.Permission;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

/**
 * Command class for the /ping command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class PingCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("ping")
                .requires(s -> Permission.COMMAND_PING.has(s.getSender()))
                .then(Commands.argument("player", StringArgumentType.word())
                        .requires(s -> Permission.COMMAND_PING_OTHER.has(s.getSender()))
                        .suggests(new PlayerSuggestionProvider(this.plugin, false))
                        .executes(this::executeOther))
                .executes(this::executeSelf)
                .build();

        registrar.register(command, "View your ping", List.of("latency"));
    }

    // Executes the command for the sender
    private int executeSelf(final CommandContext<CommandSourceStack> ctx) {
        final CommandSourceStack source = ctx.getSource();

        // Resolve player
        final Player player = CommandUtils.getPlayerSender(this.plugin, source);
        if (player == null) {
            return 0;
        }

        return this.execute(source.getSender(), player, true);
    }

    // Executes the command for a target
    private int executeOther(final CommandContext<CommandSourceStack> ctx) {
        final CommandSender sender = ctx.getSource().getSender();
        final Locale senderLocale = CommandUtils.resolveLocale(this.plugin, sender);

        // Resolve target player
        final Player target = CommandUtils.getPlayerTarget(this.plugin, ctx, senderLocale, "player");
        if (target == null) {
            return 0;
        }

        return this.execute(sender, target, false);
    }

    // Executes the command
    private int execute(final CommandSender sender,
                        final Player target,
                        final boolean self) {
        final String ping = String.valueOf(target.getPing());
        final Locale locale = CommandUtils.resolveLocale(this.plugin, sender);

        if (self) {
            // Send message to sender
            sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    locale,
                    "command.player.ping.self",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("ping", ping)
            ));
        } else {
            // Send message to sender
            sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    locale,
                    "command.player.ping.other",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("player", target.getName()),
                    Placeholder.parsed("ping", ping)
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

}
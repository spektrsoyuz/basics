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
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Command class for a single gamemode command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class GameModeSingleCommand {

    private final BasicsPlugin plugin;
    private final String literal;
    private final GameMode gameMode;
    private final Permission permission;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal(this.literal)
                .requires(s -> this.permission.has(s.getSender()))
                .then(Commands.argument("player", StringArgumentType.word())
                        .requires(s -> Permission.COMMAND_GAMEMODE_OTHER.has(s.getSender()))
                        .suggests(new PlayerSuggestionProvider(this.plugin, false))
                        .executes(this::executeOther))
                .executes(this::executeSelf)
                .build();

        registrar.register(command, "Set a player's gamemode to " + this.gameMode.toString());
    }

    // Executes the command for the player
    private int executeSelf(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        // Set player gamemode
        this.plugin.getPlayerManager().setGameMode(player, player, this.gameMode, player.locale());

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command for a target player
    private int executeOther(final CommandContext<CommandSourceStack> ctx) {
        final CommandSender sender = ctx.getSource().getSender();
        final Locale senderLocale = CommandUtils.resolveLocale(this.plugin, sender);

        final Player targetPlayer = CommandUtils.getPlayerTarget(this.plugin, ctx, senderLocale, "player");
        if (targetPlayer == null) return 0;

        // Set target player gamemode
        this.plugin.getPlayerManager().setGameMode(sender, targetPlayer, this.gameMode, senderLocale);

        return Command.SINGLE_SUCCESS;
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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

import java.util.List;
import java.util.Locale;

/**
 * Command class for the /gamemode command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class GameModeCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("gamemode")
                .requires(s -> Permission.COMMAND_GAMEMODE.has(s.getSender()))
                .then(this.getGamemodeLiteral(GameMode.ADVENTURE, Permission.COMMAND_GAMEMODE_ADVENTURE))
                .then(this.getGamemodeLiteral(GameMode.CREATIVE, Permission.COMMAND_GAMEMODE_CREATIVE))
                .then(this.getGamemodeLiteral(GameMode.SURVIVAL, Permission.COMMAND_GAMEMODE_SURVIVAL))
                .then(this.getGamemodeLiteral(GameMode.SPECTATOR, Permission.COMMAND_GAMEMODE_SPECTATOR))
                .build();

        registrar.register(command, "Set a player's gamemode", List.of("gm"));
    }

    // Returns a literal argument builder for a gamemode
    private LiteralArgumentBuilder<CommandSourceStack> getGamemodeLiteral(final GameMode gameMode,
                                                                          final Permission permission) {
        return Commands.literal(gameMode.toString().toLowerCase())
                .requires(s -> permission.has(s.getSender()))
                .then(Commands.argument("player", StringArgumentType.word())
                        .requires(s -> Permission.COMMAND_GAMEMODE_OTHER.has(s.getSender()))
                        .suggests(new PlayerSuggestionProvider(this.plugin, false))
                        .executes(ctx -> this.executeOther(ctx, gameMode)))
                .executes(ctx -> this.executeSelf(ctx, gameMode));
    }

    // Executes the command
    private int executeSelf(final CommandContext<CommandSourceStack> ctx,
                            final GameMode gameMode) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        // Set player gamemode
        this.plugin.getPlayerManager().setGameMode(player, player, gameMode, player.locale());

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command for a target player
    private int executeOther(final CommandContext<CommandSourceStack> ctx,
                             final GameMode gameMode) {
        final CommandSender sender = ctx.getSource().getSender();
        final Locale senderLocale = CommandUtils.resolveLocale(this.plugin, sender);

        final Player targetPlayer = CommandUtils.getPlayerTarget(this.plugin, ctx, senderLocale, "player");
        if (targetPlayer == null) return 0;

        // Set player gamemode
        this.plugin.getPlayerManager().setGameMode(sender, targetPlayer, gameMode, senderLocale);

        return Command.SINGLE_SUCCESS;
    }

}

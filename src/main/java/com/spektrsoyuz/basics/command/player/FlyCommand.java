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

import java.util.Locale;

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
                .then(Commands.argument("player", StringArgumentType.word())
                        .requires(s -> Permission.COMMAND_FLY_OTHER.has(s.getSender()))
                        .suggests(new PlayerSuggestionProvider(this.plugin, false))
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

        return this.execute(source.getSender(), player);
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

        return this.execute(sender, target);
    }

    // Executes the command
    private int execute(final CommandSender sender,
                        final Player target) {
        // Toggle flight
        target.setAllowFlight(!(target.getAllowFlight()));
        target.setFlying(target.getAllowFlight());

        final String targetKey = target.getAllowFlight()
                ? "command.player.fly.enable"
                : "command.player.fly.disable";

        // Send message to target
        target.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                target.locale(),
                targetKey,
                FormatUtils.UNRESTRICTED
        ));

        if (!(sender.equals(target))) {
            // Send message to sender
            final String senderKey = targetKey + "-other";

            sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    CommandUtils.resolveLocale(this.plugin, sender),
                    senderKey,
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("player", target.getName())
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

}

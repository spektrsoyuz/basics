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
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Command class for the /heal command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class HealCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("heal")
                .requires(s -> Permission.COMMAND_HEAL.has(s.getSender()))
                .then(Commands.argument("player", StringArgumentType.word())
                        .requires(s -> Permission.COMMAND_HEAL_OTHER.has(s.getSender()))
                        .suggests(new PlayerSuggestionProvider(this.plugin, false))
                        .executes(this::executeOther))
                .executes(this::executeSelf)
                .build();

        registrar.register(command, "Restore your health");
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

    // Helper method to execute the command
    private int execute(final CommandSender sender,
                        final Player target) {
        final AttributeInstance attribute = target.getAttribute(Attribute.MAX_HEALTH);
        if (attribute == null) {
            return 0;
        }

        // Heal player to max health
        target.setHealth(attribute.getValue());

        // Send message to target
        target.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                target.locale(),
                "command.player.heal.self",
                FormatUtils.UNRESTRICTED
        ));

        if (!(sender.equals(target))) {
            // Send message to sender
            sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    CommandUtils.resolveLocale(this.plugin, sender),
                    "command.player.heal.other",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("player", target.getName())
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

}
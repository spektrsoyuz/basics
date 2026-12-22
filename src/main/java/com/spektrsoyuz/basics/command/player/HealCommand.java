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
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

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
                .then(Commands.argument("player", ArgumentTypes.players())
                        .requires(s -> Permission.COMMAND_HEAL_OTHER.has(s.getSender()))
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

        return this.execute(player, player);
    }

    // Executes the command for target players
    private int executeOther(final CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        final CommandSender sender = ctx.getSource().getSender();
        final List<Player> targets = ctx.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource());

        if (targets.isEmpty()) {
            // No players were resolved
            return 0;
        }

        int healed = 0;
        for (final Player target : targets) {
            // Execute command for each target player
            healed += this.execute(sender, target);
        }

        final String translationKey = healed == 1
                ? "command.player.heal.other"
                : "command.player.heal.multiple";

        // Send message to sender
        sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                CommandUtils.resolveLocale(this.plugin, sender),
                translationKey,
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("player", targets.getFirst().getName()),
                Placeholder.parsed("count", String.valueOf(healed))
        ));

        return Command.SINGLE_SUCCESS;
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
        if (sender != target) {
            target.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    target.locale(),
                    "command.player.heal.self",
                    FormatUtils.UNRESTRICTED
            ));
        }

        return Command.SINGLE_SUCCESS;
    }

}
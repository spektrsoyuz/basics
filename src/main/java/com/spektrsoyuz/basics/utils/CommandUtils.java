/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.utils;

import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.Constants;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

/**
 * Utility class for command execution.
 *
 * @since 1.0.0
 */
public final class CommandUtils {

    // Resolves the locale for a sender
    public static Locale resolveLocale(final CommandSender sender) {
        return sender instanceof Player player
                ? player.locale()
                : Constants.DEFAULT_LOCALE;
    }

    // Returns a Player sender
    public static Player getPlayerSender(final BasicsPlugin plugin,
                                         final CommandSourceStack source) {
        final CommandSender sender = source.getSender();

        // Verify the sender is a player
        if (!(sender instanceof Player player)) {
            // Send error message
            sender.sendMessage(plugin.getConfigController().getMessages().getComponent(
                    "error.command.sender-not-player",
                    FormatUtils.UNRESTRICTED
            ));
            return null;
        }

        return player;
    }

    // Returns a Player target
    public static Player getPlayerTarget(final BasicsPlugin plugin,
                                         final CommandContext<CommandSourceStack> ctx,
                                         final Locale locale,
                                         final String argumentName) {
        final CommandSender sender = ctx.getSource().getSender();

        final String targetName = ctx.getArgument(argumentName, String.class);
        final Player targetPlayer = plugin.getServer().getPlayer(targetName);

        // Check if player is online
        if (targetPlayer == null) {
            // Send error message
            sender.sendMessage(plugin.getConfigController().getMessages().getComponent(
                    locale,
                    "error.command.player-not-found",
                    FormatUtils.UNRESTRICTED
            ));
            return null;
        }

        return targetPlayer;
    }

    // Returns the ItemStack in the main hand slot
    public static ItemStack getItemInMainHand(final BasicsPlugin plugin,
                                              final Player player) {
        final ItemStack itemStack = player.getInventory().getItemInMainHand();

        // Verify the player is holding an item
        if (itemStack.getType().isAir()) {
            // Send error message
            player.sendMessage(plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "error.command.no-item-main-hand",
                    FormatUtils.UNRESTRICTED
            ));
            return null;
        }

        return itemStack;
    }

}

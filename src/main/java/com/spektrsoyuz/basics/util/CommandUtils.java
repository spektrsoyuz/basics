/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.util;

import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * Utility class for command execution.
 *
 * @since 1.0.0
 */
public final class CommandUtils {

    // Resolves the locale for a sender
    public static Locale resolveLocale(final BasicsPlugin plugin,
                                       final CommandSender sender) {
        return sender instanceof Player player
                ? player.locale()
                : plugin.getConfigManager().getPrimaryConfig().getDefaultLocale();
    }

    // Returns a Player sender
    public static Player getPlayerSender(final BasicsPlugin plugin,
                                         final CommandSourceStack source) {
        final CommandSender sender = source.getSender();

        // Verify the sender is a player
        if (!(sender instanceof Player player)) {
            // Send error message
            sender.sendMessage(plugin.getConfigManager().getMessages().getComponent(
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
            sender.sendMessage(plugin.getConfigManager().getMessages().getComponent(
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
            player.sendMessage(plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.command.no-item-main-hand",
                    FormatUtils.UNRESTRICTED
            ));
            return null;
        }

        return itemStack;
    }

    // Returns an Enchantment from a command argument
    @SuppressWarnings("unchecked")
    public static Enchantment getEnchantment(final BasicsPlugin plugin,
                                             final ItemStack itemStack,
                                             final CommandContext<CommandSourceStack> ctx) {
        final CommandSender sender = ctx.getSource().getSender();

        final Locale locale = sender instanceof Player player
                ? player.locale()
                : plugin.getConfigManager().getPrimaryConfig().getDefaultLocale();

        // Check if enchantment is valid
        final TypedKey<@NotNull Enchantment> key = ctx.getArgument("enchantment", TypedKey.class);
        final Enchantment enchantment = RegistryAccess.registryAccess().getRegistry(key.registryKey()).get(key);

        if (enchantment == null) {
            // Enchantment is invalid
            sender.sendMessage(plugin.getConfigManager().getMessages().getComponent(
                    locale,
                    "error.command.invalid-enchantment",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.component("item", Component.translatable(itemStack)
                            .hoverEvent(itemStack.asHoverEvent(s -> s)))
            ));

            return null;
        }

        return enchantment;
    }

}

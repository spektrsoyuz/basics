/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.item;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.registry.RegistryKey;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Command class for the /unenchant command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class UnenchantCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("unenchant")
                .requires(s -> Permission.COMMAND_UNENCHANT.has(s.getSender()))
                .then(Commands.argument("enchantment", ArgumentTypes.resourceKey(RegistryKey.ENCHANTMENT))
                        .executes(this::executeArgs))
                .executes(this::execute)
                .build();

        registrar.register(command, "Unenchant an item");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Remove enchantments from item
        itemStack.removeEnchantments();

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.unenchant.all",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(showItem -> showItem)))
        ));

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command with arguments
    private int executeArgs(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        final Enchantment enchantment = CommandUtils.getEnchantment(this.plugin, itemStack, ctx);
        if (enchantment == null) return 0;

        // Remove enchantment from item
        final int level = itemStack.getEnchantmentLevel(enchantment);
        itemStack.removeEnchantment(enchantment);

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.unenchant.single",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("enchantment", enchantment.displayName(level).style(Style.empty())),
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(showItem -> showItem)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

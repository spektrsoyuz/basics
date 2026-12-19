/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.item;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.model.Permission;
import com.spektrsoyuz.basics.utils.CommandUtils;
import com.spektrsoyuz.basics.utils.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.datacomponent.DataComponentTypes;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Command class for the /rename command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class RenameCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("rename")
                .requires(s -> Permission.COMMAND_RENAME.has(s.getSender()))
                .then(Commands.argument("name", StringArgumentType.greedyString())
                        .executes(this::executeSet))
                .then(Commands.literal("@reset")
                        .executes(this::executeReset))
                .build();

        registrar.register(command, "Rename an item");
    }

    // Executes the command with a string argument
    private int executeSet(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Set item name
        final String name = ctx.getArgument("name", String.class);
        final Component component = FormatUtils.STANDARD.deserialize(name)
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);

        itemStack.setData(DataComponentTypes.CUSTOM_NAME, component);

        // Send message to player
        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                "command.item.rename.set",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("name", component),
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(s -> s)))
        ));

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command with the '@reset' argument
    private int executeReset(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Reset item name
        itemStack.resetData(DataComponentTypes.CUSTOM_NAME);

        // Send message to player
        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                "command.item.rename.reset",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(s -> s)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

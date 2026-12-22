/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.item;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.command.suggestion.LoreSuggestionProvider;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Command class for the /lore command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class LoreCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("lore")
                .requires(s -> Permission.COMMAND_LORE.has(s.getSender()))
                .then(Commands.literal("set")
                        .then(Commands.argument("line", IntegerArgumentType.integer(0))
                                .suggests(new LoreSuggestionProvider())
                                .then(Commands.argument("lore", StringArgumentType.greedyString())
                                        .executes(this::executeSet))))
                .then(Commands.literal("add")
                        .then(Commands.argument("lore", StringArgumentType.greedyString())
                                .executes(this::executeAdd)))
                .then(Commands.literal("remove")
                        .then(Commands.argument("line", IntegerArgumentType.integer(0))
                                .suggests(new LoreSuggestionProvider())
                                .executes(this::executeRemove)))
                .then(Commands.literal("reset")
                        .executes(this::executeReset))
                .build();

        registrar.register(command, "Set the lore of a held item");
    }

    // Executes the command the argument 'set'
    private int executeSet(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Resolve the item lore
        final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);
        final Component newLine = FormatUtils.STANDARD.deserialize(ctx.getArgument("lore", String.class))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.NOT_SET)
                .colorIfAbsent(NamedTextColor.WHITE);

        final int line = ctx.getArgument("line", Integer.class);

        if (itemLore != null) {
            // Lore data component exists on item
            final List<Component> lines = new ArrayList<>(itemLore.lines());

            try {
                lines.set(line, newLine);
            } catch (final IndexOutOfBoundsException e) {
                player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                        player.locale(),
                        "command.item.lore.invalid",
                        FormatUtils.UNRESTRICTED,
                        Placeholder.parsed("line", String.valueOf(line)))
                );
                return 0;
            }

            final ItemLore newItemLore = ItemLore.lore(lines);
            itemStack.setData(DataComponentTypes.LORE, newItemLore);

            // Send message to player
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "command.item.lore.set",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("line", String.valueOf(line))
            ));
        } else {
            // No lore data component
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "command.item.lore.invalid",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("line", String.valueOf(line))
            ));

            return 0;
        }

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command the argument 'add'
    private int executeAdd(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Resolve the item lore
        final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);
        final Component newLine = FormatUtils.STANDARD.deserialize(ctx.getArgument("lore", String.class))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.NOT_SET)
                .colorIfAbsent(NamedTextColor.WHITE);

        if (itemLore != null) {
            // Lore data component exists on item
            final List<Component> lines = new ArrayList<>(itemLore.lines());
            lines.add(newLine);

            final ItemLore newItemLore = ItemLore.lore(lines);
            itemStack.setData(DataComponentTypes.LORE, newItemLore);
        } else {
            // No lore data component
            final ItemLore newItemLore = ItemLore.lore(List.of(newLine));
            itemStack.setData(DataComponentTypes.LORE, newItemLore);
        }

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.lore.add",
                FormatUtils.UNRESTRICTED
        ));

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command the argument 'remove'
    private int executeRemove(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Resolve the item lore
        final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);
        final int line = ctx.getArgument("line", Integer.class);

        if (itemLore != null) {
            // Lore data component exists on item
            final List<Component> lines = new ArrayList<>(itemLore.lines());

            try {
                lines.remove(line);
            } catch (final IndexOutOfBoundsException e) {
                player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                        player.locale(),
                        "command.item.lore.invalid",
                        FormatUtils.UNRESTRICTED,
                        Placeholder.parsed("line", String.valueOf(line))
                ));

                return 0;
            }

            final ItemLore newItemLore = ItemLore.lore(lines);
            itemStack.setData(DataComponentTypes.LORE, newItemLore);

            // Send message to player
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "command.item.lore.remove",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("line", String.valueOf(line))
            ));
        } else {
            // No lore data component
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "command.item.lore.invalid",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("line", String.valueOf(line))
            ));

            return 0;
        }

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command the argument 'reset'
    private int executeReset(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Reset the data component
        itemStack.resetData(DataComponentTypes.LORE);

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.lore-reset",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(s -> s)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.item;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;
import java.util.Map;

/**
 * Command class for the /item command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class ItemCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("item")
                .requires(s -> Permission.COMMAND_ITEM.has(s.getSender()))
                .then(Commands.argument("item", ArgumentTypes.itemStack())
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 64))
                                .executes(this::executeMultiple))
                        .executes(this::executeSingle))
                .build();

        registrar.register(command, "Give yourself an item", List.of("i"));
    }

    // Executes the command with no arguments
    private int executeSingle(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = ctx.getArgument("item", ItemStack.class);
        itemStack.setAmount(1);

        // Give item to player
        return this.execute(player, itemStack);
    }

    // Executes the command with the 'amount' argument
    private int executeMultiple(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = ctx.getArgument("item", ItemStack.class);
        final int amount = ctx.getArgument("amount", Integer.class);
        itemStack.setAmount(amount);

        // Give item to player
        return this.execute(player, itemStack);
    }

    // Gives an item to a player
    private int execute(final Player player,
                        final ItemStack itemStack) {
        // Add item to player inventory
        final PlayerInventory inventory = player.getInventory();
        final Map<Integer, ItemStack> remaining = inventory.addItem(itemStack);

        if (!(remaining.isEmpty())) {
            // Player inventory is full
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.inventory.full",
                    FormatUtils.UNRESTRICTED
            ));
            return 0;
        }

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.item",
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("amount", String.valueOf(itemStack.getAmount())),
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(showItem -> showItem)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

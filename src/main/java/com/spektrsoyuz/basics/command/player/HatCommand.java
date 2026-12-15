/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.model.Permission;
import com.spektrsoyuz.basics.utils.CommandUtils;
import com.spektrsoyuz.basics.utils.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Command class for the /hat command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class HatCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("hat")
                .requires(s -> Permission.COMMAND_HAT.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Wear an item as your hat");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        final PlayerInventory inventory = player.getInventory();
        final ItemStack helmet = inventory.getHelmet();

        // Swap helmet with item
        inventory.setItemInMainHand(helmet);
        inventory.setHelmet(itemStack);

        final String message = itemStack.getType().isAir()
                ? "command.player.hat.empty"
                : "command.player.hat.equip";

        // Send message to player
        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                message,
                FormatUtils.UNRESTRICTED,
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(s -> s)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

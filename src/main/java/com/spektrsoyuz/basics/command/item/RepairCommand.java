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
import io.papermc.paper.datacomponent.DataComponentTypes;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Command class for the /repair command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class RepairCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("repair")
                .requires(s -> Permission.COMMAND_REPAIR.has(s.getSender()))
                .executes(this::execute)
                .build();

        registrar.register(command, "Repair an item");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        // Reset damage data type for item
        itemStack.resetData(DataComponentTypes.DAMAGE);

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.repair",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(s -> s)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

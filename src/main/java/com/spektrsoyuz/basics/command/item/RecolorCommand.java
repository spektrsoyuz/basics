/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.item;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.model.Permission;
import com.spektrsoyuz.basics.utils.CommandUtils;
import com.spektrsoyuz.basics.utils.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

/**
 * Command class for the /recolor command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class RecolorCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("recolor")
                .requires(s -> Permission.COMMAND_RECOLOR.has(s.getSender()))
                .then(Commands.argument("color", ArgumentTypes.hexColor())
                        .executes(this::execute))
                .build();

        registrar.register(command, "Recolor an item");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        final TextColor textColor = ctx.getArgument("color", TextColor.class);
        final Color color = Color.fromRGB(textColor.value());

        // Check if item is colorable
        if (!(itemStack.getItemMeta() instanceof LeatherArmorMeta)) {
            // Item cannot be colored
            player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    player.locale(),
                    "command.item.recolor.uncolorable",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.component("item", Component.translatable(itemStack)
                            .hoverEvent(itemStack.asHoverEvent(s -> s)))
            ));
            return 0;
        }

        // Set item color
        itemStack.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(color));

        // Send message to player
        final Component component = Component.text(textColor.asHexString(), textColor);

        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                "command.item.recolor.set",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("color", component)
        ));

        return Command.SINGLE_SUCCESS;
    }

}

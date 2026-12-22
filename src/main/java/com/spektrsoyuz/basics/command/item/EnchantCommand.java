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
import io.papermc.paper.registry.RegistryKey;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Command class for the /enchant command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class EnchantCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("enchant")
                .requires(s -> Permission.COMMAND_ENCHANT.has(s.getSender()))
                .then(Commands.argument("enchantment", ArgumentTypes.resourceKey(RegistryKey.ENCHANTMENT))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 255))
                                .executes(ctx -> this.execute(ctx, ctx.getArgument("level", Integer.class))))
                        .executes(ctx -> this.execute(ctx, 1)))
                .build();

        registrar.register(command, "Enchant an item");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx,
                        final int level) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final ItemStack itemStack = CommandUtils.getItemInMainHand(this.plugin, player);
        if (itemStack == null) return 0;

        final Enchantment enchantment = CommandUtils.getEnchantment(this.plugin, itemStack, ctx);
        if (enchantment == null) return 0;

        // Add enchantment to item
        itemStack.addUnsafeEnchantment(enchantment, level);

        // Send message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.item.enchant",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("enchantment", enchantment.displayName(level).style(Style.empty())),
                Placeholder.component("item", Component.translatable(itemStack)
                        .hoverEvent(itemStack.asHoverEvent(s -> s)))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

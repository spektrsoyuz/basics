/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.suggestion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.CompletableFuture;

/**
 * Suggestion provider for item lore lines.
 *
 * @since 1.0.0
 */
public final class LoreSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

    @Override
    public CompletableFuture<Suggestions> getSuggestions(final CommandContext<CommandSourceStack> ctx,
                                                         final SuggestionsBuilder builder) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            // Sender is not a player
            return builder.buildFuture();
        }

        // Check if player is holding an item
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (itemStack.getType().isAir()) return builder.buildFuture();

        // Check if item has lore
        final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);
        if (itemLore == null) return builder.buildFuture();

        for (int i = 0; i < itemLore.lines().size(); i++) {
            // Suggest each line number
            builder.suggest(i);
        }

        return builder.buildFuture();
    }

}

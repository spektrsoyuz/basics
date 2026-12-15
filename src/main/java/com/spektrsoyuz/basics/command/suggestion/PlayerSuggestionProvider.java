/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.suggestion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.spektrsoyuz.basics.BasicsPlugin;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

/**
 * Suggestion provider for players.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class PlayerSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

    private final BasicsPlugin plugin;
    private final boolean showSelf;

    @Override
    public CompletableFuture<Suggestions> getSuggestions(final CommandContext<CommandSourceStack> ctx,
                                                         final SuggestionsBuilder builder) {
        this.plugin.getServer().getOnlinePlayers().stream()
                .filter(player -> player.getName().toLowerCase()
                        .startsWith(builder.getRemainingLowerCase()))
                .forEach(player -> {
                    final CommandSender sender = ctx.getSource().getSender();

                    if ((sender instanceof Player senderPlayer) && !(this.showSelf)) {
                        // Hide sender from suggestions
                        if (senderPlayer.getUniqueId().equals(player.getUniqueId())) return;
                    }

                    // Suggest player name
                    builder.suggest(player.getName());
                });

        return builder.buildFuture();
    }

}

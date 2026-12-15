/**
 * Copyright (c) 2026 SpektrSoyuz All rights reserved.
 */
package com.spektrsoyuz.basics.controller;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.utils.FormatUtils;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Controller class for players.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class PlayerController {

    private final BasicsPlugin plugin;

    /**
     * Sets the gamemode of a player.
     *
     * @param sender       The sender of the command.
     * @param player       The player whose gamemode is being set.
     * @param gameMode     The gamemode to set.
     * @param senderLocale The locale of the sender.
     */
    public void setGameMode(final CommandSender sender,
                            final Player player,
                            final GameMode gameMode,
                            final Locale senderLocale) {
        // Set the gamemode
        player.setGameMode(gameMode);

        // Send result message to player
        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                "command.player.gamemode.self",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("gamemode", Component.translatable(gameMode))
        ));

        if (!(sender.equals(player))) {
            // Send result message to sender
            sender.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                    senderLocale,
                    "command.player.gamemode.other",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.component("gamemode", Component.translatable(gameMode)),
                    Placeholder.parsed("player", player.getName())
            ));
        }
    }

}

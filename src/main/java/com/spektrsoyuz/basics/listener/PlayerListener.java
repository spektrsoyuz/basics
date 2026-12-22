/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.listener;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.FormatUtils;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;

/**
 * Listener class for Player events.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class PlayerListener implements Listener {

    private final BasicsPlugin plugin;

    // Registers the listener
    public void register() {
        this.plugin.getServer().getPluginManager().registerEvents(this, this.plugin);
    }

    // Called when a player joins a server
    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final var serverConfig = this.plugin.getConfigManager().getPrimaryConfig().server();

        if (!(player.hasPlayedBefore())) {
            // Player has not played before
            if (serverConfig.customFirstTimeJoinMessage()) {
                // Send custom first-time join message
                this.broadcastPlayerMessage("server.player.join-message", player);
            }
        } else {
            // Player has joined before
            if (serverConfig.customJoinMessage()) {
                // Send custom join message
                event.joinMessage(null);
                this.broadcastPlayerMessage("server.player.join-message", player);
            }
        }
    }

    // Called when a player leaves a server
    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final var serverConfig = this.plugin.getConfigManager().getPrimaryConfig().server();

        if (serverConfig.customQuitMessage()) {
            // Send custom quit message
            event.quitMessage(null);
            this.broadcastPlayerMessage("server.player.quit-message", player);
        }

        // Cancel any ongoing teleport tasks
        this.plugin.getPlayerManager().cancelTeleport(player.getUniqueId());
        this.plugin.getPlayerManager().removeLocation(player.getUniqueId());
    }

    // Sends a player message to all audiences
    private void broadcastPlayerMessage(final String translationKey,
                                        final Player player) {


        this.plugin.getServer().forEachAudience(audience -> {
            final Locale locale = audience instanceof Player audiencePlayer
                    ? audiencePlayer.locale()
                    : this.plugin.getConfigManager().getPrimaryConfig().getDefaultLocale();

            final Component message = this.plugin.getConfigManager().getMessages().getComponent(
                    locale,
                    translationKey,
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("name", player.getName())
            );

            // Send the message to the audience
            audience.sendMessage(message);
        });
    }

}

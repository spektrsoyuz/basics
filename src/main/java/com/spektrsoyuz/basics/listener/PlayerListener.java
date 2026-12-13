/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.listener;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.utils.FormatUtils;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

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

        if (!(player.hasPlayedBefore())) {
            // Player has not played before
            if (this.plugin.getConfigController().getPrimaryConfig().server().customFirstTimeJoinMessage()) {
                // Send custom first-time join message
                final Component welcomeMessage = this.plugin.getConfigController().getMessages().getComponent(
                        "server.player-join",
                        FormatUtils.UNRESTRICTED,
                        Placeholder.parsed("name", player.getName())
                );

                this.plugin.getServer().forEachAudience(audience -> audience.sendMessage(welcomeMessage));
            }
        } else {
            // Player has joined before
            if (this.plugin.getConfigController().getPrimaryConfig().server().customJoinMessage()) {
                // Send custom join message
                final Component joinMessage = this.plugin.getConfigController().getMessages().getComponent(
                        "server.player-welcome-message",
                        FormatUtils.UNRESTRICTED,
                        Placeholder.parsed("name", player.getName())
                );

                this.plugin.getServer().forEachAudience(audience -> audience.sendMessage(joinMessage));
            }
        }
    }

    // Called when a player leaves a server
    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        if (this.plugin.getConfigController().getPrimaryConfig().server().customQuitMessage()) {
            // Send custom quit message
            final Component quitMessage = this.plugin.getConfigController().getMessages().getComponent(
                    "server.player-quit",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("name", player.getName())
            );

            this.plugin.getServer().forEachAudience(audience -> audience.sendMessage(quitMessage));
        }
    }

}

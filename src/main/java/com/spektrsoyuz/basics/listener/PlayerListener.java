/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.listener;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Locale;
import java.util.Optional;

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

    // Called when selecting a player's spawn location
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onSpawnLocation(final AsyncPlayerSpawnLocationEvent event) {
        final Optional<Location> spawnLocation = this.plugin.getConfigManager().getSpawnLocation();

        if (this.plugin.getConfigManager().getPrimaryConfig().spawn().enabled()) {
            spawnLocation.ifPresent(location -> {
                final var spawnConfig = this.plugin.getConfigManager().getPrimaryConfig().spawn();

                final boolean teleport = (spawnConfig.teleportOnFirstJoin() && event.isNewPlayer())
                        || (spawnConfig.teleportOnJoin());

                if (teleport) {
                    // Teleport the player to the spawn location
                    event.setSpawnLocation(location);
                }
            });
        }
    }

    // Called when a player respawns
    @EventHandler(priority = EventPriority.LOWEST)
    public void onRespawn(final PlayerRespawnEvent event) {
        if (!(event.getRespawnReason().equals(PlayerRespawnEvent.RespawnReason.DEATH))) return;

        final Optional<Location> spawnLocation = this.plugin.getConfigManager().getSpawnLocation();

        if (this.plugin.getConfigManager().getPrimaryConfig().spawn().enabled()) {
            spawnLocation.ifPresent(location -> {
                final var spawnConfig = this.plugin.getConfigManager().getPrimaryConfig().spawn();

                if (!(spawnConfig.teleportOnRespawn())) return;
                if (!(spawnConfig.ignoreRespawnLocation()) && (event.isAnchorSpawn() || event.isBedSpawn())) return;

                // Teleport the player to the spawn location
                event.setRespawnLocation(location);
            });
        }
    }

    // Called when a player dies
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(final PlayerDeathEvent event) {
        final Player player = event.getPlayer();
        final Optional<Location> spawnLocation = this.plugin.getConfigManager().getSpawnLocation();

        if (this.plugin.getConfigManager().getPrimaryConfig().spawn().enabled()) {
            spawnLocation.ifPresent(location -> {
                final var spawnConfig = this.plugin.getConfigManager().getPrimaryConfig().spawn();

                if (!(spawnConfig.teleportOnRespawn())) return;
                if (!(spawnConfig.ignoreRespawnLocation())) return;

                // Set respawn location to the spawn location
                player.setRespawnLocation(location);
            });
        }

        // Set previous location
        if (Permission.COMMAND_BACK.has(player)) {
            this.plugin.getPlayerManager().addLocation(player.getUniqueId(), player.getLocation());
        }
    }

    // Called when a player teleports
    @EventHandler
    public void onTeleport(final PlayerTeleportEvent event) {
        final Player player = event.getPlayer();

        // Set previous location
        if (Permission.COMMAND_BACK.has(player)) {
            this.plugin.getPlayerManager().addLocation(player.getUniqueId(), player.getLocation());
        }
    }

    // Called when a sign is modified by a player
    @EventHandler(priority = EventPriority.LOWEST)
    public void onSignEdit(final SignChangeEvent event) {
        final Player player = event.getPlayer();

        if (!(Permission.MISC_SIGN_COLOR.has(player))) {
            // Player does not have permission to format signs
            return;
        }

        for (int i = 0; i < event.lines().size(); i++) {
            final String lineString = this.getLineString(event.line(i));

            // Parse string into component using legacy serializer
            final Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(lineString);

            // Set the parsed component to the sign line
            event.line(i, component);
        }
    }

    // Serializes a Component into a plain string
    private String getLineString(final Component component) {
        if (component == null) return "";

        return PlainTextComponentSerializer.plainText().serialize(component);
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

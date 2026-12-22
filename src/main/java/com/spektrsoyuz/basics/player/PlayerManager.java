/**
 * Copyright (c) 2026 SpektrSoyuz All rights reserved.
 */
package com.spektrsoyuz.basics.player;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.Constants;
import com.spektrsoyuz.basics.task.AsyncTeleportTask;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manager class for players.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class PlayerManager {

    private final BasicsPlugin plugin;

    private final Map<UUID, Location> locations = new ConcurrentHashMap<>();
    private final Map<UUID, Location> teleports = new ConcurrentHashMap<>();

    /**
     * Sets the gamemode of a player.
     *
     * @param sender       The sender of the command
     * @param player       The player whose gamemode is being set
     * @param gameMode     The gamemode to set
     * @param senderLocale The locale of the sender
     */
    public void setGameMode(final CommandSender sender,
                            final Player player,
                            final GameMode gameMode,
                            final Locale senderLocale) {
        // Set the gamemode
        player.setGameMode(gameMode);

        // Send result message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.player.gamemode.self",
                FormatUtils.UNRESTRICTED,
                Placeholder.component("gamemode", Component.translatable(gameMode))
        ));

        if (!(sender.equals(player))) {
            // Send result message to sender
            sender.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    senderLocale,
                    "command.player.gamemode.other",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.component("gamemode", Component.translatable(gameMode)),
                    Placeholder.parsed("player", player.getName())
            ));
        }
    }

    /**
     * Teleports a player to a location asynchronously.
     *
     * @param player   The player to teleport
     * @param location The location to teleport to
     * @param cause    The cause of the teleport
     * @return A completable future that completes when the teleport has concluded
     */
    public CompletableFuture<Boolean> teleportAsync(final Player player,
                                                    final Location location,
                                                    final PlayerTeleportEvent.TeleportCause cause) {
        // Check if the world is null
        if (location.getWorld() == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Target location world does not exist"));
        }

        final var teleportConfig = this.plugin.getConfigManager().getPrimaryConfig().teleport();
        final int duration = teleportConfig.duration();

        // Check if teleport duration is disabled
        if (duration <= 0 || Permission.COMMAND_TELEPORT_BYPASS.has(player)) {
            return player.teleportAsync(location, cause);
        }

        final UUID playerId = player.getUniqueId();

        // Check if player has a teleport in progress
        if (this.teleports.putIfAbsent(playerId, location.clone()) != null) {
            // Teleport already in progress
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.teleport.in-progress",
                    FormatUtils.UNRESTRICTED
            ));

            return CompletableFuture.failedFuture(new IllegalStateException("Teleport already in progress"));
        }

        final CompletableFuture<Boolean> completableFuture = new CompletableFuture<>();
        completableFuture.whenComplete((_, _) -> this.teleports.remove(playerId));

        // Build the duration message
        final NumberFormat numberFormat = DecimalFormat.getInstance(player.locale());
        final String message = teleportConfig.allowMovement()
                ? "command.teleport.duration"
                : "command.teleport.duration-movement";
        final String durationString = numberFormat.format(duration);

        // Create the teleport task
        final AsyncTeleportTask asyncTeleportTask = new AsyncTeleportTask(
                this.plugin,
                player,
                player.getLocation().clone(),
                location.clone(),
                cause,
                duration,
                completableFuture
        );

        // Send chat message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                message,
                FormatUtils.UNRESTRICTED,
                Placeholder.unparsed("duration", durationString)
        ));

        // Send action bar message to player
        player.sendActionBar(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.teleport.duration-remaining",
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("duration", durationString)
        ));

        // Schedule the task
        final ScheduledTask scheduledTask = player.getScheduler().runAtFixedRate(
                this.plugin,
                asyncTeleportTask,
                () -> completableFuture.complete(false),
                Constants._1S,
                Constants._1S
        );

        if (scheduledTask == null) {
            completableFuture.complete(false);
        }

        return completableFuture;
    }

    // Cancels a player teleport
    public void cancelTeleport(final UUID playerId) {
        this.teleports.remove(playerId);
    }

    // Returns a player previous location
    public Optional<Location> getLocation(final UUID playerId) {
        return Optional.ofNullable(this.locations.get(playerId));
    }

    // Adds a player previous location
    public void addLocation(final UUID playerId,
                            final Location location) {
        this.locations.put(playerId, location);
    }

    // Cancels a player previous location
    public void removeLocation(final UUID playerId) {
        this.locations.remove(playerId);
    }

}

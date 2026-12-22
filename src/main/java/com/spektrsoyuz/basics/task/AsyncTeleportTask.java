/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.task;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.FormatUtils;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Task class for teleporting players asynchronously.
 *
 * @since 1.0.0
 */
public final class AsyncTeleportTask implements Consumer<ScheduledTask> {

    private final BasicsPlugin plugin;
    private final Player player;
    private final Location startLocation;
    private final Location targetLocation;
    private final PlayerTeleportEvent.TeleportCause teleportCause;
    private final CompletableFuture<Boolean> completableFuture;

    private int remainingDuration;

    // Constructor
    public AsyncTeleportTask(
            final BasicsPlugin plugin,
            final Player player,
            final Location startLocation,
            final Location targetLocation,
            final PlayerTeleportEvent.TeleportCause teleportCause,
            final int duration,
            final CompletableFuture<Boolean> completableFuture
    ) {
        this.plugin = plugin;
        this.player = player;
        this.startLocation = startLocation;
        this.targetLocation = targetLocation;
        this.teleportCause = teleportCause;
        this.completableFuture = completableFuture;
        this.remainingDuration = Math.max(0, duration - 1);
    }

    // Runs the teleport task
    @Override
    public void accept(final ScheduledTask task) {
        if (!(this.player.isOnline()) || this.completableFuture.isDone()) {
            // Teleport canceled
            this.cancelTeleport(task, false);
            return;
        }

        final var teleportConfig = this.plugin.getConfigManager().getPrimaryConfig().teleport();

        // Check if movement is allowed
        if (!(teleportConfig.allowMovement())) {
            final Location currentLocation = this.player.getLocation();

            if (this.startLocation.getWorld() == null
                    || currentLocation.getWorld() == null
                    || !(currentLocation.getWorld().equals(this.startLocation.getWorld()))) {
                // Player moved to a different world
                this.cancelTeleport(task, true);
                return;
            }

            if (currentLocation.distanceSquared(this.startLocation) > 1.0) {
                // Player moved
                this.cancelTeleport(task, true);
                return;
            }
        }

        // Check if teleport duration has expired
        if (this.remainingDuration > 0) {
            // Send remaining duration message
            this.player.sendActionBar(this.plugin.getConfigManager().getMessages().getComponent(
                    this.player.locale(),
                    "command.teleport.duration-remaining",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.unparsed("duration", String.valueOf(this.remainingDuration))
            ));

            this.remainingDuration--;
        } else {
            // Teleport complete
            task.cancel();

            this.player.teleportAsync(this.targetLocation, this.teleportCause).whenComplete((result, exception) -> {
                if (exception != null) {
                    this.completableFuture.completeExceptionally(exception);
                } else {
                    this.completableFuture.complete(result != null && result);
                }
            });
        }
    }

    // Cancels the teleport
    private void cancelTeleport(final ScheduledTask task,
                                final boolean notifyMovement) {
        task.cancel();

        if (notifyMovement && this.player.isOnline()) {
            // Send movement message to player
            this.player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    this.player.locale(),
                    "error.teleport.moved",
                    FormatUtils.UNRESTRICTED
            ));
        }

        this.completableFuture.complete(false);
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.config;

import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.Constants;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.configadapter.config.ConfigFactory;
import com.spektrsoyuz.configadapter.locale.Messages;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.ServerLinks;
import org.bukkit.World;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;

/**
 * Manager class for config files.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class ConfigManager {

    private final BasicsPlugin plugin;

    @Getter
    private PrimaryConfig primaryConfig;

    @Getter
    private ServerLinksConfig serverLinksConfig;

    @Getter
    private Messages messages;

    // Initializes the manager
    public void init() {
        this.primaryConfig = ConfigFactory.create(this.plugin, Constants.CONFIG_PRIMARY, PrimaryConfig.class, config -> {
            config.saveDefaults();
            config.load();
        });

        this.serverLinksConfig = ConfigFactory.create(this.plugin, Constants.CONFIG_SERVER_LINKS, ServerLinksConfig.class, config -> {
            config.saveDefaults();
            config.load();
        });

        this.messages = new Messages(this.plugin, this.primaryConfig.getDefaultLocale());
        this.messages.addPlaceholder(Placeholder.parsed("prefix", this.primaryConfig.prefix()));
        this.messages.addLocale(Locale.US);
        this.messages.addLocale(Locale.GERMANY);

        if (this.serverLinksConfig.enabled()) {
            this.registerServerLinks();
        }
    }

    // Returns the spawn location as a Bukkit Location
    public Optional<Location> getSpawnLocation() {
        final String locationString = this.primaryConfig.spawn().location();

        // Check if spawn string exists
        if (locationString != null && !(locationString.isEmpty())) {
            final String[] args = locationString.split(",");

            if (args.length < 6) {
                // Invalid location string
                return Optional.empty();
            }

            final World world = this.getWorld(args[0]);

            if (world == null) {
                // Invalid world
                return Optional.empty();
            }

            // Return the location
            return Optional.of(new Location(
                    world,
                    Double.parseDouble(args[1]),
                    Double.parseDouble(args[2]),
                    Double.parseDouble(args[3]),
                    Float.parseFloat(args[4]),
                    Float.parseFloat(args[5])
            ));
        }

        return Optional.empty();
    }

    // Sets the spawn location
    public void setSpawnLocation(final Location location) {
        final String locationString = String.format(
                "%s,%s,%s,%s,%s,%s",
                location.getWorld().getKey(), location.x(), location.y(), location.z(), location.getYaw(), location.getPitch()
        );

        this.primaryConfig.spawn().location(locationString);
        this.primaryConfig.save();
    }

    // Returns a World from a string
    private World getWorld(final String worldString) {
        final NamespacedKey worldKey = NamespacedKey.fromString(worldString);

        if (worldKey != null) {
            // Lookup world via NamespacedKey
            return this.plugin.getServer().getWorld(worldKey);
        }

        return null;
    }

    // Registers server links
    private void registerServerLinks() {
        final ServerLinks serverLinks = this.plugin.getServer().getServerLinks();

        this.serverLinksConfig.serverLinks().values().forEach(serverLink -> {
            // Create the server link
            final URI uri = URI.create(serverLink.url());

            // Add the server link
            if (serverLink.type() != null) {
                serverLinks.addLink(serverLink.type(), uri);
            } else {
                final Component name = FormatUtils.UNRESTRICTED.deserialize(serverLink.name());
                serverLinks.addLink(name, uri);
            }
        });
    }

}

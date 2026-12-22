/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.config;

import com.spektrsoyuz.configadapter.config.Config;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.Locale;

/**
 * Config class for the primary config.
 *
 * @since 1.0.0
 */
@Getter
@Setter
@Accessors(fluent = true)
@ConfigSerializable
public final class PrimaryConfig extends Config {

    @Comment("Enable debug mode")
    private boolean debug = false;

    @Comment("Default locale for localized messages")
    private String locale = "en-US";

    @Comment("Command prefix for localized messages")
    private String prefix = "<color:#f6bd60>Basics</color> <white>»</white>";

    @Comment("Database configuration")
    private DatabaseConfig database = new DatabaseConfig();

    private HomesConfig homes = new HomesConfig();

    private WarpsConfig warps = new WarpsConfig();

    private ServerConfig server = new ServerConfig();

    private SpawnConfig spawn = new SpawnConfig();

    private TeleportConfig teleport = new TeleportConfig();

    /**
     * Returns the default locale for localized messages.
     *
     * @return A {@link Locale} representing the default locale
     */
    public Locale getDefaultLocale() {
        try {
            return Locale.forLanguageTag(this.locale);
        } catch (final NullPointerException ignored) {
            // Fallback to en-US
            return Locale.US;
        }
    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class DatabaseConfig {

        @Comment("Provider: sqlite (default), mariadb")
        private String provider = "sqlite";

        @Comment("SQLite filename (only used if provider = \"sqlite\")")
        private String filename = "basics.db";

        @Comment("MariaDB settings (only used if provider = \"mariadb\")")
        private MariaDB mariadb = new MariaDB();

        @Getter
        @Setter
        @Accessors(fluent = true)
        @ConfigSerializable
        public static class MariaDB {

            private String host = "127.0.0.1";

            private int port = 3306;

            private String database = "basics";

            private String username = "username";

            private String password = "";

            private String jdbcUrlParameters = "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";

        }

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class HomesConfig {

        @Comment("Enables the homes feature")
        private boolean enabled = true;

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class WarpsConfig {

        @Comment("Enables the warps feature")
        private boolean enabled = true;

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class ServerConfig {

        @Comment("Enables custom join messages")
        private boolean customJoinMessage = true;

        @Comment("Enables custom first-time join messages")
        private boolean customFirstTimeJoinMessage = true;

        @Comment("Enables custom quit messages")
        private boolean customQuitMessage = true;

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class SpawnConfig {

        @Comment("Enables the spawn feature")
        private boolean enabled = true;

        @Comment("Teleports the player to spawn on first join")
        private boolean teleportOnFirstJoin = true;

        @Comment("Teleports the player to spawn on join")
        private boolean teleportOnJoin = false;

        @Comment("Teleports the player to spawn on respawn")
        private boolean teleportOnRespawn = false;

        @Comment("Ignores the player's respawn location")
        private boolean ignoreRespawnLocation = false;

        @Comment("The spawn location\nlocation=\"minecraft:world,0,64,0,0,0\"")
        private String location = "";

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class TeleportConfig {

        @Comment("Allow movement while a teleport is pending")
        private boolean allowMovement = true;

        @Comment("The duration of a player teleport in seconds")
        private int duration = 5;

    }

}

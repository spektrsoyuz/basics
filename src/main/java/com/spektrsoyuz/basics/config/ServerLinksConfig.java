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

import java.util.HashMap;
import java.util.Map;

/**
 * Config class for the 'server-links' config.
 *
 * @since 1.0.0
 */
@Getter
@Setter
@Accessors(fluent = true)
@ConfigSerializable
public final class ServerLinksConfig extends Config {

    @Comment("Enable/disable the server links feature.")
    private boolean enabled = true;

    private Map<String, ServerLinkConfig> serverLinks = new HashMap<>(Map.of(
            "website", new ServerLinkConfig()
                    .name("Website")
                    .url("https://example.com"),
            "store", new ServerLinkConfig()
                    .name("Store")
                    .url("https://example.com"),
            "discord", new ServerLinkConfig()
                    .name("Discord")
                    .url("https://example.com"),
            "youtube", new ServerLinkConfig()
                    .name("YouTube")
                    .url("https://example.com"),
            "twitter", new ServerLinkConfig()
                    .name("Twitter/X")
                    .url("https://example.com"),
            "instagram", new ServerLinkConfig()
                    .name("Instagram")
                    .url("https://example.com"),
            "tiktok", new ServerLinkConfig()
                    .name("TikTok")
                    .url("https://.example.com")
    ));

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class ServerLinkConfig {

        private String name = "Example";

        private String url = "https://example.com/";

    }

}

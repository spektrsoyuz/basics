/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.config;

import com.spektrsoyuz.configadapter.config.Config;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.ServerLinks;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

import java.util.LinkedHashMap;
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

    private Map<String, ServerLinkConfig> serverLinks = createDefaultLinks();

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class ServerLinkConfig {

        @Comment("Optional built-in type. Overrides 'name' when set.\nOptions: WEBSITE, SUPPORT, COMMUNITY, FORUMS, NEWS, ANNOUNCEMENTS, FEEDBACK, STATUS, COMMUNITY_GUIDELINES, REPORT_BUG ")
        private @Nullable ServerLinks.Type type = null;

        private String name = "Example";

        private String url = "https://example.com/";

    }

    private static Map<String, ServerLinkConfig> createDefaultLinks() {
        final Map<String, ServerLinkConfig> links = new LinkedHashMap<>();

        links.put("website", new ServerLinkConfig()
                .type(ServerLinks.Type.WEBSITE)
                .name("Website")
                .url("https://example.com"));
        links.put("store", new ServerLinkConfig()
                .name("Store")
                .url("https://example.com"));
        links.put("discord", new ServerLinkConfig()
                .name("Discord")
                .url("https://example.com"));
        links.put("youtube", new ServerLinkConfig()
                .name("YouTube")
                .url("https://example.com"));
        links.put("twitter", new ServerLinkConfig()
                .name("Twitter/X")
                .url("https://example.com"));
        links.put("instagram", new ServerLinkConfig()
                .name("Instagram")
                .url("https://example.com"));
        links.put("tiktok", new ServerLinkConfig()
                .name("TikTok")
                .url("https://example.com"));

        return links;
    }

}

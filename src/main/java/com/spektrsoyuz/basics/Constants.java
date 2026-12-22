/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics;

import io.papermc.paper.util.Tick;

import java.time.Duration;

/**
 * Class for plugin-wide constants.
 *
 * @since 1.0.0
 */
public final class Constants {

    // Config paths
    public static final String CONFIG_PRIMARY = "config.conf";
    public static final String CONFIG_SERVER_LINKS = "server-links.conf";

    // Ticks
    public static final long _1S = Tick.tick().fromDuration(Duration.ofSeconds(1));

    // Constructor
    private Constants() {
        throw new UnsupportedOperationException("This class cannot be instantiated.");
    }

}

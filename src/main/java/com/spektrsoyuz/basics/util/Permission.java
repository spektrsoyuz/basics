/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.util;

import org.bukkit.permissions.Permissible;

/**
 * Model enum for a player permission.
 *
 * @since 1.0.0
 */
public enum Permission {

    // FAWE command permissions
    COMMAND_REPLACE_BLOCK("basics.command.replace-block"),

    // Inventory command permissions
    COMMAND_ANVIL("basics.command.anvil"),
    COMMAND_CARTOGRAPHY_TABLE("basics.command.cartography-table"),
    COMMAND_ENCHANTING_TABLE("basics.command.enchanting-table"),
    COMMAND_ENDER_CHEST("basics.command.ender-chest"),
    COMMAND_GRINDSTONE("basics.command.grindstone"),
    COMMAND_LOOM("basics.command.loom"),
    COMMAND_SMITHING_TABLE("basics.command.smithing-table"),
    COMMAND_STONECUTTER("basics.command.stonecutter"),
    COMMAND_TRASH("basics.command.trash"),
    COMMAND_WORKBENCH("basics.command.workbench"),

    // Item command permissions
    COMMAND_ENCHANT("basics.command.enchant"),
    COMMAND_ITEM("basics.command.item"),
    COMMAND_LORE("basics.command.lore"),
    COMMAND_PLAYER_HEAD("basics.command.player-head"),
    COMMAND_RECOLOR("basics.command.recolor"),
    COMMAND_RENAME("basics.command.rename"),
    COMMAND_REPAIR("basics.command.repair"),
    COMMAND_UNBREAKABLE("basics.command.unbreakable"),
    COMMAND_UNENCHANT("basics.command.unenchant"),

    // Player command permissions
    COMMAND_BACK("basics.command.back"),
    COMMAND_FEED_OTHER("basics.command.feed.other"),
    COMMAND_FEED("basics.command.feed"),
    COMMAND_FLY_OTHER("basics.command.fly.other"),
    COMMAND_FLY("basics.command.fly"),
    COMMAND_GAMEMODE_ADVENTURE("basics.command.gamemode.adventure"),
    COMMAND_GAMEMODE_CREATIVE("basics.command.gamemode.creative"),
    COMMAND_GAMEMODE_SURVIVAL("basics.command.gamemode.survival"),
    COMMAND_GAMEMODE_SPECTATOR("basics.command.gamemode.spectator"),
    COMMAND_GAMEMODE_OTHER("basics.command.gamemode.other"),
    COMMAND_GAMEMODE("basics.command.gamemode"),
    COMMAND_HAT("basics.command.hat"),
    COMMAND_HEAL_OTHER("basics.command.heal.other"),
    COMMAND_HEAL("basics.command.heal"),
    COMMAND_JUMP("basics.command.jump"),
    COMMAND_PING_OTHER("basics.command.ping.other"),
    COMMAND_PING("basics.command.ping"),
    COMMAND_SPEED("basics.command.speed"),
    COMMAND_TOP("basics.command.top"),

    // Spawn command permissions
    COMMAND_SPAWN_SET("basics.command.spawn.set"),
    COMMAND_SPAWN("basics.command.spawn"),

    // Teleport command permissions
    COMMAND_TELEPORT_ALL("basics.command.teleport.all"),
    COMMAND_TELEPORT_BYPASS("basics.command.teleport.bypass"),
    COMMAND_TELEPORT_HERE("basics.command.teleport.here"),
    COMMAND_TELEPORT("basics.command.teleport"),

    // Misc permissions
    MISC_SIGN_COLOR("basics.misc.sign-color");

    final String node;

    // Constructor
    Permission(final String node) {
        this.node = node;
    }

    // Returns the permission node
    public String node() {
        return this.node;
    }

    // Returns whether the permissible has this permission
    public boolean has(final Permissible permissible) {
        return permissible.hasPermission(this.node);
    }

}

/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.item;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.command.suggestion.PlayerSuggestionProvider;
import com.spektrsoyuz.basics.model.Permission;
import com.spektrsoyuz.basics.utils.CommandUtils;
import com.spektrsoyuz.basics.utils.FormatUtils;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;

import java.util.List;

/**
 * Command class for the /player-head command.
 *
 * @since 1.0.0
 */
@SuppressWarnings("UnstableApiUsage")
@RequiredArgsConstructor
public final class PlayerHeadCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("player-head")
                .requires(s -> Permission.COMMAND_PLAYER_HEAD.has(s.getSender()))
                .then(Commands.argument("player", StringArgumentType.word())
                        .suggests(new PlayerSuggestionProvider(this.plugin, true))
                        .executes(this::executeTarget))
                .executes(this::executeSelf)
                .build();

        registrar.register(command, "Get a player head", List.of("skull", "phead", "head"));
    }

    // Executes the command for the sender
    private int executeSelf(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        // Use cached profile for sender
        this.deliverHead(player, player.getPlayerProfile(), player.getName(), true);

        return Command.SINGLE_SUCCESS;
    }

    // Executes the command for a target
    private int executeTarget(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) return 0;

        final String targetName = ctx.getArgument("player", String.class);

        // Use cached profile for target if online
        final Player onlineTarget = this.plugin.getServer().getPlayerExact(targetName);

        if (onlineTarget != null) {
            this.deliverHead(player, onlineTarget.getPlayerProfile(), targetName, false);

            return Command.SINGLE_SUCCESS;
        }

        // Resolve external player profile asynchronously
        final PlayerProfile initialProfile = this.plugin.getServer().createProfile(targetName);

        initialProfile.update()
                .exceptionally(_ -> initialProfile) // Fallback if lookup fails
                .thenAccept(resolvedProfile -> player.getScheduler().run(this.plugin, _ ->
                        this.deliverHead(player, resolvedProfile, targetName, false), null));

        // Send fetch message to player
        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                "command.item.player-head.fetch",
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("player", targetName)
        ));

        return Command.SINGLE_SUCCESS;
    }

    // Creates and gives the player head item
    private void deliverHead(final Player player,
                             final PlayerProfile profile,
                             final String name,
                             final boolean self) {
        final ItemStack itemStack = ItemType.PLAYER_HEAD.createItemStack();
        itemStack.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile(profile));

        player.getInventory().addItem(itemStack);

        final String translationKey = self
                ? "command.item.player-head.self"
                : "command.item.player-head.target";

        player.sendMessage(this.plugin.getConfigController().getMessages().getComponent(
                player.locale(),
                translationKey,
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("player", name)
        ));
    }

}

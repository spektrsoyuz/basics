/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.fawe;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.function.mask.BlockTypeMask;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.function.pattern.Pattern;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.SessionManager;
import com.sk89q.worldedit.world.block.BlockType;
import com.spektrsoyuz.basics.BasicsPlugin;
import com.spektrsoyuz.basics.util.CommandUtils;
import com.spektrsoyuz.basics.util.FormatUtils;
import com.spektrsoyuz.basics.util.Permission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Command class for the //replace-block command.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class ReplaceBlockCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {
        final var command = Commands.literal("/replace-block")
                .requires(s -> Permission.COMMAND_REPLACE_BLOCK.has(s.getSender()))
                .then(Commands.argument("source_block", ArgumentTypes.itemStack())
                        .then(Commands.argument("target_block", ArgumentTypes.itemStack())
                                .executes(this::execute)))
                .build();

        registrar.register(command, "Replace blocks while preserving shared state properties");
    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {
        final Player player = CommandUtils.getPlayerSender(this.plugin, ctx.getSource());
        if (player == null) {
            return 0;
        }

        // Resolve arguments
        final ItemStack sourceItem = ctx.getArgument("source_block", ItemStack.class);
        final ItemStack targetItem = ctx.getArgument("target_block", ItemStack.class);

        final Material sourceMaterial = sourceItem.getType();
        final Material targetMaterial = targetItem.getType();

        // Convert to WorldEdit BlockType
        final BlockType sourceType = BukkitAdapter.asBlockType(sourceMaterial);
        final BlockType targetType = BukkitAdapter.asBlockType(targetMaterial);

        if (sourceType == null) {
            // Source type is not valid
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.fawe.invalid-block-type",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("block_type", sourceMaterial.name())
            ));
            return 0;
        }

        if (targetType == null) {
            // Target type is not valid
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.fawe.invalid-block-type",
                    FormatUtils.UNRESTRICTED,
                    Placeholder.parsed("block_type", targetMaterial.name())
            ));
            return 0;
        }

        // Convert to WorldEdit player
        final var actor = BukkitAdapter.adapt(player);

        final SessionManager sessions = WorldEdit.getInstance().getSessionManager();
        final LocalSession localSession = sessions.get(actor);

        // Resolve WorldEdit region
        final Region region;
        try {
            region = localSession.getSelection(actor.getWorld());
        } catch (final Exception e) {
            // No region selection
            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.fawe.no-region-selection",
                    FormatUtils.UNRESTRICTED
            ));
            return 0;
        }

        final int affectedBlocks;

        // Delegate task to FAWE
        try (final EditSession editSession = localSession.createEditSession(actor)) {
            final Mask sourceMask = new BlockTypeMask(editSession, sourceType);
            final Pattern pattern = new PreservingBlockPattern(editSession, targetType);

            affectedBlocks = editSession.replaceBlocks(region, sourceMask, pattern);
            localSession.remember(editSession);
        } catch (final Exception e) {
            // Error during block replacement
            this.plugin.getComponentLogger().error("Failed to replace blocks for {}", player.getName(), e);

            player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                    player.locale(),
                    "error.fawe.session-error",
                    FormatUtils.UNRESTRICTED
            ));
            return 0;
        }

        // Send success message to player
        player.sendMessage(this.plugin.getConfigManager().getMessages().getComponent(
                player.locale(),
                "command.fawe.replace-block",
                FormatUtils.UNRESTRICTED,
                Placeholder.parsed("count", String.valueOf(affectedBlocks))
        ));

        return Command.SINGLE_SUCCESS;
    }

}

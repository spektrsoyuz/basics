/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.spektrsoyuz.basics.BasicsPlugin;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import lombok.RequiredArgsConstructor;

/**
 * Command class for the /example command.
 *
 * @since 1.0.0
 */
@SuppressWarnings("unused")
@RequiredArgsConstructor
public final class ExampleCommand {

    private final BasicsPlugin plugin;

    // Registers the command
    public void register(final Commands registrar) {

    }

    // Executes the command
    private int execute(final CommandContext<CommandSourceStack> ctx) {

        return Command.SINGLE_SUCCESS;
    }

}

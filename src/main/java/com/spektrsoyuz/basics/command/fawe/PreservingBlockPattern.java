/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.basics.command.fawe;

import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.function.pattern.AbstractPattern;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.world.block.BaseBlock;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FAWE/WorldEdit pattern that replaces a block with a target {@link BlockType} while carrying over
 * any block state properties (such as slab type, facing, or waterlogged) that exist and are valid on
 * the target type.
 *
 * @since 1.0.0
 */
public final class PreservingBlockPattern extends AbstractPattern {

    private final Extent extent;
    private final BlockState targetDefault;
    private final Map<String, ? extends Property<?>> targetProperties;
    private final Map<BlockState, BaseBlock> stateCache = new ConcurrentHashMap<>();

    // Constructor
    public PreservingBlockPattern(final Extent extent,
                                  final BlockType targetType) {
        this.extent = extent;
        this.targetDefault = targetType.getDefaultState();
        this.targetProperties = targetType.getPropertyMap();
    }

    // Resolves the replacement block at a position by reading the current state
    @Override
    public BaseBlock applyBlock(final BlockVector3 position) {
        final BlockState current = this.extent.getBlock(position).toImmutableState();

        return this.stateCache.computeIfAbsent(current, this::remapState);
    }

    // Copies matching property values from sourceState onto targetDefault
    private BaseBlock remapState(final BlockState sourceState) {
        BlockState result = this.targetDefault;

        for (final Map.Entry<Property<?>, Object> entry : sourceState.getStates().entrySet()) {
            final Property<?> targetProp = this.targetProperties.get(entry.getKey().getName());

            if (targetProp != null && targetProp.getValues().contains(entry.getValue())) {
                result = withPropertyUnchecked(result, targetProp, entry.getValue());
            }
        }

        return result.toBaseBlock();
    }

    // WorldEdit's Property API erases the value type in generic maps
    @SuppressWarnings("unchecked")
    private static <T> BlockState withPropertyUnchecked(
            final BlockState state,
            final Property<T> property,
            final Object value
    ) {
        return state.with(property, (T) value);
    }

}

package com.njonathanj.storager;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public record ResourceKeys(
    ResourceKey<Block> block,
    ResourceKey<Item> item,
    ResourceKey<BlockEntityType<?>> blockEntity
) {
    @SuppressWarnings("NullableProblems")
    public static ResourceKeys create(Identifier id) {
        return new ResourceKeys(
            ResourceKey.create(Registries.BLOCK, id),
            ResourceKey.create(Registries.ITEM, id),
            ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, id)
        );
    }

    public Identifier id() {
        return block.identifier(); // Doesn't matter which we use, they're all the same
    }
}

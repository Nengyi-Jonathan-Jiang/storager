package com.njonathanj.storager.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

import static com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;

public class CustomChestBlockEntity extends ChestBlockEntity {
    private final int containerSize;
    private final StoragerBlockConfig mat;

    public CustomChestBlockEntity(
        StoragerBlockConfig mat,
        BlockEntityType<CustomChestBlockEntity> entity,
        BlockPos pos,
        BlockState state
    ) {
        super(entity, pos, state);

        // Override container size
        this.mat = mat;
        items = NonNullList.withSize(containerSize = 9 * this.mat.numRows(), ItemStack.EMPTY);
    }

    @Override
    public int getContainerSize() {
        return containerSize;
    }

    @Override
    protected @NonNull Component getDefaultName() {
        return Component.translatable(this.mat.containerTranslationKey());
    }
}
package com.njonathanj.storager.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

import static com.njonathanj.storager.StoragerConfig.*;

public class StoragerBE extends ChestBlockEntity {
    private final StoragerBlockConfig mat;
    private final int containerSize;
    private final int numRows;

    public StoragerBE(
        StoragerBlockConfig mat,
        BlockEntityType<StoragerBE> entity,
        BlockPos pos,
        BlockState state
    ) {
        super(entity, pos, state);
        this.mat = mat;

        // Override container size
        numRows = mat.numRows();
        containerSize = 9 * numRows;
        items = NonNullList.withSize(containerSize, ItemStack.EMPTY);
    }

    @Override
    public int getContainerSize() {
        return containerSize;
    }

    @Override
    protected @NonNull AbstractContainerMenu createMenu(
        int containerId,
        @NonNull Inventory inventory
    ) {
        return new ChestMenu(
            ExtendedMenuTypes.get(numRows),
            containerId,
            inventory,
            this,
            numRows
        );
    }

    @Override
    protected @NonNull Component getDefaultName() {
        return Component.translatable(mat.containerTranslationKey());
    }
}
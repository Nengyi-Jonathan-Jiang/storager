package com.njonathanj.storager.block.entity;

import com.njonathanj.storager.StoragerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public class CustomBarrelBlockEntity extends BarrelBlockEntity {
    private final StoragerConfig.StoragerBlockConfig mat;
    private final int containerSize;
    private final int numRows;

    public CustomBarrelBlockEntity(
        StoragerConfig.StoragerBlockConfig mat,
        BlockEntityType<CustomBarrelBlockEntity> entity,
        BlockPos pos,
        BlockState state
    ) {
        super(pos, state);
        this.type = entity;
        this.mat = mat;

        // Override container size
        numRows = mat.numRows();
        containerSize = 9 * numRows;
        items = NonNullList.withSize(containerSize, ItemStack.EMPTY);
    }

    @Override
    public boolean isValidBlockState(@NonNull BlockState blockState) {
        // We overrode the block entity type, but this gets called first by BlockEntity constructor
        // before we got to do that. So, wait until our constructor is done (by checking if mat is
        // null) before we reject block states.
        return mat == null || super.isValidBlockState(blockState);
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
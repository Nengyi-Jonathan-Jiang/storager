package com.njonathanj.storager.block.entity;

import com.njonathanj.storager.block.CustomStoragerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class CustomBarrelBlockEntity extends BarrelBlockEntity {
    private final int containerSize;
    private final MenuProvider menuProvider;

    public CustomBarrelBlockEntity(
        CustomStoragerBlock b,
        BlockEntityType<CustomBarrelBlockEntity> entity,
        BlockPos pos,
        BlockState state
    ) {
        super(pos, state);

        // Override container size
        items = NonNullList.withSize(containerSize = 9 * b.cfg().numRows(), ItemStack.EMPTY);

        this.type = entity;
        this.menuProvider = b.getDefaultMenuProvider(this);
    }

    @Override
    public boolean isValidBlockState(@NonNull BlockState blockState) {
        // We overrode the block entity type, but this gets called first by BlockEntity constructor
        // before we got to do that. So, wait until our constructor is done (by checking if mat is
        // null) before we reject block states.
        return containerSize == 0 || super.isValidBlockState(blockState);
    }

    @Override
    public int getContainerSize() {
        return containerSize;
    }

    @Override
    public @NonNull Component getDisplayName() {
        return menuProvider.getDisplayName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(
        int containerId,
        @NonNull Inventory inventory,
        @NonNull Player player
    ) {
        return menuProvider.createMenu(containerId, inventory, player);
    }
}
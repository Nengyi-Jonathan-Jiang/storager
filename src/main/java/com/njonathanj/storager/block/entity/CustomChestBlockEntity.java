package com.njonathanj.storager.block.entity;

import com.njonathanj.storager.block.CustomStoragerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class CustomChestBlockEntity extends ChestBlockEntity {
    private final int containerSize;
    private final MenuProvider menuProvider;

    public CustomChestBlockEntity(
        CustomStoragerBlock b,
        BlockEntityType<CustomChestBlockEntity> entity,
        BlockPos pos,
        BlockState state
    ) {
        super(entity, pos, state);

        // Override container size
        items = NonNullList.withSize(containerSize = 9 * b.cfg().numRows(), ItemStack.EMPTY);

        this.menuProvider = b.getDefaultMenuProvider(this);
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
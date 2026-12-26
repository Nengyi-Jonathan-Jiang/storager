package com.njonathanj.storager.block.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;

import java.util.function.Supplier;

@SuppressWarnings("NullableProblems")
public final class ExtendedMenuProvider implements MenuProvider {
    private final Container container;
    private final Supplier<Component> displayName;

    public ExtendedMenuProvider(
        BaseContainerBlockEntity container,
        String defaultNameTranslationKey
    ) {
        this.container = container;
        this.displayName = () -> {
            if (container.hasCustomName()) return container.getDisplayName();
            return Component.translatable(defaultNameTranslationKey);
        };
    }

    public ExtendedMenuProvider(
        BaseContainerBlockEntity container1,
        BaseContainerBlockEntity container2,
        String defaultNameTranslationKey
    ) {
        this.container = new CompoundContainer(container1, container2);
        this.displayName = () -> {
            if (container1.hasCustomName()) return container1.getDisplayName();
            if (container2.hasCustomName()) return container2.getDisplayName();
            return Component.translatable(defaultNameTranslationKey);
        };
    }

    @Override
    public Component getDisplayName() {
        return displayName.get();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player _player) {
        return ExtendedMenuTypes.create(containerId, inventory, container);
    }
}

package com.njonathanj.storager.block;

import com.njonathanj.storager.ResourceKeys;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.CustomChestBlockEntity;
import com.njonathanj.storager.block.entity.ExtendedMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class CustomChestBlock extends ChestBlock {
    private final DoubleBlockCombiner.Combiner<BaseContainerBlockEntity, Optional<MenuProvider>>
        menuProviderCombiner;

    public CustomChestBlock(
        AtomicReference<BlockEntityType<CustomChestBlockEntity>> chestBlockEntity,
        ResourceKeys ids,
        StoragerBlockConfig cfg
    ) {
        super(
            chestBlockEntity::get,
            SoundEvents.CHEST_OPEN,
            SoundEvents.CHEST_CLOSE,
            Properties
                .of()
                .setId(ids.block())
                // Use chest properties
                .sound(SoundType.WOOD)
                .noOcclusion()
                // Inherit some properties from base
                .destroyTime(cfg.base().defaultDestroyTime())
                .explosionResistance(cfg.base().getExplosionResistance())
                .mapColor(cfg.base().defaultMapColor())
        );
        menuProviderCombiner = createMenuProviderCombiner(cfg);
    }

    public static DoubleBlockCombiner.Combiner<BaseContainerBlockEntity, Optional<MenuProvider>> createMenuProviderCombiner(
        StoragerBlockConfig cfg
    ) {
        return new DoubleBlockCombiner.Combiner<>() {
            public @NonNull Optional<MenuProvider> acceptDouble(
                final @NonNull BaseContainerBlockEntity first,
                final @NonNull BaseContainerBlockEntity second
            ) {
                final Container container = new CompoundContainer(first, second);
                return Optional.of(new MenuProvider() {
                    @Override
                    public AbstractContainerMenu createMenu(
                        final int containerId,
                        final @NonNull Inventory inventory,
                        final @NonNull Player player
                    ) {
                        return ExtendedMenuTypes.create(containerId, inventory, container);
                    }

                    @Override
                    public @NonNull Component getDisplayName() {
                        if (first.hasCustomName()) return first.getDisplayName();
                        if (second.hasCustomName()) return second.getDisplayName();
                        return Component.translatable(cfg.doubleContainerTranslationKey());
                    }
                });
            }

            public @NonNull Optional<MenuProvider> acceptSingle(final @NonNull BaseContainerBlockEntity container) {
                return Optional.of(new MenuProvider() {
                    @Override
                    public AbstractContainerMenu createMenu(
                        final int containerId,
                        final @NonNull Inventory inventory,
                        final @NonNull Player player
                    ) {
                        return ExtendedMenuTypes.create(containerId, inventory, container);
                    }

                    @Override
                    public @NonNull Component getDisplayName() {
                        if (container.hasCustomName()) return container.getDisplayName();
                        return Component.translatable(cfg.containerTranslationKey());
                    }
                });
            }

            public @NonNull Optional<MenuProvider> acceptNone() {
                return Optional.empty();
            }
        };
    }

    @Override
    public @NonNull BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return blockEntityType.get().create(pos, state);
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(
        @NonNull BlockState state,
        @NonNull Level level,
        @NonNull BlockPos pos
    ) {
        // Use vanilla menu provider to handle locked chests etc. shenanigans
        MenuProvider vanillaMenuProvider = super.getMenuProvider(state, level, pos);
        if (vanillaMenuProvider == null) return null;

        return this.combine(state, level, pos, false).apply(menuProviderCombiner).orElse(null);
    }
}

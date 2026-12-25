package com.njonathanj.storager.block;

import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.StoragerBEType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;

public class CustomChestBlock extends ChestBlock {
    private final StoragerBlockConfig cfg;

    public CustomChestBlock(
        AtomicReference<StoragerBEType> chestBlockEntity,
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
        this.cfg = cfg;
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
        MenuProvider vanillaMenuProvider = super.getMenuProvider(state, level, pos);
        if (vanillaMenuProvider == null) return null;

        if (!this.combine(state, level, pos, false).apply(IS_UNNAMED_DOUBLE_CHEST))
            return vanillaMenuProvider;

        return new MenuProvider() {
            @Override
            public @NonNull Component getDisplayName() {
                return Component.translatable(cfg.doubleContainerTranslationKey());
            }

            @Override
            public AbstractContainerMenu createMenu(
                int containerId,
                @NonNull Inventory inventory,
                @NonNull Player player
            ) {
                return vanillaMenuProvider.createMenu(containerId, inventory, player);
            }
        };
    }

    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Boolean>
        IS_UNNAMED_DOUBLE_CHEST = new DoubleBlockCombiner.Combiner<>() {
        @Override
        public @NonNull Boolean acceptDouble(
            @NonNull ChestBlockEntity first,
            @NonNull ChestBlockEntity second
        ) {
            return first.getCustomName() == null && second.getCustomName() == null;
        }

        @Override
        public @NonNull Boolean acceptSingle(@NonNull ChestBlockEntity single) {
            return false;
        }

        @Override
        public @NonNull Boolean acceptNone() {
            return false;
        }
    };
}

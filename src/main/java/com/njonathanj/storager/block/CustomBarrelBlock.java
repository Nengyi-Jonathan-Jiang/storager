package com.njonathanj.storager.block;

import com.njonathanj.storager.ResourceKeys;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.CustomBarrelBlockEntity;
import com.njonathanj.storager.block.entity.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;

public class CustomBarrelBlock extends BarrelBlock {
    private final AtomicReference<BlockEntityType<CustomBarrelBlockEntity>> barrelBlockEntity;
    private final StoragerBlockConfig cfg;

    public CustomBarrelBlock(
        AtomicReference<BlockEntityType<CustomBarrelBlockEntity>> barrelBlockEntity,
        ResourceKeys ids,
        StoragerBlockConfig cfg
    ) {
        super(Properties
            .of()
            .setId(ids.block())
            // Use barrel properties
            .sound(SoundType.WOOD)
            // Inherit some properties from base
            .destroyTime(cfg.base().defaultDestroyTime())
            .explosionResistance(cfg.base().getExplosionResistance())
            .mapColor(cfg.base().defaultMapColor()));
        this.barrelBlockEntity = barrelBlockEntity;
        this.cfg = cfg;
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(
        @NonNull BlockState state,
        @NonNull Level level,
        @NonNull BlockPos pos
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof CustomBarrelBlockEntity container)) return null;

        return new ExtendedMenuProvider(
            container, () -> {
                if (container.hasCustomName()) return container.getDisplayName();
                return Component.translatable(cfg.doubleContainerTranslationKey());
            }
        );
    }

    @Override
    public @NonNull BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return barrelBlockEntity.get().create(pos, state);
    }
}

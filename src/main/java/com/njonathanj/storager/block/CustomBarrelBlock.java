package com.njonathanj.storager.block;

import com.njonathanj.storager.ResourceKeys;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.CustomBarrelBlockEntity;
import com.njonathanj.storager.block.entity.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@SuppressWarnings("NullableProblems")
public class CustomBarrelBlock extends BarrelBlock {
    private final Supplier<BlockEntityType<CustomBarrelBlockEntity>> barrelBlockEntity;
    private final StoragerBlockConfig cfg;

    public CustomBarrelBlock(
        StoragerBlockConfig cfg,
        ResourceKeys ids,
        Supplier<BlockEntityType<CustomBarrelBlockEntity>> barrelBlockEntity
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
    protected MenuProvider getMenuProvider(
        BlockState state,
        Level level,
        BlockPos pos
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof CustomBarrelBlockEntity container)) return null;

        return new ExtendedMenuProvider(container, cfg.containerTranslationKey());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return barrelBlockEntity.get().create(pos, state);
    }
}

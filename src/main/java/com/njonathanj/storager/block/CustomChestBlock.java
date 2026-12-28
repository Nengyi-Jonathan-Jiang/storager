package com.njonathanj.storager.block;

import com.njonathanj.storager.ResourceKeys;
import com.njonathanj.storager.StoragerConfig;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.CustomChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner.Combiner;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Supplier;

@SuppressWarnings("NullableProblems")
public class CustomChestBlock extends ChestBlock implements CustomStoragerBlock {
    private final StoragerConfig.StoragerBlockConfig cfg;
    private final Combiner<ChestBlockEntity, Optional<MenuProvider>> menuProviderCombiner;

    public CustomChestBlock(
        StoragerBlockConfig cfg,
        ResourceKeys ids,
        Supplier<BlockEntityType<CustomChestBlockEntity>> chestBlockEntity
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
        menuProviderCombiner = new CustomChestMenuProviderCombiner(cfg);
        this.cfg = cfg;
    }

    @Override
    public StoragerBlockConfig cfg() {
        return cfg;
    }

    @Override
    public MenuProvider getDefaultMenuProvider(BlockEntity e) {
        if (!(e instanceof CustomChestBlockEntity container)) return null;
        return menuProviderCombiner.acceptSingle(container).orElse(null);
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return this.combine(state, level, pos, false).apply(menuProviderCombiner).orElse(null);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntityType.get().create(pos, state);
    }

}

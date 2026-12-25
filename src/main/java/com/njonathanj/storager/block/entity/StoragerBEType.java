package com.njonathanj.storager.block.entity;

import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;
import java.util.function.Supplier;

public class StoragerBEType extends BlockEntityType<StoragerBE> {
    public StoragerBEType(
        StoragerBlockConfig cfg,
        Supplier<StoragerBEType> s,
        ChestBlock block
    ) {
        super(
            (pos, state) -> new StoragerBE(cfg, s.get(), pos, state),
            Set.of(block)
        );
    }
}

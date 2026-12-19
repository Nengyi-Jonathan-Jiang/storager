package com.njonathanj.storager.block.entity;

import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.function.Supplier;

public class StoragerBEType extends BlockEntityType<StoragerBE> {
    public StoragerBEType(
        Supplier<StoragerBEType> s,
        ChestBlock block
    ) {
        super(
            (pos, state) -> new StoragerBE(s.get(), pos, state),
            Set.of(block)
        );
    }

    @Override
    public boolean isValid(BlockState state) {
        return super.isValid(state);
    }
}

package com.njonathanj.storager.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class StoragerBE extends ChestBlockEntity {
    public StoragerBE(
        BlockEntityType<StoragerBE> entity,
        BlockPos pos,
        BlockState state
    ) {
        super(entity, pos, state);
    }
}
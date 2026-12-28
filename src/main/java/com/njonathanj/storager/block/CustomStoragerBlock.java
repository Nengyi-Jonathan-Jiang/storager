package com.njonathanj.storager.block;

import com.njonathanj.storager.StoragerConfig;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface CustomStoragerBlock {
    StoragerConfig.StoragerBlockConfig cfg();
    MenuProvider getDefaultMenuProvider(BlockEntity e);
}

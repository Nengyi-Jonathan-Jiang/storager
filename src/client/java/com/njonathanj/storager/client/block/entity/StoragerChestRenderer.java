package com.njonathanj.storager.client.block.entity;

import com.njonathanj.storager.block.StorageBlocks;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import org.jspecify.annotations.NonNull;

import static com.njonathanj.storager.block.StorageBlocks.*;

public class StoragerChestRenderer<T extends BlockEntity & LidBlockEntity>
    extends ChestRenderer<@NonNull T> {

    public StoragerChestRenderer(StorageBlockStuff x, BlockEntityRendererProvider.Context context) {
        super(context);
    }


}

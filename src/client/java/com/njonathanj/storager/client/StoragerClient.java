package com.njonathanj.storager.client;

import com.njonathanj.storager.block.StorageBlocks;
import com.njonathanj.storager.client.block.entity.StoragerChestRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.ChestRenderer;

public class StoragerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (var x : StorageBlocks.CUSTOM_STORAGE.values()) {
            BlockEntityRenderers.register(x.blockEntity(), (context) -> new StoragerChestRenderer<>(x, context));
        }
    }
}
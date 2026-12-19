package com.njonathanj.storager.block;

import com.njonathanj.storager.StoragerConfig;
import com.njonathanj.storager.block.entity.StoragerBE;
import com.njonathanj.storager.block.entity.StoragerBEType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public final class StorageBlocks {
    public record StorageBlockStuff(
        Identifier id,
        BlockItemId ids,
        ChestBlock block,
        BlockItem item,
        BlockEntityType<StoragerBE> blockEntity,
        StoragerConfig.CustomStorageType mat
    ) {}

    public static final Map<Identifier, StorageBlockStuff> CUSTOM_STORAGE = new HashMap<>();

    private StorageBlocks() {}

    public static void register(StoragerConfig.CustomStorageType mat) {
        Identifier id = mat.id();
        BlockItemId ids = BlockItemId.create(id, id);

        AtomicReference<StoragerBEType> chestBlockEntity
            = new AtomicReference<>();

        ChestBlock block = Registry.register(
            BuiltInRegistries.BLOCK,
            ids.block(),
            createChestBlock(
                chestBlockEntity::get,
                Properties
                    .of()
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .setId(ids.block())
            )
        );

        //noinspection NullableProblems
        chestBlockEntity.set(Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, id),
            new StoragerBEType(chestBlockEntity::get, block)
        ));

        BlockItem item = Registry.register(
            BuiltInRegistries.ITEM,
            ids.item(),
            new BlockItem(block, new Item.Properties().setId(ids.item()))
        );

        CUSTOM_STORAGE.put(
            id,
            new StorageBlockStuff(id, ids, block, item, chestBlockEntity.get(), mat)
        );
    }

    static ChestBlock createChestBlock(
        Supplier<BlockEntityType<? extends ChestBlockEntity>> chestBlockEntity,
        Properties properties
    ) {
        return new ChestBlock(
            chestBlockEntity,
            SoundEvents.CHEST_OPEN,
            SoundEvents.CHEST_CLOSE,
            properties
        ) {
            @Override
            public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
                return chestBlockEntity.get().create(pos, state);
            }
        };
    }

}

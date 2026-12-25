package com.njonathanj.storager.block;

import com.njonathanj.storager.DynamicResources;
import com.njonathanj.storager.Storager;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.ExtendedMenuTypes;
import com.njonathanj.storager.block.entity.StoragerBE;
import com.njonathanj.storager.block.entity.StoragerBEType;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

public final class StorageBlocks {
    private StorageBlocks() { }

    public record StoragerCommonStuff<B extends Block>(
        StoragerBlockConfig cfg, ResourceKeys keys, B block, BlockItem item
    ) { }

    public record StoragerChestStuff(
        StoragerCommonStuff<ChestBlock> common, BlockEntityType<StoragerBE> blockEntity
    ) { }

    public static final List<StoragerChestStuff> CUSTOM_CHESTS = new ArrayList<>();
    public static final List<Void> CUSTOM_BARRELS = new ArrayList<>();
    public static final List<Void> CUSTOM_MINI_BARRELS = new ArrayList<>();

    public static void registerAll(StoragerBlockConfig[] blocks) {
        for (StoragerBlockConfig block : blocks) {
            switch (block.type()) {
                case CHEST -> CUSTOM_CHESTS.add(registerChest(block));
                case BARREL, MINI_BARREL -> { }
            }
        }
    }

    private static StoragerChestStuff registerChest(
        StoragerBlockConfig cfg
    ) {

        AtomicReference<StoragerBEType> chestBlockEntity = new AtomicReference<>();

        StoragerCommonStuff<ChestBlock> commonStuff = registerCommon(
            cfg, ids -> {
                ChestBlock block = new CustomChestBlock(chestBlockEntity, ids, cfg);

                chestBlockEntity.set(Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ids.blockEntity(),
                    new StoragerBEType(cfg, chestBlockEntity::get, block)
                ));

                return block;
            }
        );

        return new StoragerChestStuff(commonStuff, chestBlockEntity.get());
    }


    private static <B extends Block> StoragerCommonStuff<B> registerCommon(
        StoragerBlockConfig cfg,
        Function<ResourceKeys, B> makeBlock
    ) {
        Identifier id = cfg.id();
        ResourceKeys keys = ResourceKeys.create(id);

        B block = Registry.register(BuiltInRegistries.BLOCK, keys.block(), makeBlock.apply(keys));

        BlockItem item = Registry.register(
            BuiltInRegistries.ITEM,
            keys.item(),
            new BlockItem(block, new Item.Properties().setId(keys.item()))
        );

        DynamicResources.server(
            Storager.fmt(id, "loot_table/blocks/{}.json"), """
                {
                  "type": "minecraft:block",
                  "pools": [
                    {
                      "condition": {
                        "type": "minecraft:survives_explosion"
                      },
                      "entries": [
                        {
                          "type": "minecraft:item",
                          "modifier": {
                            "type": "minecraft:copy_components",
                            "include": [
                              "minecraft:custom_name"
                            ],
                            "source": "block_entity"
                          },
                          "name": "%s"
                        }
                      ],
                      "rolls": 1
                    }
                  ],
                  "random_sequence": "minecraft:blocks/chest"
                }
                """.formatted(id)
        );

        CreativeModeTabEvents
            .modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register((creativeTab) -> creativeTab.accept(item));

        // Ensure that ExtendedMenuTypes is loaded and that the sizes are ok
        ExtendedMenuTypes.get(cfg.numRows());
        ExtendedMenuTypes.get(2 * cfg.numRows());

        return new StoragerCommonStuff<>(cfg, keys, block, item);
    }
}

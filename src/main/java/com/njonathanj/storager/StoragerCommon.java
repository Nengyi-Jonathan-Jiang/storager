package com.njonathanj.storager;

import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.CustomBarrelBlock;
import com.njonathanj.storager.block.CustomChestBlock;
import com.njonathanj.storager.block.entity.CustomBarrelBlockEntity;
import com.njonathanj.storager.block.entity.ExtendedMenuTypes;
import com.njonathanj.storager.block.entity.CustomChestBlockEntity;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class StoragerCommon {
    private StoragerCommon() {}

    public record StoragerCommonStuff<B extends Block>(
        StoragerBlockConfig cfg, ResourceKeys keys, B block, BlockItem item
    ) {}

    public record StoragerChestStuff(
        StoragerCommonStuff<ChestBlock> common,
        BlockEntityType<CustomChestBlockEntity> blockEntity
    ) {}

    public record StoragerBarrelStuff(
        StoragerCommonStuff<BarrelBlock> common,
        BlockEntityType<CustomBarrelBlockEntity> blockEntity
    ) {}

    public static final List<StoragerChestStuff> CUSTOM_CHESTS = new ArrayList<>();
    public static final List<StoragerBarrelStuff> CUSTOM_BARRELS = new ArrayList<>();
    public static final List<Void> CUSTOM_MINI_BARRELS = new ArrayList<>();

    public static void registerAll(StoragerBlockConfig[] blocks) {
        for (StoragerBlockConfig cfg : blocks) {
            switch (cfg.type()) {
                case CHEST -> CUSTOM_CHESTS.add(registerChest(cfg));
                case BARREL -> CUSTOM_BARRELS.add(registerBarrel(cfg));
                case MINI_BARREL -> {}
            }
        }

        DynamicResources.server(
            Storager.id("advancement/recipes/storager_chests.json"), """
                {
                  "criteria": {
                    "has_material": {
                      "trigger": "minecraft:inventory_changed",
                      "conditions": {
                        "items": [
                          {
                            "items": "minecraft:chest"
                          }
                        ]
                      }
                    }
                  },
                  "rewards": {
                    "recipes": [
                      %s
                    ]
                  }
                }
                """.formatted(CUSTOM_CHESTS
                .stream()
                .map(i -> "\"%s\"".formatted(i.common.cfg.id()))
                .collect(Collectors.joining(", ")))
        );

        DynamicResources.server(
            Storager.id("advancement/recipes/storager_barrels.json"), """
                {
                  "criteria": {
                    "has_material": {
                      "trigger": "minecraft:inventory_changed",
                      "conditions": {
                        "items": [
                          {
                            "items": "minecraft:barrel"
                          }
                        ]
                      }
                    }
                  },
                  "rewards": {
                    "recipes": [
                      %s
                    ]
                  }
                }
                """.formatted(CUSTOM_BARRELS
                .stream()
                .map(i -> "\"%s\"".formatted(i.common.cfg.id()))
                .collect(Collectors.joining(", ")))
        );

        DynamicResources.server(
            Identifier.withDefaultNamespace("tags/block/mineable/axe.json"), """
                {
                  "replace": false,
                  "values": [
                    "%s"
                  ]
                }
                """.formatted(Stream.concat(
                    CUSTOM_CHESTS
                        .stream()
                        .map(StoragerChestStuff::common),
                    Stream.concat(
                    CUSTOM_BARRELS
                        .stream()
                        .map(StoragerBarrelStuff::common),
//                        CUSTOM_MINI_BARRELS
//                            .stream()
//                            .map(StoragerBarrelStuff::common)
                        Stream.of()
                    )
                )
                .map(i -> "\"%s\"".formatted(i.cfg.id()))
                .collect(Collectors.joining(", ")))
        );
    }

    private static StoragerChestStuff registerChest(
        StoragerBlockConfig cfg
    ) {

        AtomicReference<BlockEntityType<CustomChestBlockEntity>> chestBlockEntity
            = new AtomicReference<>();

        StoragerCommonStuff<ChestBlock> commonStuff = registerCommon(
            cfg, ids -> {
                ChestBlock block = new CustomChestBlock(chestBlockEntity, ids, cfg);

                chestBlockEntity.set(Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ids.blockEntity(),
                    new BlockEntityType<>(
                        (pos, state) -> new CustomChestBlockEntity(
                            cfg,
                            chestBlockEntity.get(),
                            pos,
                            state
                        ), Set.of(block)
                    )
                ));

                return block;
            }
        );

        return new StoragerChestStuff(commonStuff, chestBlockEntity.get());
    }

    private static StoragerBarrelStuff registerBarrel(
        StoragerBlockConfig cfg
    ) {

        AtomicReference<BlockEntityType<CustomBarrelBlockEntity>> blockEntity
            = new AtomicReference<>();

        StoragerCommonStuff<BarrelBlock> commonStuff = registerCommon(
            cfg, ids -> {
                BarrelBlock block = new CustomBarrelBlock(blockEntity, ids, cfg);

                blockEntity.set(Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ids.blockEntity(),
                    new BlockEntityType<>(
                        (pos, state) -> new CustomBarrelBlockEntity(
                            cfg,
                            blockEntity.get(),
                            pos,
                            state
                        ), Set.of(block)
                    )
                ));

                return block;
            }
        );

        return new StoragerBarrelStuff(commonStuff, blockEntity.get());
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

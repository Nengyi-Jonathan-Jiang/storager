package com.njonathanj.storager;

import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.CustomBarrelBlock;
import com.njonathanj.storager.block.CustomChestBlock;
import com.njonathanj.storager.block.entity.CustomBarrelBlockEntity;
import com.njonathanj.storager.block.entity.ExtendedMenuTypes;
import com.njonathanj.storager.block.entity.CustomChestBlockEntity;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class StoragerCommon {
    private StoragerCommon() {}

    public record StoragerCommonStuff<B extends Block, BE extends BlockEntity>(
        StoragerBlockConfig cfg,
        ResourceKeys keys,
        B block,
        BlockItem item,
        BlockEntityType<BE> blockEntity
    ) {}

    public static final List<StoragerCommonStuff<ChestBlock, CustomChestBlockEntity>> CUSTOM_CHESTS
        = new ArrayList<>();
    public static final List<StoragerCommonStuff<BarrelBlock, CustomBarrelBlockEntity>>
        CUSTOM_BARRELS = new ArrayList<>();
    public static final List<StoragerCommonStuff<BarrelBlock, CustomBarrelBlockEntity>>
        CUSTOM_MINI_BARRELS = new ArrayList<>();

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
                .map(i -> "\"%s\"".formatted(i.cfg.id()))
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
                .map(i -> "\"%s\"".formatted(i.cfg.id()))
                .collect(Collectors.joining(", ")))
        );

        DynamicResources.server(
            Identifier.withDefaultNamespace("tags/block/mineable/axe.json"), """
                {
                  "replace": false,
                  "values": [
                    %s
                  ]
                }
                """.formatted(Stream
                .of(CUSTOM_CHESTS, CUSTOM_BARRELS, CUSTOM_MINI_BARRELS)
                .flatMap(Collection::stream)
                .map(StoragerCommonStuff::cfg)
                .map(StoragerBlockConfig::id)
                .map("\"%s\""::formatted)
                .collect(Collectors.joining(", ")))
        );
    }

    private interface CustomStorageBlockConstructor<B extends Block, BE extends BlockEntity> {
        B create(
            StoragerBlockConfig cfg,
            ResourceKeys keys,
            Supplier<BlockEntityType<BE>> blockEntityType
        );
    }

    private interface CustomStorageBlockEntityConstructor<BE extends BlockEntity> {
        BE create(
            StoragerBlockConfig cfg,
            BlockEntityType<BE> blockEntityType,
            BlockPos pos,
            BlockState state
        );
    }

    private static StoragerCommonStuff<ChestBlock, CustomChestBlockEntity> registerChest(
        StoragerBlockConfig cfg
    ) {
        return registerCommon(cfg, CustomChestBlock::new, CustomChestBlockEntity::new);
    }

    private static StoragerCommonStuff<BarrelBlock, CustomBarrelBlockEntity> registerBarrel(
        StoragerBlockConfig cfg
    ) {
        return registerCommon(cfg, CustomBarrelBlock::new, CustomBarrelBlockEntity::new);
    }


    private static <B extends Block, BE extends BlockEntity> StoragerCommonStuff<B, BE> registerCommon(
        StoragerBlockConfig cfg,
        CustomStorageBlockConstructor<B, BE> a,
        CustomStorageBlockEntityConstructor<BE> b
    ) {
        Identifier id = cfg.id();
        ResourceKeys keys = ResourceKeys.create(id);

        AtomicReference<BlockEntityType<BE>> blockEntityRef = new AtomicReference<>();
        B block = a.create(cfg, keys, blockEntityRef::get);
        BlockItem item = new BlockItem(block, new Item.Properties().setId(keys.item()));
        blockEntityRef.set(new BlockEntityType<>(
            (pos, state) -> b.create(
                cfg,
                blockEntityRef.get(),
                pos,
                state
            ), Set.of(block)
        ));
        BlockEntityType<BE> blockEntity = blockEntityRef.get();

        Registry.register(BuiltInRegistries.BLOCK, keys.block(), block);
        Registry.register(BuiltInRegistries.ITEM, keys.item(), item);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, keys.blockEntity(), blockEntity);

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

        return new StoragerCommonStuff<>(cfg, keys, block, item, blockEntity);
    }
}

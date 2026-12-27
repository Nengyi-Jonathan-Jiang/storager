package com.njonathanj.storager.client;

import com.njonathanj.storager.Storager;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.StoragerCommon;
import com.njonathanj.storager.block.entity.ExtendedMenuTypes;
import com.njonathanj.storager.client.block.entity.CustomChestRenderer;
import com.njonathanj.storager.client.screen.PagedChestScreen;
import com.njonathanj.storager.DynamicResources;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.LidBlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class StoragerClient implements ClientModInitializer {
    private final Map<String, String> translation = new HashMap<>();

    @Override
    public void onInitializeClient() {
        for (int numRows = 7; numRows <= ExtendedMenuTypes.MAX_NUM_ROWS; numRows++) {
            MenuScreens.register(ExtendedMenuTypes.get(numRows), PagedChestScreen::new);
        }

        for (var chest : StoragerCommon.CUSTOM_CHESTS) handleChest(chest);
        for (var barrel : StoragerCommon.CUSTOM_BARRELS) handleBarrel(barrel);

        String lang_en_us_json = "{\n  %s\n}".formatted(translation
            .entrySet()
            .stream()
            .map(entry -> "\"%s\": \"%s\"".formatted(entry.getKey(), entry.getValue()))
            .collect(Collectors.joining(",\n  ")));
        DynamicResources.client(Storager.id("lang/en_us.json"), lang_en_us_json);
    }

    private void handleChest(StoragerCommon.StoragerCommonStuff<?, ? extends LidBlockEntity> chest) {
        StoragerBlockConfig cfg = chest.cfg();
        Identifier id = cfg.id();

        BlockEntityRenderers.register(
            chest.blockEntity(),
            (context) -> new CustomChestRenderer<>(cfg, context)
        );

        DynamicResources.client(
            Storager.fmt(id, "blockstates/{}.json"), """
                {
                  "variants": {
                    "": {
                      "model": "minecraft:block/chest"
                    }
                  }
                }
                """
        );
        DynamicResources.client(
            Storager.fmt(id, "items/{}.json"), """
                {
                  "model": {
                    "type": "minecraft:special",
                    "base": "minecraft:item/chest",
                    "model": {
                      "type": "minecraft:chest",
                      "texture": "%s"
                    }
                  }
                }
                """.formatted(id)
        );

        cfg.defaultTranslation().ifPresent(s -> {
            translation.put(cfg.itemTranslationKey(), s);
            translation.put(cfg.blockTranslationKey(), s);
            translation.put(cfg.containerTranslationKey(), s);
            translation.put(cfg.doubleContainerTranslationKey(), "Large " + s);
        });
    }

    private void handleBarrel(StoragerCommon.StoragerCommonStuff<?, ?> barrel) {
        StoragerBlockConfig cfg = barrel.cfg();
        Identifier id = cfg.id();

        DynamicResources.client(
            Storager.fmt(id, "blockstates/{}.json"), """
                {
                  "variants": {
                    "facing=down,open=false": {
                      "model": "{}",
                      "x": 180
                    },
                    "facing=down,open=true": {
                      "model": "{}_open",
                      "x": 180
                    },
                    "facing=east,open=false": {
                      "model": "{}",
                      "x": 90,
                      "y": 90
                    },
                    "facing=east,open=true": {
                      "model": "{}_open",
                      "x": 90,
                      "y": 90
                    },
                    "facing=north,open=false": {
                      "model": "{}",
                      "x": 90
                    },
                    "facing=north,open=true": {
                      "model": "{}_open",
                      "x": 90
                    },
                    "facing=south,open=false": {
                      "model": "{}",
                      "x": 90,
                      "y": 180
                    },
                    "facing=south,open=true": {
                      "model": "{}_open",
                      "x": 90,
                      "y": 180
                    },
                    "facing=up,open=false": {
                      "model": "{}"
                    },
                    "facing=up,open=true": {
                      "model": "{}_open"
                    },
                    "facing=west,open=false": {
                      "model": "{}",
                      "x": 90,
                      "y": 270
                    },
                    "facing=west,open=true": {
                      "model": "{}_open",
                      "x": 90,
                      "y": 270
                    }
                  }
                }
                """.replace("{}", Storager.fmt(id, "block/{}").toString())
        );
        DynamicResources.client(
            Storager.fmt(id, "models/block/{}.json"), """
                {
                  "parent": "minecraft:block/cube_bottom_top",
                  "textures": {
                    "bottom": "minecraft:block/barrel_bottom",
                    "side": "%s",
                    "top": "minecraft:block/barrel_top"
                  }
                }
                """.formatted(Storager.fmt(id, "block/{}"))
        );
        DynamicResources.client(
            Storager.fmt(id, "models/block/{}_open.json"), """
                {
                  "parent": "minecraft:block/cube_bottom_top",
                  "textures": {
                    "bottom": "minecraft:block/barrel_bottom",
                    "side": "%s",
                    "top": "minecraft:block/barrel_top_open"
                  }
                }
                """.formatted(Storager.fmt(id, "block/{}"))
        );
        DynamicResources.client(
            Storager.fmt(id, "items/{}.json"), """
                {
                  "model": {
                    "type": "minecraft:model",
                    "model": "%s"
                  }
                }
                """.formatted(Storager.fmt(id, "block/{}"))
        );

        cfg.defaultTranslation().ifPresent(s -> {
            translation.put(cfg.itemTranslationKey(), s);
            translation.put(cfg.blockTranslationKey(), s);
            translation.put(cfg.containerTranslationKey(), s);
        });
    }
}
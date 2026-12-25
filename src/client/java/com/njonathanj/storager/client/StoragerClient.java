package com.njonathanj.storager.client;

import com.njonathanj.storager.Storager;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.StorageBlocks;
import com.njonathanj.storager.client.block.entity.StoragerChestRenderer;
import com.njonathanj.storager.DynamicResources;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class StoragerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Map<String, String> translation = new HashMap<>();

        for (var chest : StorageBlocks.CUSTOM_CHESTS) {
            StoragerBlockConfig cfg = chest.common().cfg();
            Identifier id = cfg.id();

            BlockEntityRenderers.register(
                chest.blockEntity(),
                (context) -> new StoragerChestRenderer<>(cfg, context)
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

        String lang_en_us_json = "{\n  %s\n}".formatted(translation
            .entrySet()
            .stream()
            .map(entry -> "\"%s\": \"%s\"".formatted(entry.getKey(), entry.getValue()))
            .collect(Collectors.joining(",\n  ")));
        DynamicResources.client(Storager.id("lang/en_us.json"), lang_en_us_json);
    }
}
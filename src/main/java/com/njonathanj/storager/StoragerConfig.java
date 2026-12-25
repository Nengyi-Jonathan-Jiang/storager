package com.njonathanj.storager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StoragerConfig {
    private StoragerConfig() { }

    public record StoragerBlockConfig(
        Identifier id,
        StoragerType type,
        int numRows,
        Block base,
        Optional<String> defaultTranslation
    ) {
        public String itemTranslationKey() {
            return id.toLanguageKey("item");
        }

        public String blockTranslationKey() {
            return id.toLanguageKey("block");
        }

        public String containerTranslationKey() {
            return id.toLanguageKey("container");
        }

        public String doubleContainerTranslationKey() {
            return id.withSuffix("_double").toLanguageKey("container");
        }
    }

    private static final Path CONFIG_PATH = FabricLoader
        .getInstance()
        .getConfigDir()
        .resolve("storager.json5");

    private static final String defaultConfig = """
        {
          // ID prefix for the generated blocks/items
          copper: {
            // Number of extra storage rows per block. May not be negative
            additionalRows: 1,
            // If present, generates a _chest with this name
            chest: "Copper Reinforced Chest",
            // If present, generates a _barrel with this name
            barrel: "Copper Reinforced Barrel",
            // If present, generates a _mini_barrel with this name
            miniBarrel: "Copper Reinforced Mini Barrel",
            // If present, inherits hardness, etc. properties from this vanilla block
            base: "minecraft:copper_block"
          },
          iron: {
            additionalRows: 2,
            chest: "Iron Reinforced Chest",
            barrel: "Iron Reinforced Barrel",
            miniBarrel: "Iron Reinforced Mini Barrel",
            base: "minecraft:iron_block"
          },
          gold: {
            additionalRows: 3,
            chest: "Gold Reinforced Chest",
            barrel: "Gold Reinforced Barrel",
            miniBarrel: "Gold Reinforced Mini Barrel",
            base: "minecraft:gold_block"
          },
          diamond: {
            additionalRows: 6,
            chest: "Diamond Reinforced Chest",
            barrel: "Diamond Reinforced Barrel",
            miniBarrel: "Diamond Reinforced Mini Barrel",
            base: "minecraft:diamond_block"
          }
        }
        """;

    public static StoragerBlockConfig[] readFromConfigFile() {
        String json;
        try {
            if (Files.exists(CONFIG_PATH)) json = Files.readString(CONFIG_PATH);
            else Files.writeString(CONFIG_PATH, json = defaultConfig);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return parseStoragerConfigJSON(json);
    }

    private static StoragerBlockConfig[] parseStoragerConfigJSON(String jsonString) {
        Type jsonType = new TypeToken<Map<String, JSONStoragerMaterial>>() { }.getType();
        Map<String, JSONStoragerMaterial> parsed = gson.fromJson(jsonString, jsonType);

        List<StoragerBlockConfig> res = new ArrayList<>();
        parsed.forEach((idPrefix, json) -> {
            Identifier baseID = json.base == null
                ? BuiltInRegistries.BLOCK.getKey(Blocks.CHEST)
                : Identifier.parse(json.base);
            if (!baseID.getNamespace().equals(Identifier.DEFAULT_NAMESPACE))
                throw new RuntimeException("Base block must a vanilla block");
            Block base = BuiltInRegistries.BLOCK.getValue(baseID);

            int rows = 3 + json.additionalRows;

            Optional
                .ofNullable(json.chest)
                .map(s -> makeBlockConfig(idPrefix, StoragerType.CHEST, rows, base, s))
                .ifPresent(res::addLast);

            Optional
                .ofNullable(json.barrel)
                .map(s -> makeBlockConfig(idPrefix, StoragerType.BARREL, rows, base, s))
                .ifPresent(res::addLast);

            Optional
                .ofNullable(json.miniBarrel)
                .map(s -> makeBlockConfig(idPrefix, StoragerType.MINI_BARREL, rows, base, s))
                .ifPresent(res::addLast);
        });

        return res.toArray(StoragerBlockConfig[]::new);
    }

    private record JSONStoragerMaterial(
        int additionalRows, String chest, String barrel, String miniBarrel, String base
    ) { }

    private static final Gson gson = new GsonBuilder().setStrictness(Strictness.LENIENT).create();

    private static StoragerBlockConfig makeBlockConfig(
        String idPrefix,
        StoragerType type,
        int numContainerRows,
        Block base,
        String translation
    ) {
        return new StoragerBlockConfig(
            Storager.id(idPrefix + "_" + type.suffix),
            type,
            numContainerRows,
            base,
            translation.isEmpty() ? Optional.empty() : Optional.of(translation)
        );
    }


}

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
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public record StoragerConfig(CustomStorageType... materials) {
    private static final Path CONFIG_PATH = FabricLoader
        .getInstance()
        .getConfigDir()
        .resolve("storager.json5");

    private static final String defaultConfig = """
        {
          copper_chest: {        // Block/Item id (will create "storager:copper_chest")
            additionalRows: 1,   // Extra storage rows per block
            hasChest:       true, // Optional (default true) -- generates chest
            hasBarrel:      true, // Optional (default true) -- generates barrel
            hasMiniBarrel:  true, // Optional (default false) -- generates mini-barrel
            base: "minecraft:copper_block"  // Optional -- to inherit hardness, etc.
          },
          iron_chest: {
            additionalRows: 2,
            hasChest: true,
            hasBarrel: true,
            hasMiniBarrel: true,
            base: "minecraft:iron_block"
          },
          gold_chest: {
            additionalRows: 3,
            hasChest: true,
            hasBarrel: true,
            hasMiniBarrel: true,
            base: "minecraft:gold_block"
          },
          diamond_chest: {
            additionalRows: 6,
            hasChest: true,
            hasBarrel: true,
            hasMiniBarrel: true,
            base: "minecraft:diamond_block"
          }
        }
        """;

    private static final Gson gson = new GsonBuilder().setStrictness(Strictness.LENIENT).create();

    public record CustomStorageType(
        Identifier id,
        int additionalRows,
        boolean hasChest,
        boolean hasBarrel,
        boolean hasMiniBarrel,
        Block base
    ) {}

    public static StoragerConfig readFromConfigFile() {
        String json;
        try {
            if (Files.exists(CONFIG_PATH)) json = Files.readString(CONFIG_PATH);
            else Files.writeString(CONFIG_PATH, json = defaultConfig);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return parseStoragerConfigJSON(json);
    }

    private record JSONStoragerMaterial(
        int additionalRows, Boolean hasChest, Boolean hasBarrel, Boolean hasMiniBarrel, String base
    ) {}

    private static @NonNull StoragerConfig parseStoragerConfigJSON(String jsonString) {
        Type jsonType = new TypeToken<Map<String, JSONStoragerMaterial>>() {}.getType();
        Map<String, JSONStoragerMaterial> parsed = gson.fromJson(jsonString, jsonType);

        CustomStorageType[] materials = new CustomStorageType[parsed.size()];
        int i = 0;
        for (Map.Entry<String, JSONStoragerMaterial> entry : parsed.entrySet()) {
            String prefix = entry.getKey();
            JSONStoragerMaterial json = entry.getValue();

            Identifier baseID = json.base == null
                ? BuiltInRegistries.BLOCK.getKey(Blocks.CHEST)
                : Identifier.parse(json.base);

            String namespace = baseID.getNamespace();
            if (!namespace.equals(Identifier.DEFAULT_NAMESPACE)) {
                throw new RuntimeException("Base block must a vanilla block");
            }

            Block base = BuiltInRegistries.BLOCK.getValue(baseID);

            materials[i++] = new CustomStorageType(
                Storager.id(prefix),
                json.additionalRows,
                unwrapBoolean(json.hasChest, true),
                unwrapBoolean(json.hasBarrel, true),
                unwrapBoolean(json.hasMiniBarrel, false),
                base
            );
        }

        return new StoragerConfig(materials);
    }

    private static boolean unwrapBoolean(Boolean value, boolean defaultValue) {
        return value == null ? defaultValue : value;
    }
}

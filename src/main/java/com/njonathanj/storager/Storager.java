package com.njonathanj.storager;

import com.njonathanj.storager.block.StorageBlocks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class Storager implements ModInitializer {
    public static final String MOD_ID = "storager";

    // This logger is used to write text to the console and the log file.
    // It is considered best practice to use your mod id as the logger's name.
    // That way, it's clear which mod wrote info, warnings, and errors.
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        StoragerConfig config = StoragerConfig.readFromConfigFile();
        LOGGER.info(
            "Loaded storager config file with custom storage types {}",
            Arrays.stream(config.materials()).map(StoragerConfig.CustomStorageType::id).toList()
        );

        for (StoragerConfig.CustomStorageType mat : config.materials())
            StorageBlocks.register(mat);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}

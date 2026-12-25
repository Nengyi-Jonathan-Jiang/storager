package com.njonathanj.storager;

import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.StorageBlocks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.intellij.lang.annotations.PrintFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class Storager implements ModInitializer {
    public static final String MOD_ID = "storager";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /// Creates an identifier in our mod's namespace
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /// Formats an identifier in our mod's namespace. There must be exactly one `{}` in the
    /// output of the fmt string, which will be replaced with the given `Identifier`
    public static Identifier fmt(Identifier id, @PrintFormat String fmt, Object... args) {
        assert (id.getNamespace().equals(MOD_ID));
        assert (fmt.contains("{}"));
        assert fmt.indexOf("{}") == fmt.lastIndexOf("{}");
        return id.withPath(p -> fmt.replace("{}", p).formatted(args));
    }

    @Override
    public void onInitialize() {
        StoragerBlockConfig[] config = StoragerConfig.readFromConfigFile();
        LOGGER.info(
            "Loaded storager config file with custom storage blocks {}",
            Arrays.stream(config).map(StoragerBlockConfig::id).toList()
        );

        StorageBlocks.registerAll(config);
    }
}

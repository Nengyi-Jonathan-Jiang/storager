package com.njonathanj.storager;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static net.minecraft.server.packs.repository.Pack.*;

@SuppressWarnings("NullableProblems")
public class DynamicResources extends AbstractPackMetadataResources
    implements PackResources, RepositorySource {

    private static final Map<String, Map<String, Map<String, IoSupplier<InputStream>>>>
        clientResources = new HashMap<>(), serverResources = new HashMap<>();

    private static final int MAX_FORMAT = 121;
    private static final byte[] PACK_META_CONTENTS = """
        {"pack":{"pack_format":15,"supported_formats":[15,%s],"min_format":15,"max_format":%s,"description":"Storager dynamic resources"}}
        """.formatted(MAX_FORMAT, MAX_FORMAT).getBytes(StandardCharsets.UTF_8);

    public static void addResource(
        Identifier location,
        IoSupplier<InputStream> contents,
        PackType type
    ) {
        String namespace = location.getNamespace();
        String path = location.getPath();
        int split = path.indexOf('/');
        while (split != -1) {
            String directory = path.substring(0, split);
            String remainingPath = path.substring(split + 1);
            resourcesForType(type)
                .computeIfAbsent(namespace, _ -> new HashMap<>())
                .computeIfAbsent(directory, _ -> new HashMap<>())
                .put(remainingPath, contents);
            split = path.indexOf('/', split + 1);
        }

    }

    public static void client(Identifier location, String contents) {
        byte[] bytes = contents.getBytes(StandardCharsets.UTF_8);
        addResource(location, () -> new ByteArrayInputStream(bytes), PackType.CLIENT_RESOURCES);
        Storager.LOGGER.debug("Added dynamic client resource {}\n{}", location, contents);
    }

    public static void server(Identifier location, String contents) {
        byte[] bytes = contents.getBytes(StandardCharsets.UTF_8);
        addResource(location, () -> new ByteArrayInputStream(bytes), PackType.SERVER_DATA);
        Storager.LOGGER.debug("Added dynamic server resource {}\n{}", location, contents);
    }

    private static Map<String, Map<String, Map<String, IoSupplier<InputStream>>>> resourcesForType(
        PackType type
    ) {return type == PackType.SERVER_DATA ? serverResources : clientResources;}

    public static final DynamicResources INSTANCE = new DynamicResources();

    private DynamicResources() {
        super(new PackLocationInfo(
            Storager.MOD_ID + ":dynamic_resources",
            Component.literal("Storager dynamic resources"),
            PackSource.BUILT_IN,
            Optional.empty()
        ));
    }

    @Override // PackResources
    public Set<String> getNamespaces(PackType type) {
        return resourcesForType(type).keySet();
    }

    @Override // PackResources
    public IoSupplier<InputStream> getRootResource(String... path) {
        if (path.length != 1 || !path[0].equals("pack.mcmeta")) return null;
        return () -> new ByteArrayInputStream(PACK_META_CONTENTS);
    }

    @Override // PackResources
    public IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        for (var namespace : resourcesForType(type).entrySet()) {
            for (var directory : namespace.getValue().entrySet()) {
                for (var resource : directory.getValue().entrySet()) {
                    if (location.equals(Identifier.fromNamespaceAndPath(
                        namespace.getKey(),
                        directory.getKey() + "/" + resource.getKey()
                    ))) return resource.getValue();
                }
            }
        }

        return null;
    }

    @Override // PackResources
    public void listResources(
        PackType type,
        String namespace,
        String directory,
        ResourceOutput output
    ) {
        resourcesForType(type)
            .getOrDefault(namespace, Map.of())
            .getOrDefault(directory, Map.of())
            .forEach((key, value) -> output.accept(
                Identifier.fromNamespaceAndPath(
                    namespace,
                    "%s/%s".formatted(directory, key)
                ),
                value
            ));
    }

    @Override // PackResources
    public void close() {}

    @Override // RepositorySource
    public void loadPacks(Consumer<Pack> consumer) {
        PackLocationInfo info = location();
        if (!clientResources.isEmpty()) loadSelfAsPack(consumer, info, PackType.CLIENT_RESOURCES);
        if (!serverResources.isEmpty()) loadSelfAsPack(consumer, info, PackType.SERVER_DATA);
    }

    private void loadSelfAsPack(Consumer<Pack> packConsumer, PackLocationInfo info, PackType type) {
        var config = new PackSelectionConfig(true, Position.TOP, true);

        var resourcesSupplier = new ResourcesSupplier() {
            public PackMetadataResources openMetadata(PackLocationInfo _1) {
                return DynamicResources.this;
            }

            public Stream<PackResources> openResources(PackLocationInfo _1, Metadata _2) {
                return Stream.of(DynamicResources.this);
            }
        };

        Pack pack = readMetaAndCreate(info, resourcesSupplier, type, config);
        if (pack == null) throw new RuntimeException("Could not load required dynamic pack!");
        packConsumer.accept(pack);
    }
}

package com.njonathanj.storager.block;

import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import com.njonathanj.storager.block.entity.ExtendedMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.DoubleBlockCombiner.Combiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.Objects;
import java.util.Optional;

@SuppressWarnings("NullableProblems")
public final class CustomChestMenuProviderCombiner
    implements Combiner<ChestBlockEntity, Optional<MenuProvider>> {
    private final StoragerBlockConfig cfg;

    public CustomChestMenuProviderCombiner(StoragerBlockConfig cfg) {
        this.cfg = cfg;
    }

    public Optional<MenuProvider> acceptDouble(
        ChestBlockEntity first,
        ChestBlockEntity second
    ) {
        return Optional.of(new ExtendedMenuProvider(
            first,
            second,
            cfg.doubleContainerTranslationKey()
        ));
    }

    public Optional<MenuProvider> acceptSingle(ChestBlockEntity container) {
        return Optional.of(new ExtendedMenuProvider(container, cfg.containerTranslationKey()));
    }

    public Optional<MenuProvider> acceptNone() {
        return Optional.empty();
    }
}

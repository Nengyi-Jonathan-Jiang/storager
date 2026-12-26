package com.njonathanj.storager.mixin;

import com.njonathanj.storager.DynamicResources;
import com.njonathanj.storager.Storager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.LinkedHashSet;
import java.util.Set;

@Mixin(PackRepository.class)
public class PackRepositoryMixin {
    @Shadow
    @Final
    @Mutable
    private Set<RepositorySource> sources;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void injectDynamicResources(RepositorySource[] sources, CallbackInfo ci) {
        Set<RepositorySource> mutableSources = new LinkedHashSet<>(this.sources);
        mutableSources.add(DynamicResources.INSTANCE);
        Storager.LOGGER.info("Successfully registered dynamic pack");
        this.sources = mutableSources;
    }
}
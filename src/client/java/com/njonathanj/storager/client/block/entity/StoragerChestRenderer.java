package com.njonathanj.storager.client.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.njonathanj.storager.Storager;
import com.njonathanj.storager.StoragerConfig.StoragerBlockConfig;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import org.jspecify.annotations.NonNull;

public class StoragerChestRenderer<T extends BlockEntity & LidBlockEntity>
    extends ChestRenderer<@NonNull T> {
    private final MultiblockChestResources<ChestModel> models;
    private final SpriteGetter sprites;
    private final MultiblockChestResources<Identifier> textureIDs;

    public StoragerChestRenderer(StoragerBlockConfig cfg, BlockEntityRendererProvider.Context context) {
        super(context);
        // Unfortunately, ChestRenderer has a few private fields. So we have to
        // duplicate its logic
        this.sprites = context.sprites();
        this.models = LAYERS.map((layer) -> new ChestModel(context.bakeLayer(layer)));
        this.textureIDs = new MultiblockChestResources<>(
            "",
            "_left",
            "_right"
        ).map(side ->
            Storager.fmt(cfg.id(), "entity/chest/{}%s", side)
        );
    }

    public void submit(
        final ChestRenderState state,
        final PoseStack poseStack,
        final SubmitNodeCollector submitNodeCollector,
        final @NonNull CameraRenderState camera
    ) {
        // More or less a copy of the logic in ChestRenderer, but with our custom textures inserted
        poseStack.pushPose();
        poseStack.mulPose(modelTransformation(state.facing));
        float open = state.open;
        open = 1.0F - open;
        open = 1.0F - open * open * open;
        SpriteId spriteId = new SpriteId(Sheets.CHEST_SHEET, textureIDs.select(state.type));
        ChestModel model = this.models.select(state.type);
        submitNodeCollector.submitModel(
            model,
            open,
            poseStack,
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            -1,
            spriteId,
            this.sprites,
            0
        );
        if (state.breakProgress != null) {
            submitNodeCollector.order(1).submitCrumblingOverlay(
                model,
                open,
                poseStack,
                spriteId.renderType(model.renderType()),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                -1,
                state.breakProgress
            );
        }

        poseStack.popPose();
    }
}

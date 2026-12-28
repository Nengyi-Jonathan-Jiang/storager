package com.njonathanj.storager.client.screen;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class HoverImageButton extends Button {
    protected final WidgetSprites sprites;

    public HoverImageButton(
        final int x,
        final int y,
        final int width,
        final int height,
        final WidgetSprites sprites,
        final Button.OnPress onPress,
        final Component message
    ) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.sprites = sprites;
    }

    public void extractContents(
        final GuiGraphicsExtractor graphics,
        final int mouseX,
        final int mouseY,
        final float a
    ) {
        Identifier sprite = this.sprites.get(this.isActive(), this.isHovered());
        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            sprite,
            this.getX(),
            this.getY(),
            this.width,
            this.height
        );
    }

    @Override
    protected void handleCursor(@NonNull GuiGraphicsExtractor graphics) {
        if (this.isHovered() && this.isActive()) graphics.requestCursor(CursorTypes.POINTING_HAND);
    }
}

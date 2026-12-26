package com.njonathanj.storager.client.screen;

import com.njonathanj.storager.Storager;
import com.njonathanj.storager.block.entity.ExtendedMenuTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.NonNull;

public class PagedChestScreen extends AbstractContainerScreen<ChestMenu> {
    private static final int PLAYER_INVENTORY_Y = 139;
    private static final int PLAYER_HOTBAR_Y = 197;
    private static final Identifier CONTAINER_BACKGROUND = Storager.id(
        "textures/gui/container/generic_54.png");
    private static final Identifier[] CONTAINER_BACKGROUND_END;

    static {
        CONTAINER_BACKGROUND_END = new Identifier[ExtendedMenuTypes.ROWS_PER_PAGE];
        for (int i = 1; i < ExtendedMenuTypes.ROWS_PER_PAGE; i++)
            CONTAINER_BACKGROUND_END[i - 1]
                = Storager.id("textures/gui/container/generic_54_%d.png".formatted(i));
    }

    private final int chestSlotCount;
    private int page;
    private Button previousPageButton;
    private Button nextPageButton;

    public PagedChestScreen(ChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 222);
        chestSlotCount = menu.getContainer().getContainerSize();
        inventoryLabelY = 128;
        setPage(0);
    }

    @Override
    protected void init() {
        super.init();

        previousPageButton = addRenderableWidget(new ImageButton(
            leftPos + 121, inventoryLabelY, 12, 12, new WidgetSprites(
            Storager.id("page/prev"),
            Storager.id("page/prev_disabled"),
            Storager.id("page/prev_focused")
        ), _ -> setPage(page - 1), Component.literal("Previous page")
        ));
        nextPageButton = addRenderableWidget(new ImageButton(
            leftPos + 161, inventoryLabelY, 12, 12, new WidgetSprites(
            Storager.id("page/next"),
            Storager.id("page/next_disabled"),
            Storager.id("page/next_focused")
        ), _ -> setPage(page + 1), Component.literal("Next page")
        ));
        updatePageControls();
    }

    @Override
    public void extractBackground(
        @NonNull GuiGraphicsExtractor graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        Identifier background = page < getPageCount() - 1 || menu.getRowCount() % 6 == 0
            ? CONTAINER_BACKGROUND
            : CONTAINER_BACKGROUND_END[(menu.getRowCount() % 6) - 1];

        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            background,
            leftPos,
            topPos,
            0.0F,
            0.0F,
            imageWidth,
            125,
            256,
            256
        );
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            background,
            leftPos,
            topPos + 125,
            0.0F,
            126.0F,
            imageWidth,
            96,
            256,
            256
        );
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);
        Component text = pageText();
        graphics.text(font, text, 147 - font.width(text) / 2, 128, 0xFF404040, false);
    }

    public int getPage() {
        return page;
    }

    public int getPageCount() {
        return (menu.getRowCount() + ExtendedMenuTypes.ROWS_PER_PAGE - 1) /
            ExtendedMenuTypes.ROWS_PER_PAGE;
    }

    protected void setPage(int page) {
        this.page = Math.clamp(page, 0, getPageCount() - 1);

        int firstRow = this.page * ExtendedMenuTypes.ROWS_PER_PAGE;
        for (int menuSlot = 0; menuSlot < menu.slots.size(); menuSlot++) {
            Slot previous = menu.slots.get(menuSlot);
            Slot replacement;
            if (menuSlot < chestSlotCount) {
                int row = menuSlot / 9;
                boolean active = row >= firstRow &&
                    row < firstRow + ExtendedMenuTypes.ROWS_PER_PAGE;
                int x = active ? 8 + menuSlot % 9 * 18 : -1000;
                int y = active ? 18 + (row - firstRow) * 18 : -1000;
                replacement = new PagedSlot(
                    previous.container,
                    previous.getContainerSlot(),
                    x,
                    y,
                    active
                );
            } else {
                int playerSlot = menuSlot - chestSlotCount;
                int y = playerSlot < 27
                    ? PLAYER_INVENTORY_Y + playerSlot / 9 * 18
                    : PLAYER_HOTBAR_Y;
                replacement = new Slot(
                    previous.container,
                    previous.getContainerSlot(),
                    previous.x,
                    y
                );
            }
            replacement.index = previous.index;
            menu.slots.set(menuSlot, replacement);
        }

        updatePageControls();
    }

    private Component pageText() {
        return Component.literal("%d/%d".formatted(page + 1, getPageCount()));
    }

    private void updatePageControls() {
        if (previousPageButton == null) return;
        previousPageButton.active = page > 0;
        nextPageButton.active = page + 1 < getPageCount();
    }

    private static class PagedSlot extends Slot {
        private final boolean active;

        private PagedSlot(Container container, int index, int x, int y, boolean active) {
            super(container, index, x, y);
            this.active = active;
        }

        @Override
        public boolean isActive() {
            return active;
        }
    }
}
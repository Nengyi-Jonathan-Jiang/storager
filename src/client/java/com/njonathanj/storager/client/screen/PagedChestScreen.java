package com.njonathanj.storager.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;

public class PagedChestScreen extends AbstractContainerScreen<ChestMenu> {
    private static final int ROWS_PER_PAGE = 6;
    private static final int PLAYER_INVENTORY_Y = 139;
    private static final int PLAYER_HOTBAR_Y = 197;
    private static final Identifier CONTAINER_BACKGROUND = Identifier.withDefaultNamespace(
        "textures/gui/container/generic_54.png"
    );

    private final int chestSlotCount;
    private int page;
    private Button previousPageButton;
    private Button pageLabel;
    private Button nextPageButton;

    public PagedChestScreen(ChestMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 222);
        chestSlotCount = menu.getContainer().getContainerSize();
        inventoryLabelY = imageHeight - 94;
        setPage(0);
    }

    @Override
    protected void init() {
        super.init();

        int buttonY = topPos + 4;
        previousPageButton = addRenderableWidget(Button.builder(
            Component.literal("<"),
            button -> setPage(page - 1)
        ).bounds(leftPos + 118, buttonY, 18, 18).build());
        pageLabel = addRenderableWidget(Button.builder(
            pageText(),
            button -> {}
        ).bounds(leftPos + 136, buttonY, 22, 18).build());
        pageLabel.active = false;
        nextPageButton = addRenderableWidget(Button.builder(
            Component.literal(">"),
            button -> setPage(page + 1)
        ).bounds(leftPos + 158, buttonY, 18, 18).build());
        updatePageControls();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            CONTAINER_BACKGROUND,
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
            CONTAINER_BACKGROUND,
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

    public int getPage() {
        return page;
    }

    public int getPageCount() {
        return (menu.getRowCount() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE;
    }

    protected void setPage(int page) {
        this.page = Math.max(0, Math.min(page, getPageCount() - 1));

        int firstRow = this.page * ROWS_PER_PAGE;
        for (int menuSlot = 0; menuSlot < menu.slots.size(); menuSlot++) {
            Slot previous = menu.slots.get(menuSlot);
            Slot replacement;
            if (menuSlot < chestSlotCount) {
                int row = menuSlot / 9;
                boolean active = row >= firstRow && row < firstRow + ROWS_PER_PAGE;
                int x = active ? 8 + menuSlot % 9 * 18 : -1000;
                int y = active ? 18 + (row - firstRow) * 18 : -1000;
                replacement = new PagedSlot(previous.container, previous.getContainerSlot(), x, y, active);
            } else {
                int playerSlot = menuSlot - chestSlotCount;
                int y = playerSlot < 27
                    ? PLAYER_INVENTORY_Y + playerSlot / 9 * 18
                    : PLAYER_HOTBAR_Y;
                replacement = new Slot(previous.container, previous.getContainerSlot(), previous.x, y);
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
        pageLabel.setMessage(pageText());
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
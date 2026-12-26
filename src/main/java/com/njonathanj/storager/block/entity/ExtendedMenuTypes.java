package com.njonathanj.storager.block.entity;

import com.njonathanj.storager.Storager;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ExtendedMenuTypes {
    private final static @NotNull MenuType<ChestMenu>[] MENUS = createMenus();
    public static final int ROWS_PER_PAGE = 6;
    private static final int MAX_DOUBLE_CHEST_PAGES = 9;
    public static final int MAX_NUM_ROWS = MAX_DOUBLE_CHEST_PAGES * ROWS_PER_PAGE;

    public static MenuType<ChestMenu> get(int numRows) {
        if (numRows <= 0 || numRows > MENUS.length)
            throw new IllegalStateException("Invalid number of rows: " + numRows);
        return MENUS[numRows - 1];
    }

    public static ChestMenu create(int containerId, Inventory inventory, Container container) {
        if (container.getContainerSize() % 9 != 0)
            throw new AssertionError("For ExtendedMenuTypes, container size must be a multiple of 9");

        int numRows = container.getContainerSize() / 9;
        return new ChestMenu(
            ExtendedMenuTypes.get(numRows),
            containerId,
            inventory,
            container,
            numRows
        );
    }

    @SuppressWarnings("unchecked")
    private static MenuType<ChestMenu> @NonNull [] createMenus() {
        MenuType<ChestMenu>[] res = (new MenuType[MAX_NUM_ROWS]);

        // Why reinvent the wheel?
        res[0] = MenuType.GENERIC_9x1;
        res[1] = MenuType.GENERIC_9x2;
        res[2] = MenuType.GENERIC_9x3;
        res[3] = MenuType.GENERIC_9x4;
        res[4] = MenuType.GENERIC_9x5;
        res[5] = MenuType.GENERIC_9x6;

        for (int i = 6; i < MAX_NUM_ROWS; i++) {
            final int numRows = i + 1;
            res[i] = Registry.register(
                BuiltInRegistries.MENU, Storager.id("storager_9x%s".formatted(numRows)), new MenuType<>(
                    (final int containerId, final Inventory inventory) -> new ChestMenu(
                        res[numRows - 1],
                        containerId,
                        inventory,
                        new SimpleContainer(9 * numRows),
                        numRows
                    ), FeatureFlags.VANILLA_SET
                )
            );
        }

        return res;
    }
}

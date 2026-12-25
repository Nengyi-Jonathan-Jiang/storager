package com.njonathanj.storager.block.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ExtendedMenuTypes {
    private final static @NotNull MenuType<ChestMenu>[] STORAGER_MENUS = createMenus();

    public static MenuType<ChestMenu> get(int numRows) {
        return switch (numRows) {
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            case 6 -> MenuType.GENERIC_9x6;
            default -> {
                int i = numRows - 6;
                if (numRows < 3 || i > STORAGER_MENUS.length)
                    throw new IllegalStateException("Invalid number of rows: " + numRows);

                yield STORAGER_MENUS[i];
            }
        };
    }

    private static final int MAX_DOUBLE_CHEST_PAGES = 9;

    @SuppressWarnings("unchecked")
    private static MenuType<ChestMenu> @NonNull [] createMenus() {
        int numExtraSizes = (MAX_DOUBLE_CHEST_PAGES - 1) * 6;
        MenuType<ChestMenu>[] res = (new MenuType[numExtraSizes]);

        for (int i = 0; i < numExtraSizes; i++) {
//            res[i] = register("storager_9x6", ChestMenu::sixRows);
            int numRows = i + 6;
            res[i] = Registry.register(
                BuiltInRegistries.MENU, "storager_9x%s".formatted(numRows), new MenuType<>(
                    (final int containerId, final Inventory inventory) -> new ChestMenu(
                        get(numRows),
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

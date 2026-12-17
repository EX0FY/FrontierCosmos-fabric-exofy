package com.exofy.frontiercosmos;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItems {
    public static final Item ASTRONOMY_ALBUM = register("astronomy_album", new AstronomyAlbumItem(new Item.Settings().maxCount(1)));
    public static final Item OPTICAL_GLASS = register("optical_glass", new Item(new Item.Settings()));
    public static final Item BRASS_MECHANISM = register("brass_mechanism", new Item(new Item.Settings()));
    public static final Item ASTRONOMICAL_LENS = register("astronomical_lens", new Item(new Item.Settings()));
    public static final Item METEORITE_FRAGMENT = register("meteorite_fragment", new Item(new Item.Settings()));
    public static final Item STARDUST = register("stardust", new Item(new Item.Settings()));

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, FrontierCosmos.id(name), item);
    }

    public static void initialize() {
        FrontierCosmos.LOGGER.info("Registered Frontier Cosmos items.");
    }
}

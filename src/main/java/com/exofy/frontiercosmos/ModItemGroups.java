package com.exofy.frontiercosmos;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItemGroups {
    public static final ItemGroup FRONTIER_COSMOS = Registry.register(
            Registries.ITEM_GROUP,
            FrontierCosmos.id("main"),
            FabricItemGroup.builder(FrontierCosmos.id("main"))
                    .displayName(Text.translatable("itemGroup.frontiercosmos.main"))
                    .icon(() -> new ItemStack(ModBlocks.FIELD_TELESCOPE))
                    .entries((context, entries) -> {
                        entries.add(ModBlocks.FIELD_TELESCOPE);
                        entries.add(ModBlocks.RESEARCH_TELESCOPE);
                        entries.add(ModBlocks.OBSERVATORY_TELESCOPE);
                        entries.add(ModBlocks.ASTRONOMY_EXHIBIT_STAND);
                        entries.add(ModItems.ASTRONOMY_ALBUM);
                        entries.add(ModItems.OPTICAL_GLASS);
                        entries.add(ModItems.BRASS_MECHANISM);
                        entries.add(ModItems.ASTRONOMICAL_LENS);
                        entries.add(ModItems.METEORITE_FRAGMENT);
                        entries.add(ModItems.STARDUST);
                        entries.add(ModItems.FIELD_TELESCOPE_UPGRADE);
                        entries.add(ModItems.OBSERVATORY_TELESCOPE_UPGRADE);
                    })
                    .build()
    );

    private ModItemGroups() {}

    public static void initialize() {
        FrontierCosmos.LOGGER.info("Registered Frontier Cosmos creative inventory tab.");
    }
}

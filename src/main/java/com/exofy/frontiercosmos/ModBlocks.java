package com.exofy.frontiercosmos;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlocks {
    public static final TelescopeBlock FIELD_TELESCOPE = registerTelescope(
            "field_telescope", 1, Block.Settings.copy(Blocks.COPPER_BLOCK).strength(3.0f));
    public static final TelescopeBlock RESEARCH_TELESCOPE = registerTelescope(
            "research_telescope", 2, Block.Settings.copy(Blocks.COPPER_BLOCK).strength(3.5f));
    public static final TelescopeBlock OBSERVATORY_TELESCOPE = registerTelescope(
            "observatory_telescope", 3, Block.Settings.copy(Blocks.COPPER_BLOCK).strength(4.0f));

    public static final Block ASTRONOMY_EXHIBIT_STAND = register("astronomy_exhibit_stand",
            new Block(Block.Settings.copy(Blocks.OAK_PLANKS).strength(2.0f)));

    private static TelescopeBlock registerTelescope(String name, int tier, Block.Settings settings) {
        TelescopeBlock block = new TelescopeBlock(tier, settings);
        Registry.register(Registries.BLOCK, FrontierCosmos.id(name), block);
        Registry.register(Registries.ITEM, FrontierCosmos.id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }

    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, FrontierCosmos.id(name), block);
        Registry.register(Registries.ITEM, FrontierCosmos.id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void initialize() {
        FrontierCosmos.LOGGER.info("Registered telescope tiers and museum exhibit stand.");
    }
}

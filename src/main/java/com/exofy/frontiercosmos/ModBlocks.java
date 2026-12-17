package com.exofy.frontiercosmos;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlocks {
    public static final Block FIELD_TELESCOPE = register("field_telescope",
            new Block(Block.Settings.copy(Blocks.COPPER_BLOCK).strength(3.0f)));
    public static final Block RESEARCH_TELESCOPE = register("research_telescope",
            new Block(Block.Settings.copy(Blocks.COPPER_BLOCK).strength(3.5f)));
    public static final Block OBSERVATORY_TELESCOPE = register("observatory_telescope",
            new Block(Block.Settings.copy(Blocks.COPPER_BLOCK).strength(4.0f)));
    public static final Block ASTRONOMY_EXHIBIT_STAND = register("astronomy_exhibit_stand",
            new Block(Block.Settings.copy(Blocks.OAK_PLANKS).strength(2.0f)));

    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, FrontierCosmos.id(name), block);
        Registry.register(Registries.ITEM, FrontierCosmos.id(name),
                new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void initialize() {
        FrontierCosmos.LOGGER.info("Registered Frontier Cosmos blocks and block items.");
    }
}

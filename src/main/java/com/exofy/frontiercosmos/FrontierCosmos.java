package com.exofy.frontiercosmos;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FrontierCosmos implements ModInitializer {
    public static final String MOD_ID = "frontiercosmos";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.initialize();
        LOGGER.info("Frontier Cosmos initialized — The Astronomer's Frontier.");
    }
}

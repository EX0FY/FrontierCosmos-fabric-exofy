package com.exofy.frontiercosmos;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import static net.minecraft.server.command.CommandManager.literal;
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
        ModItemGroups.initialize();
        ModNetworking.registerServerReceivers();
        registerTestCommand();
        LOGGER.info("Frontier Cosmos initialized — The Astronomer's Frontier.");
    }
    private static void registerTestCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(literal("frontiercosmos")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(literal("testkit").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            give(player, new ItemStack(ModBlocks.FIELD_TELESCOPE.asItem()));
                            give(player, new ItemStack(ModItems.FIELD_TELESCOPE_UPGRADE, 1));
                            give(player, new ItemStack(ModItems.OBSERVATORY_TELESCOPE_UPGRADE, 1));
                            give(player, new ItemStack(ModItems.ASTRONOMY_ALBUM, 1));
                            give(player, new ItemStack(ModItems.OPTICAL_GLASS, 8));
                            give(player, new ItemStack(ModItems.BRASS_MECHANISM, 4));
                            give(player, new ItemStack(ModItems.ASTRONOMICAL_LENS, 4));
                            context.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Frontier Cosmos test kit added. Set time to night and use the telescope."), false);
                            return 1;
                        }))));
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
    }
}

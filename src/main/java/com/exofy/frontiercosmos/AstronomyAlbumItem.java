package com.exofy.frontiercosmos;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class AstronomyAlbumItem extends Item {
    public AstronomyAlbumItem(Settings settings) { super(settings); }
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient && user instanceof net.minecraft.server.network.ServerPlayerEntity player) {
            ServerPlayNetworking.send(player, ModNetworking.OPEN_JOURNAL,
                    ModNetworking.createResearchStatePayload(player));
        }
        return TypedActionResult.success(user.getStackInHand(hand), world.isClient);
    }
}
package com.exofy.frontiercosmos;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class TelescopeBlock extends Block {
    private final int tier;

    public TelescopeBlock(int tier, Settings settings) {
        super(settings);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);

        if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
            if (tier == 1 && held.isOf(ModItems.FIELD_TELESCOPE_UPGRADE)) {
                upgrade(world, pos, ModBlocks.RESEARCH_TELESCOPE, player, hand);
                return ActionResult.CONSUME;
            }
            if (tier == 2 && held.isOf(ModItems.OBSERVATORY_TELESCOPE_UPGRADE)) {
                upgrade(world, pos, ModBlocks.OBSERVATORY_TELESCOPE, player, hand);
                return ActionResult.CONSUME;
            }

            long time = world.getTimeOfDay() % 24000L;
            boolean night = time >= 13000L && time <= 23000L;
            if (!night) {
                player.sendMessage(net.minecraft.text.Text.translatable(
                        "message.frontiercosmos.telescope.daytime"), true);
                return ActionResult.CONSUME;
            }

            ServerPlayNetworking.send(serverPlayer, ModNetworking.OPEN_TELESCOPE,
                    ModNetworking.createOpenPayload(tier, pos));
            ServerPlayNetworking.send(serverPlayer, ModNetworking.RESEARCH_STATE,
                    ModNetworking.createResearchStatePayload(serverPlayer));
        }
        return ActionResult.SUCCESS;
    }

    private void upgrade(World world, BlockPos pos, Block replacement,
                         PlayerEntity player, Hand hand) {
        world.setBlockState(pos, replacement.getDefaultState(), Block.NOTIFY_ALL);
        if (!player.getAbilities().creativeMode) {
            player.getStackInHand(hand).decrement(1);
        }
        player.sendMessage(net.minecraft.text.Text.translatable(
                "message.frontiercosmos.telescope.upgraded"), true);
    }
}

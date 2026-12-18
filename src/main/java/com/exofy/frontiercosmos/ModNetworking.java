package com.exofy.frontiercosmos;

import com.exofy.frontiercosmos.astronomy.CelestialCatalog;
import com.exofy.frontiercosmos.astronomy.ResearchManager;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Map;
import java.util.UUID;

public final class ModNetworking {
    public static final Identifier OPEN_TELESCOPE = FrontierCosmos.id("open_telescope");
    public static final Identifier RESEARCH_OBJECT = FrontierCosmos.id("research_object");
    public static final Identifier RESEARCH_STATE = FrontierCosmos.id("research_state");
    private static final Map<UUID, Map<String, Long>> LAST_RESEARCH = new HashMap<>();

    private ModNetworking() {}

    public static PacketByteBuf createOpenPayload(int tier, BlockPos pos) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(tier);
        buf.writeBlockPos(pos);
        return buf;
    }

    public static PacketByteBuf createResearchPayload(String objectId, BlockPos telescopePos) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(objectId, 64);
        buf.writeBlockPos(telescopePos);
        return buf;
    }

    public static PacketByteBuf createResearchStatePayload(ServerPlayerEntity player) {
        Map<String, Integer> progress = ResearchManager.getAllProgress(player);
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(progress.size());
        for (Map.Entry<String, Integer> entry : progress.entrySet()) {
            buf.writeString(entry.getKey(), 64);
            buf.writeVarInt(entry.getValue());
        }
        return buf;
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(RESEARCH_OBJECT,
                (server, player, handler, buf, responseSender) -> {
                    String objectId = buf.readString(64);
                    BlockPos telescopePos = buf.readBlockPos();
                    server.execute(() -> processResearch(player, objectId, telescopePos));
                });
    }

    private static void processResearch(ServerPlayerEntity player, String objectId, BlockPos telescopePos) {
        var object = CelestialCatalog.get(objectId);
        if (object == null || !player.getWorld().isChunkLoaded(telescopePos)) return;
        if (player.squaredDistanceTo(telescopePos.getX() + 0.5,
                telescopePos.getY() + 0.5, telescopePos.getZ() + 0.5) > 64.0) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.research.too_far"), true);
            return;
        }
        var block = player.getWorld().getBlockState(telescopePos).getBlock();
        if (!(block instanceof TelescopeBlock telescope)) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.research.no_telescope"), true);
            return;
        }

        long time = player.getWorld().getTimeOfDay() % 24000L;
        if (time < 13000L || time > 23000L) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.telescope.daytime"), true);
            return;
        }

        if (telescope.getTier() < object.requiredTier()) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.research.tier_required"), true);
            return;
        }

        long now = player.getWorld().getTime();
        Map<String, Long> playerCooldowns = LAST_RESEARCH.computeIfAbsent(player.getUuid(), ignored -> new HashMap<>());
        long previous = playerCooldowns.getOrDefault(objectId, Long.MIN_VALUE / 2);
        if (now - previous < 40L) return;
        playerCooldowns.put(objectId, now);

        int previousProgress = ResearchManager.getProgress(player, objectId);
        int researchAmount = switch (object.category()) {
            case "constellation" -> 100;
            case "star" -> 20;
            case "planet", "satellite", "comet" -> 10;
            default -> 5;
        };
        int updatedProgress = ResearchManager.addResearch(player, objectId, telescope.getTier(), researchAmount);
        ServerPlayNetworking.send(player, RESEARCH_STATE, createResearchStatePayload(player));

        if (previousProgress < 100 && updatedProgress >= 100) {
            net.minecraft.item.ItemStack reward = new net.minecraft.item.ItemStack(ModItems.STARDUST);
            if (!player.getInventory().insertStack(reward)) {
                player.dropItem(reward, false);
            }
            player.sendMessage(net.minecraft.text.Text.literal(
                    "Полное открытие: " + object.name() + " — получена звёздная пыль."), true);
        }
    }

}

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
import java.util.UUID;

public final class ModNetworking {
    public static final Identifier OPEN_TELESCOPE = FrontierCosmos.id("open_telescope");
    public static final Identifier RESEARCH_OBJECT = FrontierCosmos.id("research_object");
    private static final Map<UUID, Map<String, Long>> LAST_RESEARCH = new HashMap<>();

    private ModNetworking() {}

    public static PacketByteBuf createOpenPayload(int tier, BlockPos pos) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(tier);
        buf.writeBlockPos(pos);
        return buf;
    }

    public static PacketByteBuf createResearchPayload(String objectId) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(objectId, 64);
        return buf;
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(RESEARCH_OBJECT,
                (server, player, handler, buf, responseSender) -> {
                    String objectId = buf.readString(64);
                    server.execute(() -> processResearch(player, objectId));
                });
    }

    private static void processResearch(ServerPlayerEntity player, String objectId) {
        var object = CelestialCatalog.get(objectId);
        if (object == null) return;

        BlockPos telescopePos = player.getBlockPos();
        TelescopeBlock telescope = findNearbyTelescope(player);
        if (telescope == null) {
            player.sendMessage(net.minecraft.text.Text.literal("You must observe from a nearby telescope."), true);
            return;
        }

        long time = player.getWorld().getTimeOfDay() % 24000L;
        if (time < 13000L || time > 23000L) {
            player.sendMessage(net.minecraft.text.Text.translatable("message.frontiercosmos.telescope.daytime"), true);
            return;
        }

        if (telescope.getTier() < object.requiredTier()) {
            player.sendMessage(net.minecraft.text.Text.literal("This object requires a higher telescope level."), true);
            return;
        }

        long now = player.getWorld().getTime();
        Map<String, Long> playerCooldowns = LAST_RESEARCH.computeIfAbsent(player.getUuid(), ignored -> new HashMap<>());
        long previous = playerCooldowns.getOrDefault(objectId, Long.MIN_VALUE / 2);
        if (now - previous < 40L) return;
        playerCooldowns.put(objectId, now);

        ResearchManager.addResearch(player, objectId, telescope.getTier(), 5);
    }

    private static TelescopeBlock findNearbyTelescope(ServerPlayerEntity player) {
        BlockPos origin = player.getBlockPos();
        for (BlockPos pos : BlockPos.iterateOutwards(origin, 4, 3, 4)) {
            if (player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) continue;
            var block = player.getWorld().getBlockState(pos).getBlock();
            if (block instanceof TelescopeBlock telescope) return telescope;
        }
        return null;
    }
}

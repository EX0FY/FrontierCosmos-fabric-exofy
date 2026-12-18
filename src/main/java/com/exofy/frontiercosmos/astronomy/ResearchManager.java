package com.exofy.frontiercosmos.astronomy;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;

public final class ResearchManager {
    private ResearchManager() {
    }

    public static int getProgress(ServerPlayerEntity player, String objectId) {
        if (CelestialCatalog.get(objectId) == null) return 0;
        return PlayerAstronomyData.get(player.getServerWorld()).getProgress(player.getUuid(), objectId);
    }

    public static Map<String, Integer> getAllProgress(ServerPlayerEntity player) {
        return PlayerAstronomyData.get(player.getServerWorld()).getAllProgress(player.getUuid());
    }

    public static int addResearch(ServerPlayerEntity player, String objectId, int telescopeTier, int amount) {
        CelestialObject object = CelestialCatalog.get(objectId);
        if (object == null || telescopeTier < object.requiredTier()) {
            return getProgress(player, objectId);
        }
        int updated = PlayerAstronomyData.get(player.getServerWorld())
                .addProgress(player.getUuid(), objectId, amount);
        player.sendMessage(net.minecraft.text.Text.translatable(
                "message.frontiercosmos.research.progress", object.name(), updated), true);
        return updated;
    }
}

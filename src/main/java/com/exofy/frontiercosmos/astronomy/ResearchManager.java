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

    public static int getExperience(ServerPlayerEntity player) {
        return PlayerAstronomyData.get(player.getServerWorld()).getExperience(player.getUuid());
    }

    public static int getLevel(ServerPlayerEntity player) {
        return 1 + (int) Math.sqrt(getExperience(player) / 100.0);
    }

    public static int addResearch(ServerPlayerEntity player, String objectId, int telescopeTier, int amount) {
        CelestialObject object = CelestialCatalog.get(objectId);
        if (object == null || telescopeTier < object.requiredTier()) {
            return getProgress(player, objectId);
        }
        PlayerAstronomyData data = PlayerAstronomyData.get(player.getServerWorld());
        int previousProgress = data.getProgress(player.getUuid(), objectId);
        if (previousProgress >= 100) return previousProgress;
        int oldLevel = getLevel(player);
        int updated = data.addProgress(player.getUuid(), objectId, amount);
        if (updated > previousProgress) {
            data.addExperience(player.getUuid(), updated - previousProgress);
        }
        player.sendMessage(net.minecraft.text.Text.translatable(
                "message.frontiercosmos.research.progress", object.name(), updated), true);
        int newLevel = getLevel(player);
        if (newLevel > oldLevel) {
            player.sendMessage(net.minecraft.text.Text.literal(
                    "§bНовый уровень астронома: " + newLevel + " §7— точность наблюдений повышена."), false);
        }
        return updated;
    }
}

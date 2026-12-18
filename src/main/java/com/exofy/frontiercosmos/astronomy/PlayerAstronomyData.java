package com.exofy.frontiercosmos.astronomy;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerAstronomyData extends PersistentState {
    private final Map<UUID, Map<String, Integer>> progress = new HashMap<>();
    private final Map<UUID, Integer> experience = new HashMap<>();

    public static PlayerAstronomyData get(net.minecraft.server.world.ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(
                PlayerAstronomyData::fromNbt,
                PlayerAstronomyData::new,
                "frontiercosmos_player_astronomy"
        );
    }

    public int getProgress(UUID playerId, String objectId) {
        return progress.getOrDefault(playerId, Map.of()).getOrDefault(objectId, 0);
    }

    public Map<String, Integer> getAllProgress(UUID playerId) {
        return Collections.unmodifiableMap(new HashMap<>(progress.getOrDefault(playerId, Map.of())));
    }

    public int getExperience(UUID playerId) {
        return experience.getOrDefault(playerId, 0);
    }

    public int addExperience(UUID playerId, int amount) {
        if (amount <= 0) return getExperience(playerId);
        int updated = Math.min(2_000_000_000, getExperience(playerId) + amount);
        experience.put(playerId, updated);
        markDirty();
        return updated;
    }

    public int addProgress(UUID playerId, String objectId, int amount) {
        if (amount <= 0) return getProgress(playerId, objectId);
        Map<String, Integer> playerProgress = progress.computeIfAbsent(playerId, ignored -> new HashMap<>());
        int updated = Math.min(100, playerProgress.getOrDefault(objectId, 0) + Math.min(amount, 100));
        playerProgress.put(objectId, updated);
        markDirty();
        return updated;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound players = new NbtCompound();
        for (Map.Entry<UUID, Map<String, Integer>> playerEntry : progress.entrySet()) {
            NbtCompound discoveries = new NbtCompound();
            for (Map.Entry<String, Integer> entry : playerEntry.getValue().entrySet()) {
                discoveries.putInt(entry.getKey(), entry.getValue());
            }
            players.put(playerEntry.getKey().toString(), discoveries);
        }
        nbt.put("players", players);
        NbtCompound experienceNbt = new NbtCompound();
        for (Map.Entry<UUID, Integer> entry : experience.entrySet()) {
            experienceNbt.putInt(entry.getKey().toString(), entry.getValue());
        }
        nbt.put("experience", experienceNbt);
        return nbt;
    }

    public static PlayerAstronomyData fromNbt(NbtCompound nbt) {
        PlayerAstronomyData data = new PlayerAstronomyData();
        NbtCompound players = nbt.getCompound("players");
        NbtCompound experienceNbt = nbt.getCompound("experience");
        for (String uuidString : experienceNbt.getKeys()) {
            try {
                data.experience.put(UUID.fromString(uuidString), Math.max(0, experienceNbt.getInt(uuidString)));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed player keys.
            }
        }
        for (String uuidString : players.getKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                NbtCompound discoveries = players.getCompound(uuidString);
                Map<String, Integer> values = new HashMap<>();
                for (String objectId : discoveries.getKeys()) {
                    values.put(objectId, Math.max(0, Math.min(100, discoveries.getInt(objectId))));
                }
                data.progress.put(uuid, values);
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed player keys instead of breaking the entire save.
            }
        }
        return data;
    }
}

package com.exofy.frontiercosmos.astronomy;

import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CelestialCatalogTest {
    @Test
    void catalogContainsExactlySixtyUniqueObjects() {
        assertEquals(60, CelestialCatalog.all().size());
        Set<String> ids = new HashSet<>();
        for (CelestialObject object : CelestialCatalog.all()) {
            assertNotNull(object);
            assertFalse(object.id().isBlank());
            assertFalse(object.name().isBlank());
            assertFalse(object.description().isBlank());
            assertTrue(ids.add(object.id()), "Duplicate catalog id: " + object.id());
            assertTrue(object.requiredTier() >= 1 && object.requiredTier() <= 3,
                    "Invalid telescope tier for " + object.id());
        }
    }

    @Test
    void requiredConstellationsArePresent() {
        assertNotNull(CelestialCatalog.get("orion"));
        assertNotNull(CelestialCatalog.get("ursa_major"));
        assertNotNull(CelestialCatalog.get("cassiopeia"));
    }

    @Test
    void researchProgressIsClampedAndSaved() {
        UUID playerId = UUID.randomUUID();
        PlayerAstronomyData data = new PlayerAstronomyData();

        assertEquals(0, data.addProgress(playerId, "sirius", -5));
        assertEquals(45, data.addProgress(playerId, "sirius", 45));
        assertEquals(100, data.addProgress(playerId, "sirius", 500));
        assertEquals(100, data.addProgress(playerId, "sirius", 10));

        data.addExperience(playerId, 125);
        PlayerAstronomyData loaded = PlayerAstronomyData.fromNbt(data.writeNbt(new NbtCompound()));

        assertEquals(100, loaded.getProgress(playerId, "sirius"));
        assertEquals(125, loaded.getExperience(playerId));
    }

    @Test
    void malformedPlayerKeysDoNotBreakLoading() {
        NbtCompound saved = new NbtCompound();
        NbtCompound players = new NbtCompound();
        players.put("not-a-uuid", new NbtCompound());
        saved.put("players", players);
        NbtCompound experience = new NbtCompound();
        experience.putInt("also-not-a-uuid", 10);
        saved.put("experience", experience);

        assertDoesNotThrow(() -> PlayerAstronomyData.fromNbt(saved));
    }
}

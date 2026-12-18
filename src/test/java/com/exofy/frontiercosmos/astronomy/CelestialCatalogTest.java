package com.exofy.frontiercosmos.astronomy;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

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
    void coreConstellationsArePresent() {
        assertNotNull(CelestialCatalog.get("orion"));
        assertNotNull(CelestialCatalog.get("ursa_major"));
        assertNotNull(CelestialCatalog.get("cassiopeia"));
    }

    @Test
    void catalogEntriesHaveValidResearchCategories() {
        Set<String> categories = Set.of("star", "constellation", "planet",
                "satellite", "nebula", "galaxy", "comet", "anomaly");
        for (CelestialObject object : CelestialCatalog.all()) {
            assertTrue(categories.contains(object.category()),
                    "Unknown category for " + object.id() + ": " + object.category());
        }
    }
}

package com.exofy.frontiercosmos.astronomy;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CelestialCatalog {
    private static final Map<String, CelestialObject> OBJECTS = new LinkedHashMap<>();

    static {
        add("sirius", "Sirius", "star", 1, "The brightest star in Earth's night sky.");
        add("polaris", "Polaris", "star", 1, "The northern pole star.");
        add("betelgeuse", "Betelgeuse", "star", 1, "A red supergiant in Orion.");
        add("vega", "Vega", "star", 1, "A brilliant blue-white star in Lyra.");
        add("rigel", "Rigel", "star", 1, "A luminous blue supergiant in Orion.");
        add("orion", "Orion", "constellation", 1, "The Hunter, marked by three stars in a row.");
        add("ursa_major", "Ursa Major", "constellation", 1, "The Great Bear of the northern sky.");
        add("cassiopeia", "Cassiopeia", "constellation", 1, "A distinctive W-shaped constellation.");
        add("mars", "Mars", "planet", 2, "The red planet, a world of dust and ancient valleys.");
        add("jupiter", "Jupiter", "planet", 2, "A giant world with bands of clouds.");
        add("saturn", "Saturn", "planet", 2, "A gas giant surrounded by rings.");
        add("andromeda", "Andromeda Galaxy", "galaxy", 3, "A distant spiral galaxy beyond the Milky Way.");
    }

    private CelestialCatalog() {
    }

    private static void add(String id, String name, String category, int tier, String description) {
        OBJECTS.put(id, new CelestialObject(id, name, category, tier, description));
    }

    public static CelestialObject get(String id) {
        return OBJECTS.get(id);
    }

    public static Collection<CelestialObject> all() {
        return Collections.unmodifiableCollection(OBJECTS.values());
    }
}

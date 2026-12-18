package com.exofy.frontiercosmos.astronomy;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CelestialCatalog {
    private static final Map<String, CelestialObject> OBJECTS = new LinkedHashMap<>();

    static {
        // 15 stars
        add("sirius", "Sirius", "star", 1, "The brightest star in Earth's night sky.");
        add("polaris", "Polaris", "star", 1, "The northern pole star.");
        add("betelgeuse", "Betelgeuse", "star", 1, "A red supergiant in Orion.");
        add("vega", "Vega", "star", 1, "A brilliant blue-white star in Lyra.");
        add("rigel", "Rigel", "star", 1, "A luminous blue supergiant in Orion.");
        add("arcturus", "Arcturus", "star", 1, "An orange giant in Boötes.");
        add("capella", "Capella", "star", 1, "A bright giant star system in Auriga.");
        add("aldebaran", "Aldebaran", "star", 1, "The orange eye of Taurus.");
        add("procyon", "Procyon", "star", 1, "A bright star in Canis Minor.");
        add("altair", "Altair", "star", 1, "A rapidly rotating star in Aquila.");
        add("deneb", "Deneb", "star", 1, "A luminous supergiant in Cygnus.");
        add("spica", "Spica", "star", 1, "A blue-white binary star in Virgo.");
        add("antares", "Antares", "star", 1, "A red supergiant in Scorpius.");
        add("pollux", "Pollux", "star", 1, "An orange giant in Gemini.");
        add("regulus", "Regulus", "star", 1, "The heart of Leo.");
        add("bellatrix", "Bellatrix", "star", 1, "The western shoulder of Orion.");
        add("saiph", "Saiph", "star", 1, "The southeastern foot of Orion.");
        add("alnitak", "Alnitak", "star", 1, "The eastern star of Orion's Belt.");
        add("alnilam", "Alnilam", "star", 1, "The middle star of Orion's Belt.");
        add("mintaka", "Mintaka", "star", 1, "The western star of Orion's Belt.");
        add("dubhe", "Dubhe", "star", 1, "A pointer star in the Big Dipper.");
        add("merak", "Merak", "star", 1, "A pointer star in the Big Dipper.");
        add("phecda", "Phecda", "star", 1, "A star forming the bowl of the Big Dipper.");
        add("megrez", "Megrez", "star", 1, "The faint junction star of the Big Dipper.");
        add("alioth", "Alioth", "star", 1, "The brightest star in Ursa Major.");
        add("mizar", "Mizar", "star", 1, "A famous multiple star in Ursa Major.");
        add("alkaid", "Alkaid", "star", 1, "The star at the tip of the Big Dipper's handle.");
        add("schedar", "Schedar", "star", 1, "The brightest star in Cassiopeia.");
        add("caph", "Caph", "star", 1, "A bright star at the western end of Cassiopeia.");
        add("gamma_cassiopeiae", "Gamma Cassiopeiae", "star", 1, "The central star of Cassiopeia's W.");
        add("ruchbah", "Ruchbah", "star", 1, "A star in the eastern half of Cassiopeia.");
        add("segin", "Segin", "star", 1, "The eastern end star of Cassiopeia.");

        // 10 constellations
        add("orion", "Orion", "constellation", 1, "The Hunter, marked by three stars in a row.");
        add("ursa_major", "Ursa Major", "constellation", 1, "The Great Bear of the northern sky.");
        add("cassiopeia", "Cassiopeia", "constellation", 1, "A distinctive W-shaped constellation.");
        add("ursa_minor", "Ursa Minor", "constellation", 1, "The Little Bear, home of Polaris.");
        add("cygnus", "Cygnus", "constellation", 1, "The Swan crossing the Milky Way.");
        add("lyra", "Lyra", "constellation", 1, "A small northern constellation containing Vega.");
        add("scorpius", "Scorpius", "constellation", 1, "The Scorpion with its curved tail.");
        add("leo", "Leo", "constellation", 1, "The Lion, a spring constellation.");
        add("gemini", "Gemini", "constellation", 1, "The Twins, Castor and Pollux.");
        add("taurus", "Taurus", "constellation", 1, "The Bull, marked by the Hyades and Pleiades.");

        // 10 planets and dwarf planets
        add("mercury", "Mercury", "planet", 2, "The smallest planet, closest to the Sun.");
        add("venus", "Venus", "planet", 2, "A bright world wrapped in dense clouds.");
        add("earth", "Earth", "planet", 2, "The blue home world.");
        add("mars", "Mars", "planet", 2, "The red planet, a world of dust and ancient valleys.");
        add("jupiter", "Jupiter", "planet", 2, "A giant world with bands of clouds.");
        add("saturn", "Saturn", "planet", 2, "A gas giant surrounded by rings.");
        add("uranus", "Uranus", "planet", 2, "An ice giant rotating on its side.");
        add("neptune", "Neptune", "planet", 2, "A distant blue ice giant.");
        add("pluto", "Pluto", "planet", 2, "A small icy dwarf planet in the Kuiper Belt.");
        add("ceres", "Ceres", "planet", 2, "A dwarf planet in the asteroid belt.");

        // 7 natural satellites
        add("moon", "The Moon", "satellite", 2, "Earth's natural satellite, marked by ancient craters.");
        add("io", "Io", "satellite", 2, "A volcanic moon of Jupiter.");
        add("europa", "Europa", "satellite", 2, "An icy moon with a hidden ocean.");
        add("ganymede", "Ganymede", "satellite", 2, "The largest moon in the Solar System.");
        add("callisto", "Callisto", "satellite", 2, "A heavily cratered moon of Jupiter.");
        add("titan", "Titan", "satellite", 3, "Saturn's moon with lakes of liquid methane.");
        add("enceladus", "Enceladus", "satellite", 3, "An icy moon with water-rich plumes.");

        // 7 nebulae
        add("orion_nebula", "Orion Nebula", "nebula", 3, "A stellar nursery visible in Orion's sword.");
        add("crab_nebula", "Crab Nebula", "nebula", 3, "The remnant of an ancient stellar explosion.");
        add("ring_nebula", "Ring Nebula", "nebula", 3, "A glowing shell of gas around a dying star.");
        add("eagle_nebula", "Eagle Nebula", "nebula", 3, "A vast star-forming region with towering pillars.");
        add("lagoon_nebula", "Lagoon Nebula", "nebula", 3, "A bright emission nebula in Sagittarius.");
        add("horsehead_nebula", "Horsehead Nebula", "nebula", 3, "A dark cloud silhouetted against glowing gas.");
        add("helix_nebula", "Helix Nebula", "nebula", 3, "A nearby planetary nebula.");

        // 6 galaxies
        add("andromeda", "Andromeda Galaxy", "galaxy", 3, "A distant spiral galaxy beyond the Milky Way.");
        add("triangulum", "Triangulum Galaxy", "galaxy", 3, "A spiral galaxy in the Local Group.");
        add("whirlpool", "Whirlpool Galaxy", "galaxy", 3, "A grand-design spiral interacting with a companion.");
        add("sombrero", "Sombrero Galaxy", "galaxy", 3, "A galaxy with a bright bulge and dark dust lane.");
        add("large_magellanic_cloud", "Large Magellanic Cloud", "galaxy", 3, "A satellite galaxy of the Milky Way.");
        add("small_magellanic_cloud", "Small Magellanic Cloud", "galaxy", 3, "A nearby dwarf galaxy in the southern sky.");

        // 5 comets and anomalies
        add("halley", "Halley's Comet", "comet", 2, "A famous periodic comet returning to the inner Solar System.");
        add("encke", "Comet Encke", "comet", 2, "A short-period comet with a remarkably brief orbit.");
        add("tempel_tuttle", "Tempel-Tuttle", "comet", 2, "The comet associated with the Leonid meteor stream.");
        add("wandering_star", "The Wandering Star", "anomaly", 3, "A faint moving light that does not match known charts.");
        add("silent_signal", "The Silent Signal", "anomaly", 3, "A repeating pattern hidden among distant stars.");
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

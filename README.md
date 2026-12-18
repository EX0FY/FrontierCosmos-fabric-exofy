# Frontier Cosmos

Minecraft 1.20.1 astronomy and space exploration mod for Fabric.

## Requirements
- Minecraft 1.20.1
- Java 17
- Fabric Loader
- Fabric API

## Build and tests
With Gradle 8.6 and Java 17:
```bash
gradle build
```

The build runs the JUnit catalog integrity tests. The distributable JAR is created in `build/libs/`.

## Current milestone — 0.3.3
- Immersive celestial sky renderer and telescope HUD
- Three telescope tiers and server-authoritative research progress
- Persistent player discoveries and astronomy experience
- Star connection puzzles for Orion, Ursa Major and Cassiopeia
- Curated catalog of exactly 60 celestial objects
- Automated catalog integrity tests
- Telescope HUD projection uses the same world-space celestial direction and interpolated camera basis as the sky renderer

## Current limitations
- Celestial coordinates are still simplified fixed sky-dome coordinates, not date- and observer-based astronomical positions.
- Visual alignment and input behavior still require in-game client testing.
- Some catalog entries are not yet represented as independently targetable objects in the sky renderer.

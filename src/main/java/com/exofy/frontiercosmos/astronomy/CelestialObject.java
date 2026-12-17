package com.exofy.frontiercosmos.astronomy;

public record CelestialObject(
        String id,
        String name,
        String category,
        int requiredTier,
        String description
) {
}

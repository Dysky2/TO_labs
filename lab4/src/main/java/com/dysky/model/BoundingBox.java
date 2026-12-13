package com.dysky.model;

import java.util.Random;

/** Prostokąt, w którym losowane są zdarzenia. */
public class BoundingBox {
    private final double minLat, maxLat, minLon, maxLon;

    public BoundingBox(Coordinates a, Coordinates b) {
        this.minLat = Math.min(a.lat(), b.lat());
        this.maxLat = Math.max(a.lat(), b.lat());
        this.minLon = Math.min(a.lon(), b.lon());
        this.maxLon = Math.max(a.lon(), b.lon());
    }

    public double getMinLat() { return minLat; }
    public double getMaxLat() { return maxLat; }
    public double getMinLon() { return minLon; }
    public double getMaxLon() { return maxLon; }

    public Coordinates randomPoint(Random random) {
        return new Coordinates(
                minLat + random.nextDouble() * (maxLat - minLat),
                minLon + random.nextDouble() * (maxLon - minLon));
    }
}

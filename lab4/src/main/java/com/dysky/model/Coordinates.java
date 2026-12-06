package com.dysky.model;

/** Współrzędne geograficzne w stopniach dziesiętnych (WGS-84). */
public record Coordinates(double lat, double lon) {

    /** Odległość w km (wzór haversine). */
    public double distanceTo(Coordinates other) {
        double r = 6371.0;
        double dLat = Math.toRadians(other.lat - lat);
        double dLon = Math.toRadians(other.lon - lon);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(other.lat))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * r * Math.asin(Math.sqrt(a));
    }
}

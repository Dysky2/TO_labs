package com.dysky.model;

/** Współrzędne geograficzne w stopniach dziesiętnych (WGS-84). */
public record Coordinates(double lat, double lon) {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /** Odległość w km po powierzchni Ziemi (wzór haversine). */
    public double distanceTo(Coordinates other) {
        double phi1 = Math.toRadians(lat);
        double phi2 = Math.toRadians(other.lat);
        double dPhi = phi2 - phi1;
        double dLambda = Math.toRadians(other.lon - lon);

        double a = Math.sin(dPhi / 2) * Math.sin(dPhi / 2)
                + Math.cos(phi1) * Math.cos(phi2) * Math.sin(dLambda / 2) * Math.sin(dLambda / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }
}

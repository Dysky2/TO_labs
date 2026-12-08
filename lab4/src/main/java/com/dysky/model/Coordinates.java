package com.dysky.model;

/** Współrzędne geograficzne w stopniach dziesiętnych (WGS-84). */
public record Coordinates(double lat, double lon) {

    /** Odległość w km (euklidesowa na płaszczyźnie, aproksymacja równoprostokątna; dokładna na małych dystansach). */
    public double distanceTo(Coordinates other) {
        double r = 6371.0;
        double x = Math.toRadians(other.lon - lon) * Math.cos(Math.toRadians((lat + other.lat) / 2));
        double y = Math.toRadians(other.lat - lat);
        return r * Math.sqrt(x * x + y * y);
    }
}

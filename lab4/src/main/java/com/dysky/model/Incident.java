package com.dysky.model;

public class Incident {
    private static int counter = 0;

    private final int id;
    private final Coordinates location;
    private final boolean falseAlarm; // czy zdarzenie okaże się alarmem fałszywym
    private IncidentType type;
    private int missingVehicles; // ile samochodów jeszcze trzeba zadysponować

    public Incident(IncidentType type, Coordinates location, boolean falseAlarm) {
        this.id = ++counter;
        this.missingVehicles = type.getRequiredVehicles();
        this.type = type;
        this.location = location;
        this.falseAlarm = falseAlarm;
    }

    /** Wywoływane po dojeździe na miejsce. Zwraca true, jeśli to alarm fałszywy. */
    public synchronized boolean arrive() {
        if (falseAlarm) {
            type = IncidentType.AF;
        }
        return falseAlarm;
    }

    public synchronized boolean needsMoreVehicles() { return missingVehicles > 0; }

    public synchronized int getMissingVehicles() { return missingVehicles; }

    public synchronized void vehicleSent() { missingVehicles--; }

    public int getId() { return id; }
    public Coordinates getLocation() { return location; }
    public synchronized IncidentType getType() { return type; }

    @Override
    public String toString() {
        return String.format("Zdarzenie #%d [%s] (%.4f, %.4f)", id, getType(), location.lat(), location.lon());
    }
}

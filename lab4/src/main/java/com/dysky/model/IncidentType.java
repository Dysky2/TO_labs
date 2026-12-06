package com.dysky.model;

/** Rodzaj zdarzenia i liczba samochodów, które do niego jadą. */
public enum IncidentType {
    PZ(3),  // pożar
    MZ(2),  // miejscowe zagrożenie
    AF(0);  // alarm fałszywy (wychodzi na jaw dopiero na miejscu)

    private final int requiredVehicles;

    IncidentType(int requiredVehicles) {
        this.requiredVehicles = requiredVehicles;
    }

    public int getRequiredVehicles() {
        return requiredVehicles;
    }
}

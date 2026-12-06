package com.dysky.model;

import com.dysky.observer.Observer;
import com.dysky.strategy.TimeStrategy;

import java.util.ArrayList;
import java.util.List;

/** Jednostka ratowniczo-gaśnicza z 5 samochodami. Obserwuje SKKM (dostaje powiadomienia o zdarzeniach). */
public class FireUnit implements Observer<Incident> {
    public static final int VEHICLES_PER_UNIT = 5;

    private final String name;
    private final Coordinates location;
    private final List<Vehicle> vehicles = new ArrayList<>();

    public FireUnit(String name, Coordinates location, TimeStrategy travelTime, TimeStrategy workTime) {
        this.name = name;
        this.location = location;
        for (int i = 1; i <= VEHICLES_PER_UNIT; i++) {
            vehicles.add(new Vehicle(name + "/" + i, travelTime, workTime));
        }
    }

    /** Powiadomienie od SKKM: wysyła wolne samochody, dopóki zdarzenie potrzebuje jeszcze pojazdów. */
    @Override
    public void update(Incident incident) {
        for (Vehicle v : vehicles) {
            if (!incident.needsMoreVehicles()) {
                break;
            }
            if (v.dispatch(incident)) {
                incident.vehicleSent();
            }
        }
    }

    public String getName() { return name; }
    public Coordinates getLocation() { return location; }
    public List<Vehicle> getVehicles() { return vehicles; }
}

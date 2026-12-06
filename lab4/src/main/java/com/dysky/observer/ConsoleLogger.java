package com.dysky.observer;

import com.dysky.model.Incident;
import com.dysky.model.Vehicle;

/** Wypisuje na konsoli każdą zmianę stanu samochodu. */
public class ConsoleLogger implements Observer<Vehicle> {
    @Override
    public void update(Vehicle vehicle) {
        Incident incident = vehicle.getIncident();
        String where = incident == null ? "" : " (zdarzenie #" + incident.getId() + " " + incident.getType() + ")";
        System.out.println("   " + vehicle.getName() + ": " + vehicle.getState().getName() + where);
    }
}

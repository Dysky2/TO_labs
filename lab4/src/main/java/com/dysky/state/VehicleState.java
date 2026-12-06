package com.dysky.state;

import com.dysky.model.Vehicle;

/** Stan samochodu (wzorzec Stan). */
public interface VehicleState {
    String getName();

    boolean isFree();

    /** Wykonuje działanie w danym stanie (czeka) i przełącza samochód w następny stan. */
    void execute(Vehicle vehicle) throws InterruptedException;
}

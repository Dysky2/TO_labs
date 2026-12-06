package com.dysky.state;

import com.dysky.model.Vehicle;

public class FreeState implements VehicleState {
    @Override
    public String getName() { return "WOLNY"; }

    @Override
    public boolean isFree() { return true; }

    @Override
    public void execute(Vehicle vehicle) {
        // wolny samochód nic nie robi
    }
}

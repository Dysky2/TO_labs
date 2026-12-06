package com.dysky.state;

import com.dysky.model.Vehicle;

/** Powrót do jednostki macierzystej. Po powrocie samochód jest wolny. */
public class ReturningState implements VehicleState {
    @Override
    public String getName() { return "ZAJETY - powrot do jednostki"; }

    @Override
    public boolean isFree() { return false; }

    @Override
    public void execute(Vehicle vehicle) throws InterruptedException {
        Thread.sleep(vehicle.getTravelTime().getMillis());
        vehicle.setState(new FreeState());
    }
}

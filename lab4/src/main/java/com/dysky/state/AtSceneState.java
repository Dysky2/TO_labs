package com.dysky.state;

import com.dysky.model.Vehicle;

/** Działania na miejscu zdarzenia. */
public class AtSceneState implements VehicleState {
    @Override
    public String getName() { return "ZAJETY - dzialania na miejscu"; }

    @Override
    public boolean isFree() { return false; }

    @Override
    public void execute(Vehicle vehicle) throws InterruptedException {
        Thread.sleep(vehicle.getWorkTime().getMillis());
        vehicle.setState(new ReturningState());
    }
}

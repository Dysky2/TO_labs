package com.dysky.state;

import com.dysky.model.Vehicle;

/** Dojazd na miejsce zdarzenia. Po dojeździe wiadomo, czy to alarm fałszywy. */
public class EnRouteState implements VehicleState {
    @Override
    public String getName() { return "ZAJETY - dojazd na miejsce"; }

    @Override
    public boolean isFree() { return false; }

    @Override
    public void execute(Vehicle vehicle) throws InterruptedException {
        Thread.sleep(vehicle.getTravelTime().getMillis());
        if (vehicle.getIncident().arrive()) {
            vehicle.setState(new ReturningState());   // alarm fałszywy: od razu wracamy
        } else {
            vehicle.setState(new AtSceneState());     // prawdziwe zdarzenie: działamy
        }
    }
}

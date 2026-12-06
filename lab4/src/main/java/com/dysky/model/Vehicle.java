package com.dysky.model;

import com.dysky.observer.Observer;
import com.dysky.observer.Subject;
import com.dysky.state.EnRouteState;
import com.dysky.state.FreeState;
import com.dysky.state.VehicleState;
import com.dysky.strategy.TimeStrategy;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Samochód strażacki: podmiot obserwowany (zmiana stanu) i kontekst wzorca Stan. */
public class Vehicle implements Subject<Vehicle> {
    private final String name;
    private final TimeStrategy travelTime;
    private final TimeStrategy workTime;
    private final List<Observer<Vehicle>> observers = new CopyOnWriteArrayList<>();

    private VehicleState state = new FreeState();
    private Incident incident;

    public Vehicle(String name, TimeStrategy travelTime, TimeStrategy workTime) {
        this.name = name;
        this.travelTime = travelTime;
        this.workTime = workTime;
    }

    /** Wysyła samochód do zdarzenia. Działa tylko, gdy samochód jest wolny. */
    public synchronized boolean dispatch(Incident incident) {
        if (!state.isFree()) {
            return false;
        }
        this.incident = incident;
        setState(new EnRouteState());
        new Thread(this::drive).start();
        return true;
    }

    private void drive() {
        try {
            while (!getState().isFree()) {
                getState().execute(this);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void setState(VehicleState newState) {
        this.state = newState;
        notifyAllObservers(this);
        if (newState.isFree()) {
            incident = null;
        }
    }

    public synchronized VehicleState getState() { return state; }
    public synchronized boolean isFree() { return state.isFree(); }
    public synchronized Incident getIncident() { return incident; }
    public String getName() { return name; }
    public TimeStrategy getTravelTime() { return travelTime; }
    public TimeStrategy getWorkTime() { return workTime; }

    @Override
    public void addObserver(Observer<Vehicle> item) { observers.add(item); }

    @Override
    public void removeObserver(Observer<Vehicle> item) { observers.remove(item); }

    @Override
    public void notifyObserver(Observer<Vehicle> item, Vehicle data) { item.update(data); }

    @Override
    public void notifyAllObservers(Vehicle data) {
        for (Observer<Vehicle> o : observers) {
            notifyObserver(o, data);
        }
    }
}

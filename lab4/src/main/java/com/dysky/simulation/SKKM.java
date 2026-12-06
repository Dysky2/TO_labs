package com.dysky.simulation;

import com.dysky.model.FireUnit;
import com.dysky.model.Incident;
import com.dysky.model.UnitCollection;
import com.dysky.observer.Observer;
import com.dysky.observer.Subject;
import com.dysky.strategy.DispatchStrategy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Stanowisko Kierowania Komendanta Miejskiego.
 * Podmiot obserwowany: jednostki są jego obserwatorami i dostają powiadomienia o zdarzeniach.
 * Jest też kontekstem wzorca Strategia (kolejność powiadamiania jednostek).
 */
public class SKKM implements Subject<Incident> {
    private final UnitCollection units;
    private final List<Observer<Incident>> observers = new ArrayList<>();
    private DispatchStrategy strategy;

    public SKKM(UnitCollection units, DispatchStrategy strategy) {
        this.units = units;
        this.strategy = strategy;
        for (FireUnit unit : units) {
            addObserver(unit);
        }
    }

    public void setStrategy(DispatchStrategy strategy) {
        this.strategy = strategy;
    }

    /** Przyjmuje zgłoszenie i powiadamia kolejne jednostki, aż zdarzenie dostanie komplet samochodów. */
    public void report(Incident incident) {
        System.out.println(">> Nowe zgloszenie: " + incident);
        Iterator<FireUnit> order = strategy.order(incident, units);
        while (order.hasNext() && incident.needsMoreVehicles()) {
            notifyObserver(order.next(), incident);
        }
        if (incident.needsMoreVehicles()) {
            System.out.println("   Brak wolnych samochodow, brakuje: " + incident.getMissingVehicles());
        }
    }

    @Override
    public void addObserver(Observer<Incident> item) { observers.add(item); }

    @Override
    public void removeObserver(Observer<Incident> item) { observers.remove(item); }

    @Override
    public void notifyObserver(Observer<Incident> item, Incident data) { item.update(data); }

    @Override
    public void notifyAllObservers(Incident data) {
        for (Observer<Incident> o : observers) {
            notifyObserver(o, data);
        }
    }
}

package com.dysky.strategy;

import com.dysky.model.FireUnit;
import com.dysky.model.Incident;
import com.dysky.model.UnitCollection;

import java.util.Iterator;

/** Jednostki od najbliższej do najdalszej względem miejsca zdarzenia. */
public class NearestUnitStrategy implements DispatchStrategy {
    @Override
    public Iterator<FireUnit> order(Incident incident, UnitCollection units) {
        return units.nearestFirst(incident.getLocation());
    }
}

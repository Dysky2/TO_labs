package com.dysky.strategy;

import com.dysky.model.FireUnit;
import com.dysky.model.Incident;
import com.dysky.model.UnitCollection;

import java.util.Iterator;

/** Strategia ustalania kolejności, w jakiej SKKM powiadamia jednostki o zdarzeniu. */
public interface DispatchStrategy {
    Iterator<FireUnit> order(Incident incident, UnitCollection units);
}

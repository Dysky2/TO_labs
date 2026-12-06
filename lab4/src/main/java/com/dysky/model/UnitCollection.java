package com.dysky.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Kolekcja jednostek (Aggregate we wzorcu Iterator). */
public class UnitCollection implements Iterable<FireUnit> {
    private final List<FireUnit> units = new ArrayList<>();

    public void add(FireUnit unit) {
        units.add(unit);
    }

    /** Zwykły iterator po wszystkich jednostkach. */
    @Override
    public Iterator<FireUnit> iterator() {
        return units.iterator();
    }

    /** Iterator zwracający jednostki od najbliższej do najdalszej względem punktu. */
    public Iterator<FireUnit> nearestFirst(Coordinates point) {
        return new NearestUnitIterator(units, point);
    }
}

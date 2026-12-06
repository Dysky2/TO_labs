package com.dysky.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/** Konkretny iterator: jednostki posortowane wg odległości od punktu. */
public class NearestUnitIterator implements Iterator<FireUnit> {
    private final List<FireUnit> sorted;
    private int index = 0;

    public NearestUnitIterator(List<FireUnit> units, Coordinates point) {
        this.sorted = new ArrayList<>(units);
        this.sorted.sort(Comparator.comparingDouble(u -> u.getLocation().distanceTo(point)));
    }

    @Override
    public boolean hasNext() {
        return index < sorted.size();
    }

    @Override
    public FireUnit next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return sorted.get(index++);
    }
}

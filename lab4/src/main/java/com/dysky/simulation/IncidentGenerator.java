package com.dysky.simulation;

import com.dysky.model.BoundingBox;
import com.dysky.model.Incident;
import com.dysky.model.IncidentType;

import java.util.Random;

/** Losuje zdarzenia: 70% MZ, 30% PZ, a po dojeździe 5% okaże się AF. */
public class IncidentGenerator {
    private static final double MZ_PROBABILITY = 0.70;
    private static final double FALSE_ALARM_PROBABILITY = 0.05;

    private final BoundingBox area;
    private final Random random = new Random();

    public IncidentGenerator(BoundingBox area) {
        this.area = area;
    }

    public Incident next() {
        IncidentType type = random.nextDouble() < MZ_PROBABILITY ? IncidentType.MZ : IncidentType.PZ;
        boolean falseAlarm = random.nextDouble() < FALSE_ALARM_PROBABILITY;
        return new Incident(type, area.randomPoint(random), falseAlarm);
    }
}

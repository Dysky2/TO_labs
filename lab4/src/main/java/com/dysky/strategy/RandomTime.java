package com.dysky.strategy;

import java.util.concurrent.ThreadLocalRandom;

/** Losowy czas z przedziału [minSeconds, maxSeconds]. */
public class RandomTime implements TimeStrategy {
    private final double minSeconds;
    private final double maxSeconds;

    public RandomTime(double minSeconds, double maxSeconds) {
        this.minSeconds = minSeconds;
        this.maxSeconds = maxSeconds;
    }

    @Override
    public long getMillis() {
        double seconds = minSeconds + ThreadLocalRandom.current().nextDouble() * (maxSeconds - minSeconds);
        return (long) (seconds * 1000);
    }
}

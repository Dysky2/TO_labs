package com.dysky.strategy;

/** Strategia wyznaczania czasu (dojazd, działania). */
public interface TimeStrategy {
    long getMillis();
}

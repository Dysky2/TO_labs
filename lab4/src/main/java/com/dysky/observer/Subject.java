package com.dysky.observer;

public interface Subject<T> {
    void addObserver(Observer<T> item);

    void removeObserver(Observer<T> item);

    /** Powiadamia jednego obserwatora. */
    void notifyObserver(Observer<T> item, T data);

    /** Powiadamia wszystkich obserwatorów. */
    void notifyAllObservers(T data);
}

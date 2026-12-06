package com.dysky.observer;

public interface Observer<T> {
    /** Wywoływane przez podmiot obserwowany. */
    void update(T data);
}

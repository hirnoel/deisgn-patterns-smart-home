package com.smarthome.core;

public interface SensorSubject<T extends SensorObserver> {
    void subscribe(T observer);
    void unsubscribe(T observer);
}

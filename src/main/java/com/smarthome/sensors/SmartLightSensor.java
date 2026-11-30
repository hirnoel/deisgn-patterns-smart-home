package com.smarthome.sensors;

import com.smarthome.core.SensorObserver;
import com.smarthome.core.SensorSubject;
import com.smarthome.rules.AutomationRule;
import java.util.ArrayList;
import java.util.List;

public class SmartLightSensor implements SensorSubject<AutomationRule> {
    private String location;
    private double currentLightLevel = 100.0; // 100% means fully bright
    private final List<AutomationRule> observers = new ArrayList<>();

    public SmartLightSensor(String location) {
        this.location = location;
    }

    @Override
    public void subscribe(AutomationRule observer) {
        observers.add(observer);
    }

    public List<AutomationRule> getObservers() { return List.copyOf(observers); }

    @Override
    public void unsubscribe(AutomationRule observer) {
        observers.remove(observer);
    }

    // Called by your Simulation Engine to change the ambient light
    public void updateLightLevel(double newLightLevel) {
        System.out.println("\n[" + location + " Light Sensor] detects: " + newLightLevel + "% ambient light");
        this.currentLightLevel = newLightLevel;

        notifyObservers(currentLightLevel);
    }

    private void notifyObservers(double value) {
        for (SensorObserver observer : observers) {
            observer.onSensorUpdated(value);
        }
    }
}
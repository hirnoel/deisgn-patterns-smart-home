package com.smarthome.sensors;
import com.smarthome.core.SensorObserver;
import com.smarthome.core.SensorSubject;
import com.smarthome.rules.AutomationRule;
import java.util.ArrayList;
import java.util.List;

public class SmartHeatSensor implements SensorSubject<AutomationRule> {
    private String location;
    private double currentTemperature = 20.0;
    private final List<AutomationRule> observers = new ArrayList<>();

    public SmartHeatSensor(String location) {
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

    public void updateTemperature(double newTemp) {
        System.out.println("\n[" + location + " Heat Sensor] detects: " + newTemp + "°C");
        this.currentTemperature = newTemp;

        notifyObservers(currentTemperature);
    }

    private void notifyObservers(double value) {
        for (SensorObserver observer : observers) {
            observer.onSensorUpdated(value);
        }
    }
}
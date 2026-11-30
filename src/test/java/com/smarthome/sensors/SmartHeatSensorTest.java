package com.smarthome.sensors;

import com.smarthome.rules.AutomationRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SmartHeatSensorTest {

    private SmartHeatSensor sensor;

    @BeforeEach
    void setUp() {
        sensor = new SmartHeatSensor("Living Room");
    }

    @Test
    void subscribeAndUnsubscribeUpdatesObserverList() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.subscribe(rule);
        assertEquals(1, sensor.getObservers().size());
        assertTrue(sensor.getObservers().contains(rule));

        sensor.unsubscribe(rule);
        assertTrue(sensor.getObservers().isEmpty());
    }

    @Test
    void updateTemperatureNotifiesAllObservers() {
        AutomationRule rule1 = mock(AutomationRule.class);
        AutomationRule rule2 = mock(AutomationRule.class);

        sensor.subscribe(rule1);
        sensor.subscribe(rule2);

        sensor.updateTemperature(27.5);

        verify(rule1, times(1)).onSensorUpdated(27.5);
        verify(rule2, times(1)).onSensorUpdated(27.5);
    }

    @Test
    void updateTemperatureDoesNotNotifyUnsubscribedObservers() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.subscribe(rule);
        sensor.unsubscribe(rule);

        sensor.updateTemperature(27.5);

        verify(rule, never()).onSensorUpdated(anyDouble());
    }
}

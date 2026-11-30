package com.smarthome.sensors;

import com.smarthome.rules.AutomationRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SmartLightSensorTest {

    private SmartLightSensor sensor;

    @BeforeEach
    void setUp() {
        sensor = new SmartLightSensor("Bedroom");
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
    void updateLightLevelNotifiesAllObservers() {
        AutomationRule rule1 = mock(AutomationRule.class);
        AutomationRule rule2 = mock(AutomationRule.class);

        sensor.subscribe(rule1);
        sensor.subscribe(rule2);

        sensor.updateLightLevel(30.0);

        verify(rule1, times(1)).onSensorUpdated(30.0);
        verify(rule2, times(1)).onSensorUpdated(30.0);
    }

    @Test
    void updateLightLevelDoesNotNotifyUnsubscribedObservers() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.subscribe(rule);
        sensor.unsubscribe(rule);

        sensor.updateLightLevel(30.0);

        verify(rule, never()).onSensorUpdated(anyDouble());
    }
}

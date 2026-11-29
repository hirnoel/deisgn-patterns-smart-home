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
    void addAndRemoveRulesUpdatesList() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.addRule(rule);
        assertEquals(1, sensor.getRules().size());
        assertTrue(sensor.getRules().contains(rule));

        sensor.removeRule(rule);
        assertTrue(sensor.getRules().isEmpty());
    }

    @Test
    void updateTemperatureEvaluatesAllRules() {
        AutomationRule rule1 = mock(AutomationRule.class);
        AutomationRule rule2 = mock(AutomationRule.class);

        sensor.addRule(rule1);
        sensor.addRule(rule2);

        sensor.updateTemperature(27.5);

        verify(rule1, times(1)).evaluate(27.5);
        verify(rule2, times(1)).evaluate(27.5);
    }

    @Test
    void updateTemperatureDoesNotEvaluateRemovedRules() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.addRule(rule);
        sensor.removeRule(rule);

        sensor.updateTemperature(27.5);

        verify(rule, never()).evaluate(anyDouble());
    }
}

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
    void addAndRemoveRulesUpdatesList() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.addRule(rule);
        assertEquals(1, sensor.getRules().size());
        assertTrue(sensor.getRules().contains(rule));

        sensor.removeRule(rule);
        assertTrue(sensor.getRules().isEmpty());
    }

    @Test
    void updateLightLevelEvaluatesAllRules() {
        AutomationRule rule1 = mock(AutomationRule.class);
        AutomationRule rule2 = mock(AutomationRule.class);

        sensor.addRule(rule1);
        sensor.addRule(rule2);

        sensor.updateLightLevel(30.0);

        verify(rule1, times(1)).evaluate(30.0);
        verify(rule2, times(1)).evaluate(30.0);
    }

    @Test
    void updateLightLevelDoesNotEvaluateRemovedRules() {
        AutomationRule rule = mock(AutomationRule.class);

        sensor.addRule(rule);
        sensor.removeRule(rule);

        sensor.updateLightLevel(30.0);

        verify(rule, never()).evaluate(anyDouble());
    }
}

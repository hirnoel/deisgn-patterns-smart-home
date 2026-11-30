package com.smarthome.rules;

import com.smarthome.commands.Command;
import com.smarthome.hub.SmartHomeHub;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AutomationRuleTest {

    @Test
    void returnsRuleName() {
        SmartHomeHub mockHub = mock(SmartHomeHub.class);
        Command mockCommand = mock(Command.class);
        AutomationRule rule = new AutomationRule("Hot Room AC", temp -> temp >= 25.0, mockCommand, mockHub);

        assertEquals("Hot Room AC", rule.getRuleName());
    }

    @Test
    void executesCommandWhenConditionIsMet() {
        SmartHomeHub mockHub = mock(SmartHomeHub.class);
        Command mockCommand = mock(Command.class);
        AutomationRule rule = new AutomationRule("Hot Room AC", temp -> temp >= 25.0, mockCommand, mockHub);

        rule.evaluate(26.5);

        verify(mockHub, times(1)).executeCommand(mockCommand);
    }

    @Test
    void doesNotExecuteCommandWhenConditionIsNotMet() {
        SmartHomeHub mockHub = mock(SmartHomeHub.class);
        Command mockCommand = mock(Command.class);
        AutomationRule rule = new AutomationRule("Hot Room AC", temp -> temp >= 25.0, mockCommand, mockHub);

        rule.evaluate(22.0);

        verify(mockHub, never()).executeCommand(mockCommand);
    }

    @Test
    void sensorUpdateEvaluatesConditionAndExecutesCommand() {
        SmartHomeHub mockHub = mock(SmartHomeHub.class);
        Command mockCommand = mock(Command.class);
        AutomationRule rule = new AutomationRule("Hot Room AC", temp -> temp >= 25.0, mockCommand, mockHub);

        rule.onSensorUpdated(26.5);

        verify(mockHub, times(1)).executeCommand(mockCommand);
    }
}

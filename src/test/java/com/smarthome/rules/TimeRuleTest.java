package com.smarthome.rules;

import com.smarthome.commands.Command;
import com.smarthome.hub.SmartHomeHub;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class TimeRuleTest {

    @Test
    void shouldExecuteCommandWhenTimeMatches() {
        // 1. Arrange: Create fake (mock) versions of the hub and command
        SmartHomeHub mockHub = mock(SmartHomeHub.class);
        Command mockCommand = mock(Command.class);
        TimeRule rule = new TimeRule("Morning Blinds", "08:00", mockCommand, mockHub);

        rule.evaluate("08:00");

        verify(mockHub, times(1)).executeCommand(mockCommand);
    }

    @Test
    void shouldNotExecuteCommandWhenTimeDoesNotMatch() {
        // 1. Arrange
        SmartHomeHub mockHub = mock(SmartHomeHub.class);
        Command mockCommand = mock(Command.class);
        TimeRule rule = new TimeRule("Morning Blinds", "08:00", mockCommand, mockHub);

        rule.evaluate("07:50");

        verify(mockHub, never()).executeCommand(mockCommand);
    }
}

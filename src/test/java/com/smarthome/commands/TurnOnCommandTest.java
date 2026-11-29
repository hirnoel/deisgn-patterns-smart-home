package com.smarthome.commands;

import com.smarthome.core.SmartDevice;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class TurnOnCommandTest {

    @Test
    void executeCallsTurnOnOnDevice() {
        SmartDevice mockDevice = mock(SmartDevice.class);
        TurnOnCommand command = new TurnOnCommand(mockDevice);

        command.execute();

        verify(mockDevice, times(1)).turnOn();
        verify(mockDevice, never()).turnOff();
    }

    @Test
    void undoCallsTurnOffOnDevice() {
        SmartDevice mockDevice = mock(SmartDevice.class);
        TurnOnCommand command = new TurnOnCommand(mockDevice);

        command.undo();

        verify(mockDevice, times(1)).turnOff();
        verify(mockDevice, never()).turnOn();
    }
}

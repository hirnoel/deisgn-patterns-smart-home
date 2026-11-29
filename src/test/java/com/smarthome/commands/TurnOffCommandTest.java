package com.smarthome.commands;

import com.smarthome.core.SmartDevice;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class TurnOffCommandTest {

    @Test
    void executeCallsTurnOffOnDevice() {
        SmartDevice mockDevice = mock(SmartDevice.class);
        TurnOffCommand command = new TurnOffCommand(mockDevice);

        command.execute();

        verify(mockDevice, times(1)).turnOff();
        verify(mockDevice, never()).turnOn();
    }

    @Test
    void undoCallsTurnOnOnDevice() {
        SmartDevice mockDevice = mock(SmartDevice.class);
        TurnOffCommand command = new TurnOffCommand(mockDevice);

        command.undo();

        verify(mockDevice, times(1)).turnOn();
        verify(mockDevice, never()).turnOff();
    }
}

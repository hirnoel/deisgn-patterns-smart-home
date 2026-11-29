package com.smarthome.sensors;

import com.smarthome.security.SecuritySystem;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class SmartMotionSensorTest {

    @Test
    void detectMotionTriggersSecuritySystem() {
        SecuritySystem mockSecurity = mock(SecuritySystem.class);
        SmartMotionSensor sensor = new SmartMotionSensor("Hallway", mockSecurity);

        sensor.detectMotion();

        verify(mockSecurity, times(1)).triggerMotion();
    }
}

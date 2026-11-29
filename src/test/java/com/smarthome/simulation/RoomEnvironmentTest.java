package com.smarthome.simulation;

import com.smarthome.core.SmartDevice;
import com.smarthome.sensors.SmartHeatSensor;
import com.smarthome.sensors.SmartLightSensor;
import com.smarthome.sensors.SmartMotionSensor;
import com.smarthome.sensors.SmartSmokeDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoomEnvironmentTest {

    private RoomEnvironment room;

    @BeforeEach
    void setUp() {
        room = new RoomEnvironment("Living Room", 20.0);
    }

    @Test
    void initialStateHasNoSensorsOrDevices() {
        assertEquals("Living Room", room.getRoomName());
        assertEquals(20.0, room.getCurrentTemp(), 0.0001);
        assertTrue(room.getDevices().isEmpty());

        assertFalse(room.hasHeatSensor());
        assertFalse(room.hasLightSensor());
        assertFalse(room.hasMotionSensor());
        assertFalse(room.hasSmokeDetector());

        assertNull(room.getHeatSensor());
        assertNull(room.getLightSensor());
        assertNull(room.getMotionSensor());
        assertNull(room.getSmokeDetector());
    }

    @Test
    void settersAndAddersRegisterSensorsAndDevices() {
        SmartDevice mockDevice = mock(SmartDevice.class);
        SmartHeatSensor mockHeat = mock(SmartHeatSensor.class);
        SmartLightSensor mockLight = mock(SmartLightSensor.class);
        SmartMotionSensor mockMotion = mock(SmartMotionSensor.class);
        SmartSmokeDetector mockSmoke = mock(SmartSmokeDetector.class);

        room.addDevice(mockDevice);
        room.setHeatSensor(mockHeat);
        room.setLightSensor(mockLight);
        room.setMotionSensor(mockMotion);
        room.setSmokeDetector(mockSmoke);

        assertEquals(1, room.getDevices().size());
        assertTrue(room.getDevices().contains(mockDevice));

        assertTrue(room.hasHeatSensor());
        assertTrue(room.hasLightSensor());
        assertTrue(room.hasMotionSensor());
        assertTrue(room.hasSmokeDetector());

        assertSame(mockHeat, room.getHeatSensor());
        assertSame(mockLight, room.getLightSensor());
        assertSame(mockMotion, room.getMotionSensor());
        assertSame(mockSmoke, room.getSmokeDetector());
    }

    @Test
    void updatePhysicsAdjustsTempAndNotifiesSensors() {
        SmartDevice mockAC = mock(SmartDevice.class);
        when(mockAC.getTemperatureModifier()).thenReturn(-0.4);

        SmartHeatSensor mockHeat = mock(SmartHeatSensor.class);
        SmartLightSensor mockLight = mock(SmartLightSensor.class);

        room.addDevice(mockAC);
        room.setHeatSensor(mockHeat);
        room.setLightSensor(mockLight);

        // 20.0 + (30.0 - 20.0) * 0.1 - 0.4 = 20.6
        room.updatePhysics(30.0, 75.56);

        assertEquals(20.6, room.getCurrentTemp(), 0.0001);
        verify(mockLight, times(1)).updateLightLevel(75.6);
        verify(mockHeat, times(1)).updateTemperature(20.6);
    }

    @Test
    void updatePhysicsWorksWithoutSensors() {
        // 20.0 + (30.0 - 20.0) * 0.1 = 21.0
        assertDoesNotThrow(() -> room.updatePhysics(30.0, 50.0));
        assertEquals(21.0, room.getCurrentTemp(), 0.0001);
    }

    @Test
    void simulateRandomMotionRespectsThresholdAndNullSensor() {
        // No sensor attached -> should not throw
        assertDoesNotThrow(() -> room.simulateRandomMotion(1.0));

        SmartMotionSensor mockMotion = mock(SmartMotionSensor.class);
        room.setMotionSensor(mockMotion);

        // Threshold 0.0 -> Math.random() is never < 0.0
        room.simulateRandomMotion(0.0);
        verify(mockMotion, never()).detectMotion();

        // Threshold 1.0 -> Math.random() is always < 1.0
        room.simulateRandomMotion(1.0);
        verify(mockMotion, times(1)).detectMotion();
    }

    @Test
    void simulateSmokeRespectsThresholdAndNullDetector() {
        // No detector attached -> should not throw
        assertDoesNotThrow(() -> room.simulateSmoke(1.0));

        SmartSmokeDetector mockSmoke = mock(SmartSmokeDetector.class);
        room.setSmokeDetector(mockSmoke);

        // Threshold 0.0 -> never triggers
        room.simulateSmoke(0.0);
        verify(mockSmoke, never()).detectSmoke();

        // Threshold 1.0 -> always triggers
        room.simulateSmoke(1.0);
        verify(mockSmoke, times(1)).detectSmoke();
    }
}

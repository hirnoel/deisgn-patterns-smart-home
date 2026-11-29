package com.smarthome.devices;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SmartLightTest {

    private SmartLight light;

    @BeforeEach
    void setUp() {
        light = new SmartLight("Ceiling Light", "Bedroom");
    }

    @Test
    void initialStateIsOff() {
        assertEquals("Ceiling Light", light.getName());
        assertEquals("Bedroom", light.getLocation());
        assertEquals("OFF", light.getStatus());
    }

    @Test
    void turnOnAndOffUpdatesStatus() {
        light.turnOn();
        assertEquals("ON", light.getStatus());

        light.turnOff();
        assertEquals("OFF", light.getStatus());
    }
}

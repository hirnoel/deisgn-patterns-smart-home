package com.smarthome.devices;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SmartACTest {

    private SmartAC ac;

    @BeforeEach
    void setUp() {
        ac = new SmartAC("Main AC", "Living Room");
    }

    @Test
    void initialStateIsOff() {
        assertEquals("Main AC", ac.getName());
        assertEquals("Living Room", ac.getLocation());
        assertEquals("OFF", ac.getStatus());
        assertEquals(0.0, ac.getTemperatureModifier());
    }

    @Test
    void turnOnAndOffUpdatesStatus() {
        ac.turnOn();
        assertEquals("ON", ac.getStatus());

        ac.turnOff();
        assertEquals("OFF", ac.getStatus());
    }

    @Test
    void temperatureModifierRampsUpAfterThreeTicks() {
        ac.turnOn();

        // First 3 ticks: weak cooling
        assertEquals(-0.1, ac.getTemperatureModifier());
        assertEquals(-0.1, ac.getTemperatureModifier());
        assertEquals(-0.1, ac.getTemperatureModifier());

        // 4th tick onwards: full power cooling
        assertEquals(-0.4, ac.getTemperatureModifier());
        assertEquals(-0.4, ac.getTemperatureModifier());
    }

    @Test
    void turnOffResetsStartupCounter() {
        ac.turnOn();
        ac.getTemperatureModifier(); // tick 1
        ac.getTemperatureModifier(); // tick 2
        ac.getTemperatureModifier(); // tick 3
        assertEquals(-0.4, ac.getTemperatureModifier()); // tick 4

        ac.turnOff();
        assertEquals(0.0, ac.getTemperatureModifier());

        // Turning back on should restart at weak cooling
        ac.turnOn();
        assertEquals(-0.1, ac.getTemperatureModifier());
    }
}

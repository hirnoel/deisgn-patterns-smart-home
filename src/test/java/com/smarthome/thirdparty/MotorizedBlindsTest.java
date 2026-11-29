package com.smarthome.thirdparty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MotorizedBlindsTest {

    private MotorizedBlinds blinds;

    @BeforeEach
    void setUp() {
        blinds = new MotorizedBlinds("Kitchen Blinds", "Kitchen");
    }

    @Test
    void initialStateIsFullyOpen() {
        assertEquals(100.0, blinds.getPositionsStatus());
        assertEquals("Kitchen Blinds", blinds.getName());
        assertEquals("Kitchen", blinds.getPosition());
    }

    @Test
    void lowerBlindsUpdatesPosition() {
        blinds.lowerBlinds(40.0);
        assertEquals(40.0, blinds.getPositionsStatus());

        blinds.lowerBlinds(0.0);
        assertEquals(0.0, blinds.getPositionsStatus());
    }

    @Test
    void lowerBlindsIgnoresInvalidValues() {
        blinds.lowerBlinds(50.0);

        blinds.lowerBlinds(50.0); // Equal to current
        assertEquals(50.0, blinds.getPositionsStatus());

        blinds.lowerBlinds(80.0); // Higher than current
        assertEquals(50.0, blinds.getPositionsStatus());

        blinds.lowerBlinds(-10.0); // Below 0
        assertEquals(50.0, blinds.getPositionsStatus());
    }

    @Test
    void raiseBlindsUpdatesPosition() {
        blinds.lowerBlinds(0.0);

        blinds.raiseBlinds(60.0);
        assertEquals(60.0, blinds.getPositionsStatus());

        blinds.raiseBlinds(100.0);
        assertEquals(100.0, blinds.getPositionsStatus());
    }

    @Test
    void raiseBlindsIgnoresInvalidValues() {
        blinds.lowerBlinds(50.0);

        blinds.raiseBlinds(30.0); // Lower than current
        assertEquals(50.0, blinds.getPositionsStatus());

        blinds.raiseBlinds(150.0); // Above 100
        assertEquals(50.0, blinds.getPositionsStatus());
    }
}

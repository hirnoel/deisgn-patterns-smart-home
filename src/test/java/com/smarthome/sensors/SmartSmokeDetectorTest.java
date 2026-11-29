package com.smarthome.sensors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmartSmokeDetectorTest {

    private SmartSmokeDetector detector;

    @BeforeEach
    void setUp() {
        detector = new SmartSmokeDetector("Kitchen");
    }

    @Test
    void initialStateIsNoSmokeDetected() {
        assertEquals("Kitchen", detector.getLocation());
        assertFalse(detector.getDetectorStatus());
    }

    @Test
    void detectSmokeSetsStatusToTrue() {
        detector.detectSmoke();
        assertTrue(detector.getDetectorStatus());

        // Calling again while already triggered keeps status true
        detector.detectSmoke();
        assertTrue(detector.getDetectorStatus());
    }

    @Test
    void setDetectorStatusUpdatesStatus() {
        detector.setDetectorStatus(true);
        assertTrue(detector.getDetectorStatus());

        detector.setDetectorStatus(false);
        assertFalse(detector.getDetectorStatus());
    }
}

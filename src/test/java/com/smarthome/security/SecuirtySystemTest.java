package com.smarthome.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecuritySystemTest {

    private SecuritySystem security;

    @BeforeEach
    void setUp() {
        security = new SecuritySystem();
    }

    @Test
    void initialStateIsDisarmedWithNoAlerts() {
        assertEquals("No Alerts", security.getAlertMessage());

        // Disarming again while already disarmed keeps it disarmed
        security.disarm();
        security.triggerMotion();
        assertEquals("No Alerts", security.getAlertMessage());
    }

    @Test
    void armedHomeTriggersMotionAlert() {
        security.armHome();
        security.armHome(); // Already armed home (covers no-op branch)

        security.triggerMotion();
        assertEquals("Motion Detected.", security.getAlertMessage());
    }

    @Test
    void armedAwayTriggersAlarmAlert() {
        security.armAway();
        security.armAway(); // Already armed away (covers no-op branch)

        security.triggerMotion();
        assertEquals("ALARM: Motion Detected While AWAY!", security.getAlertMessage());
    }

    @Test
    void transitionsBetweenAllStatesWorkProperly() {
        // Disarmed -> ArmedHome -> ArmedAway
        security.armHome();
        security.armAway();
        security.triggerMotion();
        assertEquals("ALARM: Motion Detected While AWAY!", security.getAlertMessage());

        // ArmedAway -> ArmedHome
        security.clearAlert();
        security.armHome();
        security.triggerMotion();
        assertEquals("Motion Detected.", security.getAlertMessage());

        // ArmedHome -> Disarmed
        security.clearAlert();
        security.disarm();
        security.triggerMotion();
        assertEquals("No Alerts", security.getAlertMessage());

        // Disarmed -> ArmedAway -> Disarmed
        security.armAway();
        security.disarm();
        security.triggerMotion();
        assertEquals("No Alerts", security.getAlertMessage());
    }

    @Test
    void setAndClearAlertMessageUpdatesMessage() {
        security.setAlertMessage("Custom Warning");
        assertEquals("Custom Warning", security.getAlertMessage());

        security.clearAlert();
        assertEquals("No Alerts", security.getAlertMessage());
    }
}

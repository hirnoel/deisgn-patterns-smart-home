package com.smarthome.adapters;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.smarthome.thirdparty.MotorizedBlinds;

public class BlindsAdapterTest {

    private BlindsAdapter blindsAdapter;

    @BeforeEach
    void setupBlinds() {
        MotorizedBlinds blinds = new MotorizedBlinds("Window Blinds", "Living Room");
        blindsAdapter = new BlindsAdapter(blinds);
    }

    @Test 
    void stateTurnedOn(){
        blindsAdapter.turnOn();
        assertTrue(blindsAdapter.getStatus().contains("ON"));
    }

    @Test 
    void stateTurnedOFF(){
        blindsAdapter.turnOn();
        blindsAdapter.turnOff();
        assertTrue(blindsAdapter.getStatus().contains("OFF"));
    }

    @Test 
    void initialStateIsOff(){
        assertTrue(blindsAdapter.getStatus().contains("OFF"));
    }

    @Test 
    void returnsNameAndLocation(){
        assertEquals("Window Blinds", blindsAdapter.getName());
        assertEquals("Living Room", blindsAdapter.getLocation());
    }

}

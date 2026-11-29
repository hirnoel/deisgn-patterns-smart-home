package com.smarthome.simulation;

import com.smarthome.rules.TimeRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnvironmentSimulatorTest {

    private EnvironmentSimulator simulator;

    @BeforeEach
    void setUp() {
        simulator = new EnvironmentSimulator();
    }

    @Test
    void initialStateHasDefaultTimeEmptyRoomsAndScheduler() {
        assertEquals("12:00", simulator.getFormattedTime());
        assertTrue(simulator.getRooms().isEmpty());
        assertNotNull(simulator.getScheduler());
    }

    @Test
    void getOrCreateRoomCreatesNewAndReusesExistingCaseInsensitively() {
        RoomEnvironment kitchen = simulator.getOrCreateRoom("Kitchen");
        assertEquals("Kitchen", kitchen.getRoomName());
        assertEquals(22.0, kitchen.getCurrentTemp(), 0.0001);
        assertEquals(1, simulator.getRooms().size());

        // Case-insensitive lookup returns the exact same room instance
        RoomEnvironment sameKitchen = simulator.getOrCreateRoom("kitchen");
        assertSame(kitchen, sameKitchen);
        assertEquals(1, simulator.getRooms().size());

        // Different name creates a second room
        RoomEnvironment bedroom = simulator.getOrCreateRoom("Bedroom");
        assertNotSame(kitchen, bedroom);
        assertEquals(2, simulator.getRooms().size());
    }

    @Test
    void startSimulationRunsTickUpdatesRoomsAndInvokesCallback() throws InterruptedException {
        simulator.getOrCreateRoom("Living Room");

        TimeRule mockRule = mock(TimeRule.class);
        simulator.getScheduler().addRule(mockRule);

        CountDownLatch latch = new CountDownLatch(1);
        simulator.startSimulation(latch::countDown);

        assertTrue(latch.await(2, TimeUnit.SECONDS), "Simulation tick should execute");
        assertNotEquals("12:00", simulator.getFormattedTime());
        verify(mockRule, atLeastOnce()).evaluate(anyString());
    }

    @Test
    void startSimulationHandlesNullCallback() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        TimeRule mockRule = mock(TimeRule.class);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(mockRule).evaluate(anyString());

        simulator.getScheduler().addRule(mockRule);
        simulator.startSimulation(null);

        assertTrue(latch.await(2, TimeUnit.SECONDS), "Simulation tick should execute even with null callback");
        verify(mockRule, atLeastOnce()).evaluate(anyString());
    }
}

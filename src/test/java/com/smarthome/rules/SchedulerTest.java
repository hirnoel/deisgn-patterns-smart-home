package com.smarthome.rules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SchedulerTest {

    private Scheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new Scheduler();
    }

    @Test
    void addAndRemoveRulesUpdatesList() {
        TimeRule rule = mock(TimeRule.class);

        scheduler.addRule(rule);
        assertEquals(1, scheduler.getRules().size());
        assertTrue(scheduler.getRules().contains(rule));

        scheduler.removeRule(rule);
        assertTrue(scheduler.getRules().isEmpty());
    }

    @Test
    void checkScheduleEvaluatesAllRegisteredRules() {
        TimeRule rule1 = mock(TimeRule.class);
        TimeRule rule2 = mock(TimeRule.class);

        scheduler.addRule(rule1);
        scheduler.addRule(rule2);

        scheduler.checkSchedule("08:00");

        verify(rule1, times(1)).evaluate("08:00");
        verify(rule2, times(1)).evaluate("08:00");
    }

    @Test
    void checkScheduleDoesNotEvaluateRemovedRules() {
        TimeRule rule = mock(TimeRule.class);

        scheduler.addRule(rule);
        scheduler.removeRule(rule);

        scheduler.checkSchedule("08:00");

        verify(rule, never()).evaluate(anyString());
    }
}

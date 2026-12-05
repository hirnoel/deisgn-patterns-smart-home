package com.smarthome.hub;

import com.smarthome.commands.Command;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class SmartHomeHubTest {

    private SmartHomeHub hub;

    @BeforeEach
    void setUp() {
        hub = new SmartHomeHub();
    }

    @Test
    void executeCommandCallsExecute() {
        Command mockCommand = mock(Command.class);

        hub.executeCommand(mockCommand);

        verify(mockCommand, times(1)).execute();
    }

    @Test
    void undoLastCommandReversesCommandsInLifoOrder() {
        Command firstCommand = mock(Command.class);
        Command secondCommand = mock(Command.class);

        hub.executeCommand(firstCommand);
        hub.executeCommand(secondCommand);

        // First undo should revert the second command only
        hub.undoLastCommand();
        verify(secondCommand, times(1)).undo();
        verify(firstCommand, never()).undo();

        // Second undo should revert the first command
        hub.undoLastCommand();
        verify(firstCommand, times(1)).undo();
    }

    @Test
    void undoLastCommandHandlesEmptyHistoryGracefully() {
        assertDoesNotThrow(() -> hub.undoLastCommand());
    }

    @Test
    void canUndoReflectsWhetherCommandHistoryHasEntries() {
        assertFalse(hub.canUndo());

        hub.executeCommand(mock(Command.class));
        assertTrue(hub.canUndo());

        hub.undoLastCommand();
        assertFalse(hub.canUndo());
    }
}

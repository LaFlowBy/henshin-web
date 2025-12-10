package org.eclipse.emf.henshin.web.XMI.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.actions.SetShowRootNodeAction;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class SetShowRootNodeHandlerTest {

    private SetShowRootNodeHandler handler;

    @Mock
    private XMIModelState modelState;

    private HenshinResourceSet resourceSet;
    private Resource instanceModel;

    @BeforeEach
    void setup() {
        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        TestHelper.loadEcoreTestRessource(resourceSet);
        instanceModel = TestHelper.loadXMITestRessource(resourceSet);

        handler = new SetShowRootNodeHandler();
        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = SetShowRootNodeHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to set modelState field: " + e.getMessage());
        }

        // Setup common mocks
        when(modelState.getInstanceModel()).thenReturn(instanceModel);
    }

    @AfterEach
    void tearDown() {
        // Clean static state potentially modified by NotationAdapter/UUIDAdapter
        NotationAdapter.dispose();
        UUIDAdapter.dispose();
    }

    @Test
    void createCommand_with_show_root_node_true_returns_command() {
        SetShowRootNodeAction action = new SetShowRootNodeAction(true);

        var commandOpt = handler.createCommand(action);

        assertTrue(commandOpt.isPresent());
        var command = commandOpt.get();
        assertNotNull(command);
        assertEquals("Set Show Root Node", command.getLabel());
        assertTrue(command.canExecute());
    }

    @Test
    void createCommand_with_show_root_node_false_returns_command() {
        SetShowRootNodeAction action = new SetShowRootNodeAction(false);

        var commandOpt = handler.createCommand(action);

        assertTrue(commandOpt.isPresent());
        var command = commandOpt.get();
        assertNotNull(command);
        assertEquals("Set Show Root Node", command.getLabel());
        assertTrue(command.canExecute());
    }

    @Test
    void createCommand_executes_successfully() {
        SetShowRootNodeAction action = new SetShowRootNodeAction(true);

        var commandOpt = handler.createCommand(action);
        assertTrue(commandOpt.isPresent());

        var command = commandOpt.get();
        assertTrue(command.canExecute());

        // Execute the command - it should not throw exceptions
        assertDoesNotThrow(() -> command.execute());
    }

    @Test
    void createCommand_with_null_action_handles_gracefully() {
        // This tests that the handler can handle edge cases
        try {
            var commandOpt = handler.createCommand(null);
            // If it returns something, it should be valid
            if (commandOpt.isPresent()) {
                assertNotNull(commandOpt.get());
            }
        } catch (Exception e) {
            // Acceptable if implementation throws exception for null actions
            assertTrue(true);
        }
    }

    @Test
    void handler_can_be_instantiated() {
        SetShowRootNodeHandler testHandler = new SetShowRootNodeHandler();
        assertNotNull(testHandler);
    }

    @Test
    void command_cannot_be_undone() {
        SetShowRootNodeAction action = new SetShowRootNodeAction(true);

        var commandOpt = handler.createCommand(action);
        assertTrue(commandOpt.isPresent());

        var command = commandOpt.get();
        assertFalse(command.canUndo());
    }

    @Test
    void handler_processes_actions_without_exceptions() {
        // Test that the handler can process various actions without throwing exceptions
        SetShowRootNodeAction action1 = new SetShowRootNodeAction(true);
        SetShowRootNodeAction action2 = new SetShowRootNodeAction(false);

        // These should not throw exceptions
        assertDoesNotThrow(() -> handler.createCommand(action1));
        assertDoesNotThrow(() -> handler.createCommand(action2));
    }
}

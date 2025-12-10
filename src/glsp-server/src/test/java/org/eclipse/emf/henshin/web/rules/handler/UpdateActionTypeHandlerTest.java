package org.eclipse.emf.henshin.web.rules.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;

import java.lang.reflect.Field;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.emf.henshin.web.rules.model.RuleModelIndex;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.emf.henshin.web.rules.actions.UpdateActionTypeOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UpdateActionTypeHandlerTest {

    private UpdateActionTypeHandler handler;

    @Mock
    private RuleModelState modelState;

    @Mock
    private RuleModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private Resource henshinModel;
    private EditingDomain editingDomain;
    private Diagram notationModel;

    @BeforeEach
    void setup() {
        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        ecoreModel = TestHelper.loadEcoreTestRessource(resourceSet);
        henshinModel = TestHelper.loadRuleTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        // Create a notation model
        notationModel = NotationFactory.eINSTANCE.createDiagram();

        handler = new UpdateActionTypeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = UpdateActionTypeHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to set modelState field: " + e.getMessage());
        }

        // Setup common mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getNotationModel()).thenReturn(notationModel);
        when(modelState.getMetaModel()).thenReturn(ecoreModel);
        when(modelState.getIndex()).thenReturn(index);

        // Mock rule and module
        if (henshinModel != null && !henshinModel.getContents().isEmpty()) {
            Module module = (Module) henshinModel.getContents().get(0);
            if (!module.getUnits().isEmpty() && module.getUnits().get(0) instanceof Rule) {
                Rule rule = (Rule) module.getUnits().get(0);
                when(modelState.getCurrentRule()).thenReturn(rule);
            }
        }

        // Mock index.get() to return an empty optional (no container found)
        when(index.get(any(String.class))).thenReturn(Optional.empty());
        when(modelState.getRoot()).thenReturn(mock(org.eclipse.glsp.graph.GModelRoot.class));
    }

    @AfterEach
    void tearDown() {
        // Cleanup if needed
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Create a valid UpdateActionTypeOperation
        UpdateActionTypeOperation operation = new UpdateActionTypeOperation("preserve", "node1_action_label");

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_null_operation_handles_gracefully() {
        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(null);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_missing_element_id_handles_gracefully() {
        // Create an operation without elementId
        UpdateActionTypeOperation operation = new UpdateActionTypeOperation("preserve", null);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_missing_action_type_handles_gracefully() {
        // Create an operation without actionType
        UpdateActionTypeOperation operation = new UpdateActionTypeOperation(null, "node1_action_label");

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_invalid_element_id_handles_gracefully() {
        // Create an operation with invalid elementId
        UpdateActionTypeOperation operation = new UpdateActionTypeOperation("preserve", "invalid-node-id");

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_different_action_types_handles_gracefully() {
        // Test with different action types
        String[] actionTypes = { "preserve", "forbid", "require", "delete", "create" };

        for (String actionType : actionTypes) {
            UpdateActionTypeOperation operation = new UpdateActionTypeOperation(actionType, "node1_action_label");

            assertDoesNotThrow(() -> {
                var result = handler.createCommand(operation);
                assertNotNull(result);
            }, "Operation should not throw exception for actionType: " + actionType);
        }
    }

    @Test
    void createCommand_processes_operations_without_exceptions() {
        // Test multiple operations to ensure robustness
        UpdateActionTypeOperation[] operations = {
                createOperationWithArgs("node1_action_label", "preserve"),
                createOperationWithArgs("node2_action_label", "forbid"),
                createOperationWithArgs("node3_action_label", "require")
        };

        for (UpdateActionTypeOperation operation : operations) {
            assertDoesNotThrow(() -> {
                var result = handler.createCommand(operation);
                assertNotNull(result);
            }, "Operation should not throw exception");
        }
    }

    private UpdateActionTypeOperation createOperationWithArgs(String elementId, String actionType) {
        return new UpdateActionTypeOperation(actionType, elementId);
    }
}

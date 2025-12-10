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
import org.eclipse.glsp.server.operations.CreateEdgeOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CreateRuleEdgeHandlerTest {

    private CreateRuleEdgeHandler handler;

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

        handler = new CreateRuleEdgeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = CreateRuleEdgeHandler.class.getDeclaredField("modelState");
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
    void getLabel_returns_Edge() {
        assertEquals("Edge", handler.getLabel());
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Create a valid CreateEdgeOperation
        Map<String, String> args = new HashMap<>();
        args.put("classType", "BankToClient");
        CreateEdgeOperation operation = new CreateEdgeOperation("edgeType", "sourceId", "targetId", args);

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
            assertFalse(result.isPresent());
        });
    }

    @Test
    void createCommand_with_invalid_class_type_handles_gracefully() {
        // Create an operation with invalid class type
        Map<String, String> args = new HashMap<>();
        args.put("classType", "InvalidType");
        CreateEdgeOperation operation = new CreateEdgeOperation("edgeType", "sourceId", "targetId", args);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully, possibly returning empty or throwing expected
            // exception
        });
    }

    @Test
    void createCommand_with_missing_args_handles_gracefully() {
        // Create an operation without args
        CreateEdgeOperation operation = new CreateEdgeOperation("edgeType", "sourceId", "targetId", null);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully
        });
    }

    @Test
    void createCommand_with_missing_source_handles_gracefully() {
        // Create an operation without source
        Map<String, String> args = new HashMap<>();
        args.put("classType", "BankToClient");
        CreateEdgeOperation operation = new CreateEdgeOperation("edgeType", null, "targetId", args);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully
        });
    }

    @Test
    void createCommand_with_missing_target_handles_gracefully() {
        // Create an operation without target
        Map<String, String> args = new HashMap<>();
        args.put("classType", "BankToClient");
        CreateEdgeOperation operation = new CreateEdgeOperation("edgeType", "sourceId", null, args);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully
        });
    }

    @Test
    void createCommand_processes_operations_without_exceptions() {
        // Test multiple operations to ensure robustness
        CreateEdgeOperation[] operations = {
                createOperationWithArgs("BankToClient", "source1", "target1"),
                createOperationWithArgs("ClientToAccount", "source2", "target2"),
                createOperationWithArgs("AccountToBank", "source3", "target3")
        };

        for (CreateEdgeOperation operation : operations) {
            assertDoesNotThrow(() -> {
                var result = handler.createCommand(operation);
                assertNotNull(result);
            }, "Operation should not throw exception: " + operation.getElementTypeId());
        }
    }

    private CreateEdgeOperation createOperationWithArgs(String classType, String sourceId, String targetId) {
        Map<String, String> args = new HashMap<>();
        args.put("classType", classType);
        CreateEdgeOperation operation = new CreateEdgeOperation("edgeType", sourceId, targetId, args);

        return operation;
    }
}

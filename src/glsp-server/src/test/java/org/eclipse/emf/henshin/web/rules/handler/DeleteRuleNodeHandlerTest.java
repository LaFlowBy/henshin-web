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
import org.eclipse.glsp.server.operations.DeleteOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DeleteRuleNodeHandlerTest {

    private DeleteRuleNodeHandler handler;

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

        handler = new DeleteRuleNodeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = DeleteRuleNodeHandler.class.getDeclaredField("modelState");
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
    void getLabel_returns_Delete() {
        assertEquals("Delete", handler.getLabel());
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Create a valid DeleteOperation
        List<String> elementIds = Arrays.asList("element1", "element2");
        DeleteOperation operation = new DeleteOperation(elementIds);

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
    void createCommand_with_empty_element_ids_handles_gracefully() {
        // Create an operation with empty element IDs
        DeleteOperation operation = new DeleteOperation(Arrays.asList());

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully
        });
    }

    @Test
    void createCommand_with_null_element_ids_handles_gracefully() {
        // Create an operation with null element IDs
        DeleteOperation operation = new DeleteOperation(null);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully
        });
    }

    @Test
    void createCommand_with_invalid_element_ids_handles_gracefully() {
        // Create an operation with invalid element IDs
        List<String> elementIds = Arrays.asList("invalid1", "invalid2");
        DeleteOperation operation = new DeleteOperation(elementIds);

        // Execute test
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should handle gracefully even if elements don't exist
        });
    }

    @Test
    void createCommand_processes_operations_without_exceptions() {
        // Test multiple operations to ensure robustness
        DeleteOperation[] operations = {
                new DeleteOperation(Arrays.asList("element1")),
                new DeleteOperation(Arrays.asList("element1", "element2")),
                new DeleteOperation(Arrays.asList("element1", "element2", "element3"))
        };

        for (DeleteOperation operation : operations) {
            assertDoesNotThrow(() -> {
                var result = handler.createCommand(operation);
                assertNotNull(result);
            }, "Operation should not throw exception with " + operation.getElementIds().size() + " elements");
        }
    }
}

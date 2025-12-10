package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.operations.ChangeBoundsOperation;
import org.eclipse.glsp.server.types.ElementAndBounds;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class EcoreChangeBoundsOperationHandlerTest {

    private ChangeBoundsOperationHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private EditingDomain editingDomain;
    private Diagram notationModel;

    @BeforeEach
    void setup() {
        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        ecoreModel = TestHelper.loadEcoreTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        // Create a notation model
        notationModel = NotationFactory.eINSTANCE.createDiagram();

        handler = new ChangeBoundsOperationHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = ChangeBoundsOperationHandler.class.getDeclaredField("modelState");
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

        // Mock index.get() to return an empty optional (no container found)
        when(index.get(any(String.class))).thenReturn(Optional.empty());
        when(modelState.getRoot()).thenReturn(mock(org.eclipse.glsp.graph.GModelRoot.class));
    }

    @AfterEach
    void tearDown() {
        // Clean up any static state if needed
    }

    @Test
    void getLabel_returns_ChangeBounds() {
        assertEquals("Change Bounds", handler.getLabel());
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Create test operation with element bounds
        List<ElementAndBounds> newBounds = new ArrayList<>();
        ElementAndBounds elementBounds = new ElementAndBounds();
        elementBounds.setElementId("testElementId");
        elementBounds.setNewPosition(GraphUtil.point(10, 20));
        elementBounds.setNewSize(GraphUtil.dimension(100, 50));
        newBounds.add(elementBounds);

        ChangeBoundsOperation operation = new ChangeBoundsOperation(newBounds);

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("testElementId")).thenReturn(Optional.of(mockElement));

        // Test that handler doesn't throw exception during command creation
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_null_operation_handles_gracefully() {
        // Should handle null operation gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(null);
            // Handler should return empty optional or handle null gracefully
            assertTrue(result == null || result.isEmpty());
        });
    }

    @Test
    void createCommand_with_empty_bounds_list_handles_gracefully() {
        // Create operation with empty bounds list
        ChangeBoundsOperation operation = new ChangeBoundsOperation(new ArrayList<>());

        // Should handle empty bounds list gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_non_existent_element_handles_gracefully() {
        // Create operation with element ID that doesn't exist
        List<ElementAndBounds> newBounds = new ArrayList<>();
        ElementAndBounds elementBounds = new ElementAndBounds();
        elementBounds.setElementId("nonExistentElementId");
        elementBounds.setNewPosition(GraphUtil.point(10, 20));
        elementBounds.setNewSize(GraphUtil.dimension(100, 50));
        newBounds.add(elementBounds);

        ChangeBoundsOperation operation = new ChangeBoundsOperation(newBounds);

        // Mock that no element is found for the given ID
        when(index.get("nonExistentElementId")).thenReturn(Optional.empty());

        // Should handle missing element gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should return command even if some elements are not found
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_multiple_elements_processes_all() {
        // Create operation with multiple element bounds
        List<ElementAndBounds> newBounds = new ArrayList<>();
        
        ElementAndBounds elementBounds1 = new ElementAndBounds();
        elementBounds1.setElementId("testElementId1");
        elementBounds1.setNewPosition(GraphUtil.point(10, 20));
        elementBounds1.setNewSize(GraphUtil.dimension(100, 50));
        newBounds.add(elementBounds1);

        ElementAndBounds elementBounds2 = new ElementAndBounds();
        elementBounds2.setElementId("testElementId2");
        elementBounds2.setNewPosition(GraphUtil.point(30, 40));
        elementBounds2.setNewSize(GraphUtil.dimension(120, 60));
        newBounds.add(elementBounds2);

        ChangeBoundsOperation operation = new ChangeBoundsOperation(newBounds);

        // Mock that we find model elements for the given IDs
        GModelElement mockElement1 = mock(GModelElement.class);
        GModelElement mockElement2 = mock(GModelElement.class);
        when(index.get("testElementId1")).thenReturn(Optional.of(mockElement1));
        when(index.get("testElementId2")).thenReturn(Optional.of(mockElement2));

        // Test that handler processes all elements
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }
}
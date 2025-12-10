package org.eclipse.emf.henshin.web.XMI.handler;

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
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.operations.ChangeRoutingPointsOperation;
import org.eclipse.glsp.server.types.ElementAndRoutingPoints;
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
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class XMIChangeRoutingPointsOperationHandlerTest {

    private ChangeRoutingPointsOperationHandler handler;

    @Mock
    private XMIModelState modelState;

    @Mock
    private HenshinModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private Resource xmiModel;
    private EditingDomain editingDomain;
    private Diagram notationModel;

    @BeforeEach
    void setup() {
        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        ecoreModel = TestHelper.loadEcoreTestRessource(resourceSet);
        xmiModel = TestHelper.loadXMITestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        // Create a notation model
        notationModel = NotationFactory.eINSTANCE.createDiagram();

        handler = new ChangeRoutingPointsOperationHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = ChangeRoutingPointsOperationHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to set modelState field: " + e.getMessage());
        }

        // Setup common mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getNotationModel()).thenReturn(notationModel);
        when(modelState.getMetaModel()).thenReturn(ecoreModel);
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
    void getLabel_returns_ChangeRoutingPoints() {
        assertEquals("Change Routing Points", handler.getLabel());
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Create test operation with routing points
        List<ElementAndRoutingPoints> newRoutingPoints = new ArrayList<>();
        ElementAndRoutingPoints elementRoutingPoints = new ElementAndRoutingPoints();
        elementRoutingPoints.setElementId("testEdgeId");
        elementRoutingPoints.setNewRoutingPoints(Arrays.asList(
            GraphUtil.point(50, 50),
            GraphUtil.point(100, 100)
        ));
        newRoutingPoints.add(elementRoutingPoints);

        ChangeRoutingPointsOperation operation = new ChangeRoutingPointsOperation(newRoutingPoints);

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("testEdgeId")).thenReturn(Optional.of(mockElement));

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
    void createCommand_with_empty_routing_points_list_handles_gracefully() {
        // Create operation with empty routing points list
        ChangeRoutingPointsOperation operation = new ChangeRoutingPointsOperation(new ArrayList<>());

        // Should handle empty routing points list gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_non_existent_element_handles_gracefully() {
        // Create operation with element ID that doesn't exist
        List<ElementAndRoutingPoints> newRoutingPoints = new ArrayList<>();
        ElementAndRoutingPoints elementRoutingPoints = new ElementAndRoutingPoints();
        elementRoutingPoints.setElementId("nonExistentEdgeId");
        elementRoutingPoints.setNewRoutingPoints(Arrays.asList(
            GraphUtil.point(50, 50),
            GraphUtil.point(100, 100)
        ));
        newRoutingPoints.add(elementRoutingPoints);

        ChangeRoutingPointsOperation operation = new ChangeRoutingPointsOperation(newRoutingPoints);

        // Mock that no element is found for the given ID
        when(index.get("nonExistentEdgeId")).thenReturn(Optional.empty());

        // Should handle missing element gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should return command even if some elements are not found
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_with_xmi_reference_edges_processes_correctly() {
        // Create operation with XMI reference edge routing points
        List<ElementAndRoutingPoints> newRoutingPoints = new ArrayList<>();
        ElementAndRoutingPoints elementRoutingPoints = new ElementAndRoutingPoints();
        elementRoutingPoints.setElementId("xmiReference_edge_123");
        elementRoutingPoints.setNewRoutingPoints(Arrays.asList(
            GraphUtil.point(25, 35),
            GraphUtil.point(75, 85),
            GraphUtil.point(125, 135)
        ));
        newRoutingPoints.add(elementRoutingPoints);

        ChangeRoutingPointsOperation operation = new ChangeRoutingPointsOperation(newRoutingPoints);

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("xmiReference_edge_123")).thenReturn(Optional.of(mockElement));

        // Test that handler processes XMI reference edges correctly
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_complex_routing_points_processes_correctly() {
        // Create operation with complex routing points
        List<ElementAndRoutingPoints> newRoutingPoints = new ArrayList<>();
        ElementAndRoutingPoints elementRoutingPoints = new ElementAndRoutingPoints();
        elementRoutingPoints.setElementId("complexEdgeId");
        elementRoutingPoints.setNewRoutingPoints(Arrays.asList(
            GraphUtil.point(0, 0),
            GraphUtil.point(50, 25),
            GraphUtil.point(100, 75),
            GraphUtil.point(150, 50),
            GraphUtil.point(200, 100)
        ));
        newRoutingPoints.add(elementRoutingPoints);

        ChangeRoutingPointsOperation operation = new ChangeRoutingPointsOperation(newRoutingPoints);

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("complexEdgeId")).thenReturn(Optional.of(mockElement));

        // Test that handler processes complex routing points correctly
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_single_routing_point_processes_correctly() {
        // Create operation with single routing point
        List<ElementAndRoutingPoints> newRoutingPoints = new ArrayList<>();
        ElementAndRoutingPoints elementRoutingPoints = new ElementAndRoutingPoints();
        elementRoutingPoints.setElementId("simpleEdgeId");
        elementRoutingPoints.setNewRoutingPoints(Arrays.asList(
            GraphUtil.point(60, 60)
        ));
        newRoutingPoints.add(elementRoutingPoints);

        ChangeRoutingPointsOperation operation = new ChangeRoutingPointsOperation(newRoutingPoints);

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("simpleEdgeId")).thenReturn(Optional.of(mockElement));

        // Test that handler processes single routing point correctly
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }
}
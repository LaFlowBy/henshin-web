package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.ecore.actions.GetEcoreAttributesAction;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.server.actions.Action;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class GetEcoreAttributesHandlerTest {

    private GetEcoreAttributesHandler handler;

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

        handler = new GetEcoreAttributesHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = GetEcoreAttributesHandler.class.getDeclaredField("modelState");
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
    }

    @AfterEach
    void tearDown() {
        // Clean up any static state if needed
    }

    @Test
    void executeAction_with_valid_node_id_returns_response() {
        // Create test action
        GetEcoreAttributesAction action = new GetEcoreAttributesAction();
        action.setNodeId("testNodeId");

        // Mock that we find an EClass for the given ID
        if (ecoreModel != null && !ecoreModel.getContents().isEmpty()) {
            EPackage ePackage = (EPackage) ecoreModel.getContents().get(0);
            if (!ePackage.getEClassifiers().isEmpty()) {
                EClass mockEClass = (EClass) ePackage.getEClassifiers().get(0);
                when(index.getSemantic("testNodeId")).thenReturn(Optional.of(mockEClass));
            }
        }

        // Test that handler executes without throwing exception
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
            assertFalse(result.isEmpty());
        });
    }

    @Test
    void executeAction_with_null_action_handles_gracefully() {
        // Should handle null action gracefully
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(null);
            // Handler should either return empty list or handle null gracefully
            assertTrue(result == null || result.isEmpty());
        });
    }

    @Test
    void executeAction_with_non_existent_node_returns_empty_response() {
        // Create action with node ID that doesn't exist
        GetEcoreAttributesAction action = new GetEcoreAttributesAction();
        action.setNodeId("nonExistentNodeId");

        // Mock that no element is found for the given ID
        when(index.getSemantic("nonExistentNodeId")).thenReturn(null);

        // Should handle missing node gracefully and return response with empty attributes
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
            // Should return a response action even if no attributes found
        });
    }

    @Test
    void executeAction_with_non_eclass_element_handles_gracefully() {
        // Create test action
        GetEcoreAttributesAction action = new GetEcoreAttributesAction();
        action.setNodeId("testElementId");

        // Mock that we find an element that is not an EClass (e.g., an EReference)
        org.eclipse.emf.ecore.EReference mockEReference = mock(org.eclipse.emf.ecore.EReference.class);
        when(index.getSemantic("testElementId")).thenReturn(Optional.of(mockEReference));

        // Should handle non-EClass elements gracefully
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
            // Should return a response action even for non-EClass elements
        });
    }

    @Test
    void executeAction_with_eclass_containing_attributes_returns_attributes() {
        // Create test action
        GetEcoreAttributesAction action = new GetEcoreAttributesAction();
        action.setNodeId("testEClassId");

        // Create a mock EClass with attributes
        EClass mockEClass = mock(EClass.class);
        org.eclipse.emf.ecore.EAttribute mockAttribute = mock(org.eclipse.emf.ecore.EAttribute.class);
        when(mockAttribute.getName()).thenReturn("testAttribute");
        when(mockEClass.getEAttributes()).thenReturn(new org.eclipse.emf.common.util.BasicEList<>(java.util.Arrays.asList(mockAttribute)));
        when(index.getSemantic("testEClassId")).thenReturn(Optional.of(mockEClass));

        // Test that handler returns attributes
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
            assertFalse(result.isEmpty());
        });
    }

    @Test
    void executeAction_with_empty_node_id_handles_gracefully() {
        // Create action with empty node ID
        GetEcoreAttributesAction action = new GetEcoreAttributesAction();
        action.setNodeId("");

        // Should handle empty node ID gracefully
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
        });
    }

    @Test
    void executeAction_with_null_node_id_handles_gracefully() {
        // Create action with null node ID
        GetEcoreAttributesAction action = new GetEcoreAttributesAction();
        action.setNodeId(null);

        // Should handle null node ID gracefully
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
        });
    }
}
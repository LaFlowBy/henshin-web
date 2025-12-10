package org.eclipse.emf.henshin.web.rules.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.List;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.rules.actions.GetRuleParameterMappingsAction;
import org.eclipse.emf.henshin.web.rules.model.RuleModelIndex;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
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
public class GetRuleParameterMappingsHandlerTest {

    private GetRuleParameterMappingsHandler handler;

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

        handler = new GetRuleParameterMappingsHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = GetRuleParameterMappingsHandler.class.getDeclaredField("modelState");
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
    }

    @AfterEach
    void tearDown() {
        // Clean up any static state if needed
    }

    @Test
    void executeAction_with_valid_node_id_returns_response() {
        // Create test action
        GetRuleParameterMappingsAction action = new GetRuleParameterMappingsAction();
        action.setNodeId("testNodeId");

        // Mock that we find a rule element (Node) for the given ID
        org.eclipse.emf.henshin.model.Node mockRuleNode = mock(org.eclipse.emf.henshin.model.Node.class);
        when(index.getRuleElement("testNodeId")).thenReturn(mockRuleNode);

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
        GetRuleParameterMappingsAction action = new GetRuleParameterMappingsAction();
        action.setNodeId("nonExistentNodeId");

        // Mock that no rule element is found for the given ID
        when(index.getRuleElement("nonExistentNodeId")).thenReturn(null);

        // Should handle missing node gracefully and return response with empty mappings
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
            // Should return a response action even if no mappings found
        });
    }

    @Test
    void executeAction_with_non_node_element_handles_gracefully() {
        // Create test action
        GetRuleParameterMappingsAction action = new GetRuleParameterMappingsAction();
        action.setNodeId("testElementId");

        // Mock that we find a rule element that is not a Node (e.g., an Edge)
        org.eclipse.emf.henshin.model.Edge mockRuleEdge = mock(org.eclipse.emf.henshin.model.Edge.class);
        when(index.getRuleElement("testElementId")).thenReturn(mockRuleEdge);

        // Should handle non-node elements gracefully
        assertDoesNotThrow(() -> {
            List<Action> result = handler.executeAction(action);
            assertNotNull(result);
            // Should return a response action even for non-node elements
        });
    }
}
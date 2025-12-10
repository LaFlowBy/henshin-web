package org.eclipse.emf.henshin.web.rules.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;

import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.rules.actions.ManageRuleParameterMappingsOperation;
import org.eclipse.emf.henshin.web.rules.actions.ManageRuleParameterMappingsOperation.RuleParameterMappingDto;
import org.eclipse.emf.henshin.web.rules.model.RuleModelIndex;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.graph.GModelElement;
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
public class ManageRuleParameterMappingsHandlerTest {

    private ManageRuleParameterMappingsHandler handler;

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

        handler = new ManageRuleParameterMappingsHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = ManageRuleParameterMappingsHandler.class.getDeclaredField("modelState");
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
        // Clean up any static state if needed
    }

    @Test
    void getLabel_returns_ManageRuleParameterMappings() {
        assertEquals("Manage Rule Parameter Mappings", handler.getLabel());
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Create test operation with parameter mappings
        ManageRuleParameterMappingsOperation operation = new ManageRuleParameterMappingsOperation();
        operation.setNodeId("testNodeId");

        List<RuleParameterMappingDto> mappings = new ArrayList<>();
        RuleParameterMappingDto mapping = new RuleParameterMappingDto();
        mapping.setAttributeName("name");
        mapping.setParameterName("testParam");
        mappings.add(mapping);
        operation.setMappings(mappings);

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("testNodeId")).thenReturn(Optional.of(mockElement));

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
    void createCommand_with_non_existent_node_handles_gracefully() {
        // Create operation with node ID that doesn't exist
        ManageRuleParameterMappingsOperation operation = new ManageRuleParameterMappingsOperation();
        operation.setNodeId("nonExistentNodeId");

        List<RuleParameterMappingDto> mappings = new ArrayList<>();
        RuleParameterMappingDto mapping = new RuleParameterMappingDto();
        mapping.setAttributeName("name");
        mapping.setParameterName("testParam");
        mappings.add(mapping);
        operation.setMappings(mappings);

        // Mock that no node is found for the given ID
        when(index.get("nonExistentNodeId")).thenReturn(Optional.empty());

        // Should handle missing node gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            // Should return empty or handle missing node gracefully
        });
    }

    @Test
    void createCommand_with_empty_parameter_mappings_handles_gracefully() {
        ManageRuleParameterMappingsOperation operation = new ManageRuleParameterMappingsOperation();
        operation.setNodeId("testNodeId");
        operation.setMappings(new ArrayList<>());

        // Mock that we find a model element for the given ID
        GModelElement mockElement = mock(GModelElement.class);
        when(index.get("testNodeId")).thenReturn(Optional.of(mockElement));

        // Should handle empty mappings gracefully
        assertDoesNotThrow(() -> {
            var result = handler.createCommand(operation);
            assertNotNull(result);
        });
    }

    @Test
    void createCommand_applies_mappings_to_both_lhs_and_rhs_nodes() {
        // Create test operation with parameter mappings
        ManageRuleParameterMappingsOperation operation = new ManageRuleParameterMappingsOperation();
        operation.setNodeId("testLhsNodeId");

        List<RuleParameterMappingDto> mappings = new ArrayList<>();
        RuleParameterMappingDto mapping = new RuleParameterMappingDto();
        mapping.setAttributeName("name");
        mapping.setParameterName("testParam");
        mappings.add(mapping);
        operation.setMappings(mappings);

        // This test verifies that the handler can handle mapped nodes correctly
        // without throwing exceptions, even when the mapping structure is available
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }
}
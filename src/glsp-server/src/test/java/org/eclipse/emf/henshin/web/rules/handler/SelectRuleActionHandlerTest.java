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
import org.eclipse.glsp.server.actions.SelectAction;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class SelectRuleActionHandlerTest {

    private SelectRuleActionHandler handler;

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

        handler = new SelectRuleActionHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = SelectRuleActionHandler.class.getDeclaredField("modelState");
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
    void execute_with_valid_action_processes_successfully() {
        // Create a valid SelectAction
        List<String> selectedElementIds = Arrays.asList("element1", "element2");
        SelectAction action = new SelectAction(selectedElementIds);

        // Execute test
        assertDoesNotThrow(() -> {
            handler.execute(action);
        });
    }

    @Test
    void execute_with_null_action_handles_gracefully() {
        // Execute test
        assertDoesNotThrow(() -> {
            handler.execute(null);
        });
    }

    @Test
    void execute_with_empty_selection_handles_gracefully() {
        // Create an action with empty selection
        SelectAction action = new SelectAction(Arrays.asList());

        // Execute test
        assertDoesNotThrow(() -> {
            handler.execute(action);
        });
    }

    @Test
    void execute_with_null_selected_elements_handles_gracefully() {
        // Create an action with null selected elements
        SelectAction action = new SelectAction(null);

        // Execute test
        assertDoesNotThrow(() -> {
            handler.execute(action);
        });
    }

    @Test
    void execute_with_invalid_element_ids_handles_gracefully() {
        // Create an action with invalid element IDs
        List<String> selectedElementIds = Arrays.asList("invalid1", "invalid2");
        SelectAction action = new SelectAction(selectedElementIds);

        // Execute test
        assertDoesNotThrow(() -> {
            handler.execute(action);
        });
    }

    @Test
    void execute_processes_multiple_actions_without_exceptions() {
        // Test multiple actions to ensure robustness
        SelectAction[] actions = {
                new SelectAction(Arrays.asList("element1")),
                new SelectAction(Arrays.asList("element1", "element2")),
                new SelectAction(Arrays.asList("element1", "element2", "element3"))
        };

        for (SelectAction action : actions) {
            assertDoesNotThrow(() -> {
                handler.execute(action);
            }, "Action should not throw exception with " + action.getSelectedElementsIDs().size() + " elements");
        }
    }
}

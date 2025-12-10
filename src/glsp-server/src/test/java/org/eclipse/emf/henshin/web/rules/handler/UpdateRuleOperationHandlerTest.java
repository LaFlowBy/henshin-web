package org.eclipse.emf.henshin.web.rules.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.HenshinFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.base.actions.ParameterDto;
import org.eclipse.emf.henshin.web.rules.actions.UpdateRuleOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.emf.henshin.web.rules.model.RuleModelIndex;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

@MockitoSettings(strictness = Strictness.LENIENT)
public class UpdateRuleOperationHandlerTest {

    private UpdateRuleOperationHandler handler;

    @Mock
    private RuleModelState modelState;

    @Mock
    private RuleModelIndex index;

    @Mock
    private ActionDispatcher actionDispatcher;

    private HenshinResourceSet resourceSet;
    private Resource henshinModel;
    private EditingDomain editingDomain;
    private Module module;
    private Rule rule;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        henshinModel = TestHelper.loadRuleTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        // Create a test rule
        module = (Module) henshinModel.getContents().get(0);
        rule = HenshinFactory.eINSTANCE.createRule();
        rule.setName("testRule");
        module.getUnits().add(rule);

        handler = new UpdateRuleOperationHandler();

        // Use reflection to set the private fields since we are testing
        try {
            Field modelStateField = UpdateRuleOperationHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);

            Field actionDispatcherField = UpdateRuleOperationHandler.class.getDeclaredField("actionDispatcher");
            actionDispatcherField.setAccessible(true);
            actionDispatcherField.set(handler, actionDispatcher);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }

        // Setup mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getResourceSet()).thenReturn(resourceSet);
        when(modelState.getNotationModel()).thenReturn(null); // Simplified
        when(modelState.getCurrentRule()).thenReturn(rule);
        when(modelState.getRules()).thenReturn(module);
        when(modelState.getIndex()).thenReturn(index);
    }

    @Test
    public void testCreateCommand_WithValidOperation() {
        // Arrange
        ParameterDto[] parameters = new ParameterDto[] {
                new ParameterDto("param1", "String", "IN")
        };
        UpdateRuleOperation operation = new UpdateRuleOperation("testRule", "newTestRule", parameters);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithNullOperation() {
        // Act
        Optional<Command> result = handler.createCommand(null);

        // Assert
        assertFalse(result.isPresent()); // Should return empty with null operation
    }

    @Test
    public void testCreateCommand_WithEmptyParameters() {
        // Arrange
        ParameterDto[] parameters = new ParameterDto[0];
        UpdateRuleOperation operation = new UpdateRuleOperation("testRule", "newTestRule", parameters);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCommandCanUndo() {
        // Arrange
        ParameterDto[] parameters = new ParameterDto[] {
                new ParameterDto("param1", "String", "IN")
        };
        UpdateRuleOperation operation = new UpdateRuleOperation("testRule", "newTestRule", parameters);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();

        // Assert
        assertFalse(command.canUndo()); // The individual commands return false for canUndo
    }

    @Test
    public void testCommandGetLabel() {
        // Arrange
        ParameterDto[] parameters = new ParameterDto[] {
                new ParameterDto("param1", "String", "IN")
        };
        UpdateRuleOperation operation = new UpdateRuleOperation("testRule", "newTestRule", parameters);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();

        // Assert
        assertEquals("Update Rule Command", command.getLabel());
    }

    @Test
    public void testGetLabel() {
        // Assert
        assertEquals("UpdateRule", handler.getLabel());
    }
}

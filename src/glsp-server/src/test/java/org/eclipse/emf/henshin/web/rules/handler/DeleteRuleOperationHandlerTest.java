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
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.rules.actions.DeleteRuleOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.emf.henshin.web.rules.model.RuleModelIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

@MockitoSettings(strictness = Strictness.LENIENT)
public class DeleteRuleOperationHandlerTest {

    private DeleteRuleOperationHandler handler;

    @Mock
    private RuleModelState modelState;

    @Mock
    private RuleModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource henshinModel;
    private EditingDomain editingDomain;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        henshinModel = TestHelper.loadRuleTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        handler = new DeleteRuleOperationHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = DeleteRuleOperationHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }

        // Setup mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getResourceSet()).thenReturn(resourceSet);
        when(modelState.getNotationModel()).thenReturn(null); // Simplified

        // Setup module mock
        Module module = (Module) henshinModel.getContents().get(0);
        when(modelState.getRules()).thenReturn(module);
        when(modelState.getIndex()).thenReturn(index);
    }

    @Test
    public void testCreateCommand_WithValidOperation() {
        // Arrange
        DeleteRuleOperation operation = new DeleteRuleOperation("testRule");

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
    public void testCreateCommand_WithNullRuleName() {
        // Arrange
        DeleteRuleOperation operation = new DeleteRuleOperation();

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithNonExistentRule() {
        // Arrange
        DeleteRuleOperation operation = new DeleteRuleOperation("nonExistentRule");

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
        DeleteRuleOperation operation = new DeleteRuleOperation("testRule");

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();

        // Assert
        assertFalse(command.canUndo());
    }

    @Test
    public void testCommandGetLabel() {
        // Arrange
        DeleteRuleOperation operation = new DeleteRuleOperation("testRule");

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();

        // Assert
        assertEquals("Delete Rule", command.getLabel());
    }

    @Test
    public void testGetLabel() {
        // Assert
        assertEquals("DeleteRule", handler.getLabel());
    }
}

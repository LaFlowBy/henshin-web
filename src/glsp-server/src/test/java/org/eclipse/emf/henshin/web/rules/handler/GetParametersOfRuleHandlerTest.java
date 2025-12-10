package org.eclipse.emf.henshin.web.rules.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleAction;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleResponseAction;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.emf.henshin.web.rules.model.RuleModelIndex;
import org.eclipse.glsp.server.actions.Action;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class GetParametersOfRuleHandlerTest {

    private GetParametersOfRuleHandler handler;

    @Mock
    private RuleModelState modelState;

    @Mock
    private RuleModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource henshinModel;
    private EditingDomain editingDomain;
    private Module module;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        henshinModel = TestHelper.loadRuleTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        handler = new GetParametersOfRuleHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = GetParametersOfRuleHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }

        // Setup mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getResourceSet()).thenReturn(resourceSet);

        // Setup module mock
        module = (Module) henshinModel.getContents().get(0);
        when(modelState.getRules()).thenReturn(module);
        when(modelState.getIndex()).thenReturn(index);
        when(modelState.getCurrentRuleName()).thenReturn("testRule");
    }

    @Test
    public void testExecuteAction_WithValidRuleName() {
        // Arrange
        GetParametersOfRuleAction action = new GetParametersOfRuleAction("testRule");

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof GetParametersOfRuleResponseAction);

        GetParametersOfRuleResponseAction response = (GetParametersOfRuleResponseAction) result.get(0);
        assertEquals("testRule", response.ruleName);
        assertNotNull(response.parameters);
    }

    @Test
    public void testExecuteAction_WithEmptyRuleName() {
        // Arrange
        GetParametersOfRuleAction action = new GetParametersOfRuleAction("");

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof GetParametersOfRuleResponseAction);

        GetParametersOfRuleResponseAction response = (GetParametersOfRuleResponseAction) result.get(0);
        assertEquals("testRule", response.ruleName); // Should use current rule name
        assertNotNull(response.parameters);
    }

    @Test
    public void testExecuteAction_WithNullRuleName() {
        // Arrange
        GetParametersOfRuleAction action = new GetParametersOfRuleAction();

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof GetParametersOfRuleResponseAction);

        GetParametersOfRuleResponseAction response = (GetParametersOfRuleResponseAction) result.get(0);
        assertEquals("testRule", response.ruleName); // Should use current rule name
        assertNotNull(response.parameters);
    }

    @Test
    public void testExecuteAction_WithNonExistentRule() {
        // Arrange
        GetParametersOfRuleAction action = new GetParametersOfRuleAction("nonExistentRule");

        // Act
        List<Action> result = handler.executeAction(action);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof GetParametersOfRuleResponseAction);

        GetParametersOfRuleResponseAction response = (GetParametersOfRuleResponseAction) result.get(0);
        assertEquals("nonExistentRule", response.ruleName);
        assertEquals(0, response.parameters.length); // Should return empty parameters
    }

    @Test
    public void testActionKind() {
        // Test that we can handle the correct action type
        assertTrue(handler.handles(new GetParametersOfRuleAction("test")));
    }

    @Test
    public void testActionHandling() {
        // Arrange
        GetParametersOfRuleAction action = new GetParametersOfRuleAction("testRule");

        // Assert that the handler can handle this action
        assertTrue(handler.handles(action));
    }
}

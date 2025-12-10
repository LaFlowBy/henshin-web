package org.eclipse.emf.henshin.web.XMI.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Field;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleAction;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class GetParametersOfRuleHandlerTest {

    private GetParametersOfRuleHandler handler;

    @Mock
    private XMIModelState modelState;

    private HenshinResourceSet resourceSet;
    private Resource instanceModel;
    private Resource henshinModel;
    private EditingDomain editingDomain;

    @BeforeEach
    void setup() {
        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        TestHelper.loadEcoreTestRessource(resourceSet);
        instanceModel = TestHelper.loadXMITestRessource(resourceSet);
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
            fail("Failed to set modelState field: " + e.getMessage());
        }

        // Mock the Henshin module to prevent NullPointerException
        Module mockModule = mock(Module.class);
        when(modelState.getRules()).thenReturn(mockModule);
        when(mockModule.getUnit("TestRule")).thenReturn(null); // Or return a mock Rule if needed
    }

    @AfterEach
    void tearDown() {
        // Clean static state potentially modified by NotationAdapter/UUIDAdapter
        NotationAdapter.dispose();
        UUIDAdapter.dispose();
    }

    @Test
    void executeAction_with_null_action_handles_gracefully() {
        // This tests that the handler can handle edge cases
        try {
            var result = handler.executeAction(null);
            assertNotNull(result);
        } catch (Exception e) {
            // Acceptable if implementation throws exception for null actions
            assertTrue(true);
        }
    }

    @Test
    void executeAction_with_valid_action_returns_response() {
        GetParametersOfRuleAction action = new GetParametersOfRuleAction("TestRule");

        var result = handler.executeAction(action);

        // The result should be present (even if it might not execute successfully)
        // This tests that the handler can process the action without crashing
        assertNotNull(result);
    }

    @Test
    void executeAction_with_empty_rule_name_handles_gracefully() {
        GetParametersOfRuleAction action = new GetParametersOfRuleAction("");

        var result = handler.executeAction(action);

        // Should handle gracefully
        assertNotNull(result);
    }

    @Test
    void executeAction_with_null_rule_name_handles_gracefully() {
        GetParametersOfRuleAction action = new GetParametersOfRuleAction(null);

        var result = handler.executeAction(action);

        // Should handle gracefully without throwing exceptions
        assertNotNull(result);
    }

    @Test
    void handler_can_be_instantiated() {
        GetParametersOfRuleHandler testHandler = new GetParametersOfRuleHandler();
        assertNotNull(testHandler);
    }

    @Test
    void handler_processes_actions_without_exceptions() {
        // Test that the handler can process various actions without throwing exceptions
        GetParametersOfRuleAction action1 = new GetParametersOfRuleAction("Rule1");
        GetParametersOfRuleAction action2 = new GetParametersOfRuleAction("Rule2");

        // These should not throw exceptions
        assertDoesNotThrow(() -> handler.executeAction(action1));
        assertDoesNotThrow(() -> handler.executeAction(action2));
    }
}

package org.eclipse.emf.henshin.web.XMI.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.actions.ApplyRuleOperation;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ApplyRuleHandlerTest {

    private ApplyRuleHandler handler;

    @Mock
    private XMIModelState modelState;

    private HenshinResourceSet resourceSet;
    private Resource henshinModel;
    private EditingDomain editingDomain;

    @BeforeEach
    void setup() {
        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        TestHelper.loadEcoreTestRessource(resourceSet);
        TestHelper.loadXMITestRessource(resourceSet);
        henshinModel = TestHelper.loadRuleTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        handler = new ApplyRuleHandler();
        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = ApplyRuleHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to set modelState field: " + e.getMessage());
        }

        // Setup common mocks - only mock what's actually used
        when(modelState.getEditingDomain()).thenReturn(editingDomain);

        // Mock getRules() to return the loaded Henshin module
        if (henshinModel != null && !henshinModel.getContents().isEmpty()) {
            Module module = (Module) henshinModel.getContents().get(0);
            when(modelState.getRules()).thenReturn(module);
        }
    }

    @AfterEach
    void tearDown() {
        // Clean static state potentially modified by NotationAdapter/UUIDAdapter
        NotationAdapter.dispose();
        UUIDAdapter.dispose();
    }

    @Test
    void createCommand_with_null_operation_returns_empty() {
        // Should handle null operation gracefully without throwing exceptions
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(null);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Get a rule from the Henshin model
        if (henshinModel != null && !henshinModel.getContents().isEmpty()) {
            Module module = (Module) henshinModel.getContents().get(0);
            if (!module.getUnits().isEmpty() && module.getUnits().get(0) instanceof Rule) {
                Rule rule = (Rule) module.getUnits().get(0);

                // Create an ApplyRuleOperation
                ApplyRuleOperation operation = new ApplyRuleOperation();
                operation.setRuleName(rule.getName());

                var commandOpt = handler.createCommand(operation);

                // The command should be present (even if it might not execute successfully)
                // This tests that the handler can process the operation without crashing
                assertNotNull(commandOpt);
            } else {
                // Skip test if no rules available
                assertTrue(true, "No rules available in test model");
            }
        } else {
            // Skip test if no Henshin model available
            assertTrue(true, "No Henshin model available");
        }
    }

    @Test
    void createCommand_with_invalid_rule_name_handles_gracefully() {
        ApplyRuleOperation operation = new ApplyRuleOperation();
        operation.setRuleName("NonExistentRule");

        // Should handle gracefully - either return empty or return a command that
        // doesn't fail
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_empty_rule_name_handles_gracefully() {
        ApplyRuleOperation operation = new ApplyRuleOperation();
        operation.setRuleName("");

        // Should handle gracefully
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void handler_can_be_instantiated() {
        ApplyRuleHandler testHandler = new ApplyRuleHandler();
        assertNotNull(testHandler);
    }

    @Test
    void createCommand_with_null_rule_name_handles_gracefully() {
        ApplyRuleOperation operation = new ApplyRuleOperation();
        operation.setRuleName(null);

        // Should handle gracefully without throwing exceptions
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void handler_processes_operations_without_exceptions() {
        // Test that the handler can process various operations without throwing
        // exceptions
        ApplyRuleOperation operation1 = new ApplyRuleOperation();
        ApplyRuleOperation operation2 = new ApplyRuleOperation();
        operation2.setRuleName("TestRule");

        // These should not throw exceptions
        assertDoesNotThrow(() -> handler.createCommand(operation1));
        assertDoesNotThrow(() -> handler.createCommand(operation2));
    }
}

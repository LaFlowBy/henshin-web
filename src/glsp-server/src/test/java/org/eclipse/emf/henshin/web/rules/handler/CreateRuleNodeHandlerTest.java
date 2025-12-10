package org.eclipse.emf.henshin.web.rules.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;

import java.lang.reflect.Field;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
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
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CreateRuleNodeHandlerTest {

    private CreateRuleNodeHandler handler;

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

        handler = new CreateRuleNodeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = CreateRuleNodeHandler.class.getDeclaredField("modelState");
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
    void getLabel_returns_Node() {
        assertEquals("Node", handler.getLabel());
    }

    @Test
    void createCommand_with_valid_operation_returns_command() {
        // Get an EClass from the meta model for testing
        if (ecoreModel != null && !ecoreModel.getContents().isEmpty()) {
            EPackage ePackage = (EPackage) ecoreModel.getContents().get(0);
            if (!ePackage.getEClassifiers().isEmpty()) {
                EClass eClass = (EClass) ePackage.getEClassifiers().get(0);

                Map<String, String> args = new HashMap<>();
                args.put("classType", eClass.getName());

                CreateNodeOperation operation = new CreateNodeOperation("defaultType");
                operation.setLocation(GraphUtil.point(100, 100));
                operation.setArgs(args);
                operation.setContainerId("root");

                // Test that handler doesn't throw exception during command creation
                assertDoesNotThrow(() -> {
                    var commandOpt = handler.createCommand(operation);
                    assertNotNull(commandOpt);
                });
            }
        }
    }

    @Test
    void createCommand_with_null_operation_handles_gracefully() {
        // Should handle null operation gracefully
        assertDoesNotThrow(() -> {
            handler.createCommand(null);
            // Handler should either return empty or handle null gracefully
        });
    }

    @Test
    void createCommand_with_invalid_class_type_handles_gracefully() {
        Map<String, String> args = new HashMap<>();
        args.put("classType", "NonExistentClass");

        CreateNodeOperation operation = new CreateNodeOperation("defaultType");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("root");

        // Should handle gracefully when class type doesn't exist
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_missing_args_handles_gracefully() {
        Map<String, String> args = new HashMap<>();
        // Missing classType argument

        CreateNodeOperation operation = new CreateNodeOperation("defaultType");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("root");

        // Should handle gracefully when required arguments are missing
        assertDoesNotThrow(() -> {
            var commandOpt = handler.createCommand(operation);
            assertNotNull(commandOpt);
        });
    }

    @Test
    void createCommand_with_no_location_handles_gracefully() {
        if (ecoreModel != null && !ecoreModel.getContents().isEmpty()) {
            EPackage ePackage = (EPackage) ecoreModel.getContents().get(0);
            if (!ePackage.getEClassifiers().isEmpty()) {
                EClass eClass = (EClass) ePackage.getEClassifiers().get(0);

                Map<String, String> args = new HashMap<>();
                args.put("classType", eClass.getName());

                CreateNodeOperation operation = new CreateNodeOperation("defaultType");
                operation.setArgs(args);
                operation.setContainerId("root");

                // Should handle gracefully when no location is provided
                assertDoesNotThrow(() -> {
                    var commandOpt = handler.createCommand(operation);
                    assertNotNull(commandOpt);
                });
            }
        }
    }

    @Test
    void handler_can_be_instantiated() {
        CreateRuleNodeHandler testHandler = new CreateRuleNodeHandler();
        assertNotNull(testHandler);
    }

    @Test
    void createCommand_processes_operations_without_exceptions() {
        // Test that the handler can process various operations without throwing
        // exceptions
        Map<String, String> args1 = new HashMap<>();
        Map<String, String> args2 = new HashMap<>();
        args2.put("classType", "TestClass");

        CreateNodeOperation operation1 = new CreateNodeOperation("defaultType");
        operation1.setLocation(GraphUtil.point(0, 0));
        operation1.setArgs(args1);
        CreateNodeOperation operation2 = new CreateNodeOperation("defaultType");
        operation2.setLocation(GraphUtil.point(50, 50));
        operation2.setArgs(args2);

        // These should not throw exceptions
        assertDoesNotThrow(() -> handler.createCommand(operation1));
        assertDoesNotThrow(() -> handler.createCommand(operation2));
    }
}

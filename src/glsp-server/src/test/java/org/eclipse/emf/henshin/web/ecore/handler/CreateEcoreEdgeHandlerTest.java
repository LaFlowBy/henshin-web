package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.glsp.server.operations.CreateEdgeOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class CreateEcoreEdgeHandlerTest {

    private CreateEcoreEdgeHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    @Mock
    private org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService notationService;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private EditingDomain editingDomain;
    private EClass sourceClass;
    private EClass targetClass;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        ecoreModel = TestHelper.loadEcoreTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        // Create test EClasses
        sourceClass = EcoreFactory.eINSTANCE.createEClass();
        sourceClass.setName("SourceClass");

        targetClass = EcoreFactory.eINSTANCE.createEClass();
        targetClass.setName("TargetClass");

        handler = new CreateEcoreEdgeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = CreateEcoreEdgeHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);

            Field notationServiceField = CreateEcoreEdgeHandler.class.getDeclaredField("notationService");
            notationServiceField.setAccessible(true);
            notationServiceField.set(handler, notationService);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }

        // Setup mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getResourceSet()).thenReturn(resourceSet);
        when(modelState.getMetaModel()).thenReturn(ecoreModel);
        when(modelState.getIndex()).thenReturn(index);
        when(index.getSemantic("sourceId")).thenReturn(Optional.of((EObject) sourceClass));
        when(index.getSemantic("targetId")).thenReturn(Optional.of((EObject) targetClass));
    }

    @Test
    public void testCreateCommand_WithReference() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("edgeType", EcoreTypes.REFERENCE);

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "sourceId", "targetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithInheritance() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("edgeType", EcoreTypes.INHERITANCE);

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "sourceId", "targetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithComposition() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("edgeType", EcoreTypes.COMPOSITION);

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "sourceId", "targetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithOppositeReference() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("edgeType", EcoreTypes.REFERENCE);
        args.put("createOpposite", "true");

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "sourceId", "targetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithInvalidSource() {
        // Arrange
        when(index.getSemantic("invalidSourceId")).thenReturn(Optional.empty());

        Map<String, String> args = new HashMap<>();
        args.put("edgeType", EcoreTypes.REFERENCE);

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "invalidSourceId", "targetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithInvalidTarget() {
        // Arrange
        when(index.getSemantic("invalidTargetId")).thenReturn(Optional.empty());

        Map<String, String> args = new HashMap<>();
        args.put("edgeType", EcoreTypes.REFERENCE);

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "sourceId", "invalidTargetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithDefaultEdgeType() {
        // Arrange - no edgeType specified, should default to REFERENCE
        Map<String, String> args = new HashMap<>();

        CreateEdgeOperation operation = new CreateEdgeOperation("edge", "sourceId", "targetId", args);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testGetLabel() {
        // Assert
        assertEquals("Create Ecore Edge", handler.getLabel());
    }
}

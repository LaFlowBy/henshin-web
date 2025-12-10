package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.glsp.graph.GModelRoot;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class CreateEcoreNodeHandlerTest {

    private CreateEcoreNodeHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    @Mock
    private GModelRoot mockRoot;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private EditingDomain editingDomain;
    private Diagram notationModel;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Use the existing test resources
        resourceSet = TestHelper.setupTestRessourceSet();
        ecoreModel = TestHelper.loadEcoreTestRessource(resourceSet);

        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new BasicCommandStack());

        // Create a notation model
        notationModel = NotationFactory.eINSTANCE.createDiagram();

        handler = new CreateEcoreNodeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = CreateEcoreNodeHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }

        // Setup mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getResourceSet()).thenReturn(resourceSet);
        when(modelState.getNotationModel()).thenReturn(notationModel);
        when(modelState.getMetaModel()).thenReturn(ecoreModel);
        when(modelState.getIndex()).thenReturn(index);
        when(modelState.getRoot()).thenReturn(mockRoot);
        when(index.get(any(String.class))).thenReturn(Optional.of(mockRoot));
    }

    @Test
    public void testCreateCommand_WithEClass() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", EcoreTypes.ECLASS);

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("containerId");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithAbstractClass() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", EcoreTypes.ABSTRACT);

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("containerId");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithInterface() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", EcoreTypes.INTERFACE);

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("containerId");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithEnum() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", EcoreTypes.ENUM);

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("containerId");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithDataType() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", EcoreTypes.DATATYPE);

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("containerId");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithoutLocation() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", EcoreTypes.ECLASS);

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setArgs(args);
        operation.setContainerId("containerId");

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithUnknownType() {
        // Arrange
        Map<String, String> args = new HashMap<>();
        args.put("nodeType", "unknownType");

        CreateNodeOperation operation = new CreateNodeOperation("node");
        operation.setLocation(GraphUtil.point(100, 100));
        operation.setArgs(args);
        operation.setContainerId("containerId");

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
        assertEquals("Create Ecore Element", handler.getLabel());
    }
}

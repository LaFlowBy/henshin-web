package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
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
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.operations.DeleteOperation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class DeleteEcoreNodeHandlerTest {

    private DeleteEcoreNodeHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private EditingDomain editingDomain;
    private Diagram notationModel;
    private EClass testClass;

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

        // Create test EClass
        testClass = EcoreFactory.eINSTANCE.createEClass();
        testClass.setName("TestClass");

        handler = new DeleteEcoreNodeHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = DeleteEcoreNodeHandler.class.getDeclaredField("modelState");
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
        when(index.getSemantic("testClassId")).thenReturn(Optional.of((EObject) testClass));
    }

    @Test
    public void testCreateCommand_WithValidElementIds() {
        // Arrange
        List<String> elementIds = Arrays.asList("testClassId");
        DeleteOperation operation = new DeleteOperation(elementIds);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithEmptyElementIds() {
        // Arrange
        List<String> elementIds = Arrays.asList();
        DeleteOperation operation = new DeleteOperation(elementIds);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithNullElementIds() {
        // Arrange
        DeleteOperation operation = new DeleteOperation((List<String>) null);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithNonExistentElement() {
        // Arrange
        when(index.getSemantic("nonExistentId")).thenReturn(Optional.empty());
        when(index.getInheritanceEdge("nonExistentId")).thenReturn(Optional.empty());

        List<String> elementIds = Arrays.asList("nonExistentId");
        DeleteOperation operation = new DeleteOperation(elementIds);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        // With no elements found and no inheritance edges, should return empty
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithMultipleElements() {
        // Arrange
        EClass anotherClass = EcoreFactory.eINSTANCE.createEClass();
        anotherClass.setName("AnotherClass");

        when(index.getSemantic("anotherClassId")).thenReturn(Optional.of((EObject) anotherClass));

        List<String> elementIds = Arrays.asList("testClassId", "anotherClassId");
        DeleteOperation operation = new DeleteOperation(elementIds);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCommandLabel() {
        // Arrange
        List<String> elementIds = Arrays.asList("testClassId");
        DeleteOperation operation = new DeleteOperation(elementIds);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        // CompoundCommand default label is "Remove"
        assertEquals("Remove", result.get().getLabel());
    }
}

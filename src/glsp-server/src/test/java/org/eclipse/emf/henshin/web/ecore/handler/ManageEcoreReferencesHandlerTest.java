package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreReferencesOperation;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT)
public class ManageEcoreReferencesHandlerTest {

    private ManageEcoreReferencesHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    @Mock
    private InstanceModelNotationService notationService;

    @Mock
    private ActionDispatcher actionDispatcher;

    private HenshinResourceSet resourceSet;
    private Resource ecoreModel;
    private EditingDomain editingDomain;
    private Diagram notationModel;
    private EClass sourceClass;
    private EClass targetClass;
    private EReference testReference;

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

        // Create test EClasses
        sourceClass = EcoreFactory.eINSTANCE.createEClass();
        sourceClass.setName("SourceClass");

        targetClass = EcoreFactory.eINSTANCE.createEClass();
        targetClass.setName("TargetClass");

        // Create test EReference
        testReference = EcoreFactory.eINSTANCE.createEReference();
        testReference.setName("testReference");
        testReference.setEType(targetClass);
        testReference.setContainment(false);
        testReference.setLowerBound(0);
        testReference.setUpperBound(1);
        sourceClass.getEStructuralFeatures().add(testReference);

        handler = new ManageEcoreReferencesHandler();

        // Use reflection to set the private field since we are testing
        try {
            Field modelStateField = ManageEcoreReferencesHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);

            Field notationServiceField = ManageEcoreReferencesHandler.class.getDeclaredField("notationService");
            notationServiceField.setAccessible(true);
            notationServiceField.set(handler, notationService);

            Field actionDispatcherField = ManageEcoreReferencesHandler.class.getDeclaredField("actionDispatcher");
            actionDispatcherField.setAccessible(true);
            actionDispatcherField.set(handler, actionDispatcher);
        } catch (Exception e) {
            fail("Failed to inject mock field");
        }

        // Setup mocks
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
        when(modelState.getResourceSet()).thenReturn(resourceSet);
        when(modelState.getNotationModel()).thenReturn(notationModel);
        when(modelState.getMetaModel()).thenReturn(ecoreModel);
        when(modelState.getIndex()).thenReturn(index);
        when(index.getSemantic("referenceId")).thenReturn(Optional.of((EObject) testReference));
    }

    @Test
    public void testCreateCommand_WithValidReference() {
        // Arrange
        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("updatedReference");
        referenceDto.setContainment(true);
        referenceDto.setLowerBound(1);
        referenceDto.setUpperBound(-1);

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertTrue(result.isPresent());
        Command command = result.get();
        assertNotNull(command);
    }

    @Test
    public void testCreateCommand_WithInvalidReferenceId() {
        // Arrange
        when(index.getSemantic("invalidId")).thenReturn(Optional.empty());

        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("invalidId");
        referenceDto.setName("testReference");

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_WithNonReferenceElement() {
        // Arrange
        EObject nonReference = EcoreFactory.eINSTANCE.createEClass();
        when(index.getSemantic("nonReferenceId")).thenReturn(Optional.of(nonReference));

        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("nonReferenceId");
        referenceDto.setName("testReference");

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testCreateCommand_UpdateReferenceName() {
        // Arrange
        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("newReferenceName");
        referenceDto.setContainment(false);
        referenceDto.setLowerBound(0);
        referenceDto.setUpperBound(1);

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();
        command.execute();

        // Assert
        assertEquals("newReferenceName", testReference.getName());
    }

    @Test
    public void testCreateCommand_UpdateContainment() {
        // Arrange
        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("testReference");
        referenceDto.setContainment(true); // Change from false to true
        referenceDto.setLowerBound(0);
        referenceDto.setUpperBound(1);

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();
        command.execute();

        // Assert
        assertTrue(testReference.isContainment());
    }

    @Test
    public void testCreateCommand_UpdateMultiplicity() {
        // Arrange
        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("testReference");
        referenceDto.setContainment(false);
        referenceDto.setLowerBound(1); // Change from 0 to 1
        referenceDto.setUpperBound(-1); // Change from 1 to -1 (many)

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();
        command.execute();

        // Assert
        assertEquals(1, testReference.getLowerBound());
        assertEquals(-1, testReference.getUpperBound());
        assertTrue(testReference.isRequired());
        assertTrue(testReference.isMany());
    }

    @Test
    public void testCreateCommand_AddOppositeReference() {
        // Arrange
        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("testReference");
        referenceDto.setContainment(false);
        referenceDto.setLowerBound(0);
        referenceDto.setUpperBound(1);
        referenceDto.setOppositeName("backReference");
        referenceDto.setOppositeLowerBound(0);
        referenceDto.setOppositeUpperBound(1);
        referenceDto.setOppositeIsContainment(false);

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();
        command.execute();

        // Assert
        assertNotNull(testReference.getEOpposite());
        assertEquals("backReference", testReference.getEOpposite().getName());
        assertEquals(sourceClass, testReference.getEOpposite().getEType());
        assertEquals(testReference, testReference.getEOpposite().getEOpposite());
    }

    @Test
    public void testCreateCommand_UpdateExistingOpposite() {
        // Arrange - first create an opposite reference
        EReference oppositeRef = EcoreFactory.eINSTANCE.createEReference();
        oppositeRef.setName("oldOpposite");
        oppositeRef.setEType(sourceClass);
        oppositeRef.setLowerBound(0);
        oppositeRef.setUpperBound(1);
        oppositeRef.setContainment(false);
        testReference.setEOpposite(oppositeRef);
        oppositeRef.setEOpposite(testReference);
        targetClass.getEStructuralFeatures().add(oppositeRef);

        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("testReference");
        referenceDto.setContainment(false);
        referenceDto.setLowerBound(0);
        referenceDto.setUpperBound(1);
        referenceDto.setOppositeName("newOpposite");
        referenceDto.setOppositeLowerBound(1);
        referenceDto.setOppositeUpperBound(-1);
        referenceDto.setOppositeIsContainment(true);

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();
        command.execute();

        // Assert
        assertNotNull(testReference.getEOpposite());
        assertEquals("newOpposite", testReference.getEOpposite().getName());
        assertEquals(1, testReference.getEOpposite().getLowerBound());
        assertEquals(-1, testReference.getEOpposite().getUpperBound());
        assertTrue(testReference.getEOpposite().isContainment());
    }

    @Test
    public void testCreateCommand_RemoveOppositeReference() {
        // Arrange - first create an opposite reference
        EReference oppositeRef = EcoreFactory.eINSTANCE.createEReference();
        oppositeRef.setName("oppositeToRemove");
        oppositeRef.setEType(sourceClass);
        testReference.setEOpposite(oppositeRef);
        oppositeRef.setEOpposite(testReference);
        targetClass.getEStructuralFeatures().add(oppositeRef);

        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("testReference");
        referenceDto.setContainment(false);
        referenceDto.setLowerBound(0);
        referenceDto.setUpperBound(1);
        referenceDto.setOppositeName(null); // No opposite

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);
        assertTrue(result.isPresent());

        Command command = result.get();
        command.execute();

        // Assert
        assertNull(testReference.getEOpposite());
        assertFalse(targetClass.getEStructuralFeatures().contains(oppositeRef));
    }

    @Test
    public void testCreateCommand_NoChangesNeeded() {
        // Arrange - DTO matches current state exactly
        ManageEcoreReferencesOperation.EcoreReferenceDto referenceDto = new ManageEcoreReferencesOperation.EcoreReferenceDto();
        referenceDto.setReferenceId("referenceId");
        referenceDto.setName("testReference");
        referenceDto.setContainment(false);
        referenceDto.setLowerBound(0);
        referenceDto.setUpperBound(1);
        referenceDto.setOppositeName(null);

        ManageEcoreReferencesOperation operation = new ManageEcoreReferencesOperation(referenceDto);

        // Act
        Optional<Command> result = handler.createCommand(operation);

        // Assert
        assertFalse(result.isPresent()); // No changes needed, so no command
    }

    @Test
    public void testGetLabel() {
        // Act & Assert
        assertEquals("Manage Ecore References", handler.getLabel());
    }

    @Test
    public void testEcoreReferenceDto_HelperMethods() {
        // Test isMany() helper method
        ManageEcoreReferencesOperation.EcoreReferenceDto dto = new ManageEcoreReferencesOperation.EcoreReferenceDto();

        dto.setUpperBound(1);
        assertFalse(dto.isMany());

        dto.setUpperBound(-1);
        assertTrue(dto.isMany());

        dto.setUpperBound(5);
        assertTrue(dto.isMany());

        // Test isRequired() helper method
        dto.setLowerBound(0);
        assertFalse(dto.isRequired());

        dto.setLowerBound(1);
        assertTrue(dto.isRequired());

        dto.setLowerBound(2);
        assertTrue(dto.isRequired());
    }
}

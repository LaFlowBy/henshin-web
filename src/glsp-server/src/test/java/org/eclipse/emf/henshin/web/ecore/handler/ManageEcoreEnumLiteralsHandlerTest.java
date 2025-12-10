package org.eclipse.emf.henshin.web.ecore.handler;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreEnumLiteralsOperation;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class ManageEcoreEnumLiteralsHandlerTest {

    private ManageEcoreEnumLiteralsHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    private EEnum testEnum;
    private EPackage testPackage;
    private AdapterFactoryEditingDomain editingDomain;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        handler = new ManageEcoreEnumLiteralsHandler();

        // Create test model
        testPackage = EcoreFactory.eINSTANCE.createEPackage();
        testPackage.setName("TestPackage");

        testEnum = EcoreFactory.eINSTANCE.createEEnum();
        testEnum.setName("TestEnum");
        testPackage.getEClassifiers().add(testEnum);

        // Create editing domain
        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new org.eclipse.emf.common.command.BasicCommandStack());

        // Inject model state using reflection
        try {
            Field modelStateField = ManageEcoreEnumLiteralsHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }

        when(modelState.getIndex()).thenReturn(index);
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
    }

    @Test
    public void testCreateNewEnumLiterals() {
        // Given
        String nodeId = "testEnum";
        when(index.getSemantic(nodeId)).thenReturn(Optional.of(testEnum));

        List<ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto> literals = Arrays.asList(
                new ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto("LITERAL1", "literal1", 0),
                new ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto("LITERAL2", "literal2", 1));

        ManageEcoreEnumLiteralsOperation operation = new ManageEcoreEnumLiteralsOperation(nodeId, literals);

        // When
        Optional<Command> commandOpt = handler.createCommand(operation);

        // Then
        assertTrue(commandOpt.isPresent());
        Command command = commandOpt.get();
        assertTrue(command.canExecute());

        command.execute();

        assertEquals(2, testEnum.getELiterals().size());

        EEnumLiteral literal1 = testEnum.getELiterals().get(0);
        assertEquals("LITERAL1", literal1.getName());
        assertEquals("literal1", literal1.getLiteral());
        assertEquals(0, literal1.getValue());

        EEnumLiteral literal2 = testEnum.getELiterals().get(1);
        assertEquals("LITERAL2", literal2.getName());
        assertEquals("literal2", literal2.getLiteral());
        assertEquals(1, literal2.getValue());
    }

    @Test
    public void testReplaceEnumLiterals() {
        // Given - create existing enum literals
        EEnumLiteral existingLiteral1 = EcoreFactory.eINSTANCE.createEEnumLiteral();
        existingLiteral1.setName("OLD_LITERAL1");
        existingLiteral1.setLiteral("old_literal1");
        existingLiteral1.setValue(10);
        testEnum.getELiterals().add(existingLiteral1);

        EEnumLiteral existingLiteral2 = EcoreFactory.eINSTANCE.createEEnumLiteral();
        existingLiteral2.setName("OLD_LITERAL2");
        existingLiteral2.setLiteral("old_literal2");
        existingLiteral2.setValue(20);
        testEnum.getELiterals().add(existingLiteral2);

        String nodeId = "testEnum";
        when(index.getSemantic(nodeId)).thenReturn(Optional.of(testEnum));

        // New literals (completely different from existing ones)
        List<ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto> literals = Arrays.asList(
                new ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto("NEW_LITERAL1", "new_literal1", 0),
                new ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto("NEW_LITERAL2", "new_literal2", 1),
                new ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto("NEW_LITERAL3", "new_literal3", 2));

        ManageEcoreEnumLiteralsOperation operation = new ManageEcoreEnumLiteralsOperation(nodeId, literals);

        // When
        Optional<Command> commandOpt = handler.createCommand(operation);

        // Then
        assertTrue(commandOpt.isPresent());
        Command command = commandOpt.get();
        assertTrue(command.canExecute());

        command.execute();

        // Verify all old literals are removed and new ones are added
        assertEquals(3, testEnum.getELiterals().size());

        EEnumLiteral literal1 = testEnum.getELiterals().get(0);
        assertEquals("NEW_LITERAL1", literal1.getName());
        assertEquals("new_literal1", literal1.getLiteral());
        assertEquals(0, literal1.getValue());

        EEnumLiteral literal2 = testEnum.getELiterals().get(1);
        assertEquals("NEW_LITERAL2", literal2.getName());
        assertEquals("new_literal2", literal2.getLiteral());
        assertEquals(1, literal2.getValue());

        EEnumLiteral literal3 = testEnum.getELiterals().get(2);
        assertEquals("NEW_LITERAL3", literal3.getName());
        assertEquals("new_literal3", literal3.getLiteral());
        assertEquals(2, literal3.getValue());
    }

    @Test
    public void testClearAllEnumLiterals() {
        // Given - create existing enum literals
        EEnumLiteral literal1 = EcoreFactory.eINSTANCE.createEEnumLiteral();
        literal1.setName("LITERAL1");
        literal1.setLiteral("literal1");
        literal1.setValue(0);
        testEnum.getELiterals().add(literal1);

        EEnumLiteral literal2 = EcoreFactory.eINSTANCE.createEEnumLiteral();
        literal2.setName("LITERAL2");
        literal2.setLiteral("literal2");
        literal2.setValue(1);
        testEnum.getELiterals().add(literal2);

        String nodeId = "testEnum";
        when(index.getSemantic(nodeId)).thenReturn(Optional.of(testEnum));

        // Empty list means remove all literals
        List<ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto> literals = Arrays.asList();

        ManageEcoreEnumLiteralsOperation operation = new ManageEcoreEnumLiteralsOperation(nodeId, literals);

        // When
        Optional<Command> commandOpt = handler.createCommand(operation);

        // Then
        assertTrue(commandOpt.isPresent());
        Command command = commandOpt.get();
        assertTrue(command.canExecute());

        command.execute();

        // All literals should be removed
        assertEquals(0, testEnum.getELiterals().size());
    }

    @Test
    public void testInvalidNodeId() {
        // Given
        String nodeId = "invalid";
        when(index.getSemantic(nodeId)).thenReturn(Optional.empty());

        ManageEcoreEnumLiteralsOperation operation = new ManageEcoreEnumLiteralsOperation(nodeId, Arrays.asList());

        // When
        Optional<Command> commandOpt = handler.createCommand(operation);

        // Then
        assertFalse(commandOpt.isPresent());
    }

    @Test
    public void testNonEnumElement() {
        // Given
        EClass eClass = EcoreFactory.eINSTANCE.createEClass();
        eClass.setName("TestClass");

        String nodeId = "testClass";
        when(index.getSemantic(nodeId)).thenReturn(Optional.of(eClass));

        ManageEcoreEnumLiteralsOperation operation = new ManageEcoreEnumLiteralsOperation(nodeId, Arrays.asList());

        // When
        Optional<Command> commandOpt = handler.createCommand(operation);

        // Then
        assertFalse(commandOpt.isPresent());
    }
}

package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreDataTypeOperation;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreDataTypeOperation.EcoreDataTypeDto;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class ManageEcoreDataTypeHandlerTest {

    private ManageEcoreDataTypeHandler handler;

    @Mock
    private EcoreModelState modelState;

    @Mock
    private EcoreModelIndex index;

    private EDataType testDataType;
    private EPackage testPackage;
    private AdapterFactoryEditingDomain editingDomain;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        handler = new ManageEcoreDataTypeHandler();

        // Create test model
        testPackage = EcoreFactory.eINSTANCE.createEPackage();
        testPackage.setName("TestPackage");

        testDataType = EcoreFactory.eINSTANCE.createEDataType();
        testDataType.setName("TestDataType");
        testPackage.getEClassifiers().add(testDataType);

        // Create editing domain
        editingDomain = new AdapterFactoryEditingDomain(
                new ComposedAdapterFactory(ComposedAdapterFactory.Descriptor.Registry.INSTANCE),
                new org.eclipse.emf.common.command.BasicCommandStack());

        // Inject model state using reflection
        try {
            Field modelStateField = ManageEcoreDataTypeHandler.class.getDeclaredField("modelState");
            modelStateField.setAccessible(true);
            modelStateField.set(handler, modelState);
        } catch (Exception e) {
            fail("Could not inject modelState: " + e.getMessage());
        }

        // Mock model state behavior
        when(modelState.getIndex()).thenReturn(index);
        when(modelState.getEditingDomain()).thenReturn(editingDomain);
    }

    @Test
    public void testCreateCommandWithInvalidElement() {
        String nodeId = "nonexistent";

        // Mock index to return empty (element not found)
        when(index.getSemantic(nodeId)).thenReturn(Optional.empty());

        EcoreDataTypeDto properties = new EcoreDataTypeDto("Test", "java.lang.String", "String", true);
        ManageEcoreDataTypeOperation operation = new ManageEcoreDataTypeOperation(nodeId, properties);

        Optional<Command> command = handler.createCommand(operation);

        assertFalse(command.isPresent(), "Command should not be present for invalid element");
    }

    @Test
    public void testCreateCommandWithWrongElementType() {
        String nodeId = "package1";

        // Mock index to return wrong element type (EPackage instead of EDataType)
        when(index.getSemantic(nodeId)).thenReturn(Optional.of(testPackage));

        EcoreDataTypeDto properties = new EcoreDataTypeDto("Test", "java.lang.String", "String", true);
        ManageEcoreDataTypeOperation operation = new ManageEcoreDataTypeOperation(nodeId, properties);

        Optional<Command> command = handler.createCommand(operation);

        assertFalse(command.isPresent(), "Command should not be present for wrong element type");
    }

}

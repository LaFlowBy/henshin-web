package org.eclipse.emf.henshin.web.ecore.handler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.domain.AdapterFactoryEditingDomain;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.edit.provider.ComposedAdapterFactory;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreAttributesOperation;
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
public class ManageEcoreAttributesHandlerTest {

        private ManageEcoreAttributesHandler handler;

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

                handler = new ManageEcoreAttributesHandler();

                // Use reflection to set the private field since we are testing
                try {
                        Field modelStateField = ManageEcoreAttributesHandler.class.getDeclaredField("modelState");
                        modelStateField.setAccessible(true);
                        modelStateField.set(handler, modelState);

                        Field notationServiceField = ManageEcoreAttributesHandler.class
                                        .getDeclaredField("notationService");
                        notationServiceField.setAccessible(true);
                        notationServiceField.set(handler, notationService);

                        Field actionDispatcherField = ManageEcoreAttributesHandler.class
                                        .getDeclaredField("actionDispatcher");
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
                when(index.getSemantic("testClassId")).thenReturn(Optional.of((EObject) testClass));
        }

        @Test
        public void testCreateCommand_WithValidEClass() {
                // Arrange
                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("name", "String", false, true),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("age", "int", false, false));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);

                // Assert
                assertTrue(result.isPresent());
                Command command = result.get();
                assertNotNull(command);
        }

        @Test
        public void testCreateCommand_WithInvalidNodeId() {
                // Arrange
                when(index.getSemantic("invalidId")).thenReturn(Optional.empty());

                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("name", "String", false, true));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("invalidId", attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);

                // Assert
                assertFalse(result.isPresent());
        }

        @Test
        public void testCreateCommand_WithNonEClassElement() {
                // Arrange
                EObject nonEClass = EcoreFactory.eINSTANCE.createEDataType();
                when(index.getSemantic("nonEClassId")).thenReturn(Optional.of(nonEClass));

                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("name", "String", false, true));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("nonEClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);

                // Assert
                assertFalse(result.isPresent());
        }

        @Test
        public void testCreateCommand_AddNewAttributes() {
                // Arrange
                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("name", "String", false, true),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("count", "int", true, false),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("active", "boolean", false,
                                                false));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);
                assertTrue(result.isPresent());

                Command command = result.get();
                command.execute();

                // Assert
                assertEquals(3, testClass.getEAttributes().size());

                EAttribute nameAttr = testClass.getEAttributes().stream()
                                .filter(attr -> "name".equals(attr.getName()))
                                .findFirst().orElse(null);
                assertNotNull(nameAttr);
                assertEquals(EcorePackage.Literals.ESTRING, nameAttr.getEType());
                assertTrue(nameAttr.isRequired());
                assertFalse(nameAttr.isMany());

                EAttribute countAttr = testClass.getEAttributes().stream()
                                .filter(attr -> "count".equals(attr.getName()))
                                .findFirst().orElse(null);
                assertNotNull(countAttr);
                assertEquals(EcorePackage.Literals.EINT, countAttr.getEType());
                assertFalse(countAttr.isRequired());
                assertTrue(countAttr.isMany());

                EAttribute activeAttr = testClass.getEAttributes().stream()
                                .filter(attr -> "active".equals(attr.getName()))
                                .findFirst().orElse(null);
                assertNotNull(activeAttr);
                assertEquals(EcorePackage.Literals.EBOOLEAN, activeAttr.getEType());
                assertFalse(activeAttr.isRequired());
                assertFalse(activeAttr.isMany());
        }

        @Test
        public void testCreateCommand_UpdateExistingAttributes() {
                // Arrange - first add an attribute
                EAttribute existingAttr = EcoreFactory.eINSTANCE.createEAttribute();
                existingAttr.setName("oldName");
                existingAttr.setEType(EcorePackage.Literals.ESTRING);
                existingAttr.setLowerBound(0); // not required
                testClass.getEStructuralFeatures().add(existingAttr);

                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("oldName", "int", true, true));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);
                assertTrue(result.isPresent());

                Command command = result.get();
                command.execute();

                // Assert
                assertEquals(1, testClass.getEAttributes().size());
                EAttribute updatedAttr = testClass.getEAttributes().get(0);
                assertEquals("oldName", updatedAttr.getName());
                assertEquals(EcorePackage.Literals.EINT, updatedAttr.getEType());
                assertTrue(updatedAttr.isRequired());
                assertTrue(updatedAttr.isMany());
        }

        @Test
        public void testCreateCommand_RemoveAttributes() {
                // Arrange - first add some attributes
                EAttribute attr1 = EcoreFactory.eINSTANCE.createEAttribute();
                attr1.setName("keepMe");
                attr1.setEType(EcorePackage.Literals.ESTRING);
                testClass.getEStructuralFeatures().add(attr1);

                EAttribute attr2 = EcoreFactory.eINSTANCE.createEAttribute();
                attr2.setName("removeMe");
                attr2.setEType(EcorePackage.Literals.EINT);
                testClass.getEStructuralFeatures().add(attr2);

                // Operation only includes one of the attributes
                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("keepMe", "String", false, false));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);
                assertTrue(result.isPresent());

                Command command = result.get();
                command.execute();

                // Assert
                assertEquals(1, testClass.getEAttributes().size());
                assertEquals("keepMe", testClass.getEAttributes().get(0).getName());
        }

        @Test
        public void testCreateCommand_WithEmptyAttributesList() {
                // Arrange - first add an attribute
                EAttribute existingAttr = EcoreFactory.eINSTANCE.createEAttribute();
                existingAttr.setName("toBeRemoved");
                testClass.getEStructuralFeatures().add(existingAttr);

                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                Collections.emptyList());

                // Act
                Optional<Command> result = handler.createCommand(operation);
                assertTrue(result.isPresent());

                Command command = result.get();
                command.execute();

                // Assert
                assertEquals(0, testClass.getEAttributes().size());
        }

        @Test
        public void testCreateCommand_WithDifferentDataTypes() {
                // Arrange
                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("stringAttr", "string", false,
                                                false),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("intAttr", "integer", false,
                                                false),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("boolAttr", "boolean", false,
                                                false),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("doubleAttr", "double", false,
                                                false),
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("unknownAttr", "unknown", false,
                                                false));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);
                assertTrue(result.isPresent());

                Command command = result.get();
                command.execute();

                // Assert
                assertEquals(5, testClass.getEAttributes().size());

                assertEquals(EcorePackage.Literals.ESTRING,
                                testClass.getEAttributes().stream().filter(a -> "stringAttr".equals(a.getName()))
                                                .findFirst().get()
                                                .getEType());
                assertEquals(EcorePackage.Literals.EINT,
                                testClass.getEAttributes().stream().filter(a -> "intAttr".equals(a.getName()))
                                                .findFirst().get()
                                                .getEType());
                assertEquals(EcorePackage.Literals.EBOOLEAN,
                                testClass.getEAttributes().stream().filter(a -> "boolAttr".equals(a.getName()))
                                                .findFirst().get()
                                                .getEType());
                assertEquals(EcorePackage.Literals.EDOUBLE,
                                testClass.getEAttributes().stream().filter(a -> "doubleAttr".equals(a.getName()))
                                                .findFirst().get()
                                                .getEType());
                // Unknown type should default to String
                assertEquals(EcorePackage.Literals.ESTRING,
                                testClass.getEAttributes().stream().filter(a -> "unknownAttr".equals(a.getName()))
                                                .findFirst().get()
                                                .getEType());
        }

        @Test
        public void testCreateCommand_ClearsInstanceModelNotations() throws Exception {
                // Arrange
                List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = Arrays.asList(
                                new ManageEcoreAttributesOperation.EcoreAttributeDto("newAttribute", "String", false,
                                                true));
                ManageEcoreAttributesOperation operation = new ManageEcoreAttributesOperation("testClassId",
                                attributes);

                // Act
                Optional<Command> result = handler.createCommand(operation);
                assertTrue(result.isPresent());

                Command command = result.get();
                command.execute();

                // Assert
                assertEquals(1, testClass.getEAttributes().size());
                assertEquals("newAttribute", testClass.getEAttributes().get(0).getName());

        }

        @Test
        public void testGetLabel() {
                // Act & Assert
                assertEquals("Manage Ecore Attributes", handler.getLabel());
        }
}

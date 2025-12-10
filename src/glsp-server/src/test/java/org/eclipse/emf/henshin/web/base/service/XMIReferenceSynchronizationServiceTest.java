package org.eclipse.emf.henshin.web.base.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl;
import org.eclipse.emf.henshin.model.resource.HenshinResourceSet;
import org.eclipse.emf.henshin.web.XMI.TestHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class XMIReferenceSynchronizationServiceTest {

    private XMIReferenceSynchronizationService service;

    @Mock
    private Resource mockMetaModel;

    @TempDir
    Path tempDir;

    private HenshinResourceSet resourceSet;
    private Resource ecoreResource;
    private EPackage testPackage;
    private EClass testClass;
    private EReference testReference;

    @BeforeEach
    void setup() throws IOException {
        service = new XMIReferenceSynchronizationService();
        resourceSet = TestHelper.setupTestRessourceSet();
        ecoreResource = TestHelper.loadEcoreTestRessource(resourceSet);

        // Create test metamodel structure
        testPackage = EcoreFactory.eINSTANCE.createEPackage();
        testPackage.setName("TestPackage");
        testPackage.setNsURI("http://test.example.org");
        testPackage.setNsPrefix("test");

        testClass = EcoreFactory.eINSTANCE.createEClass();
        testClass.setName("TestClass");
        testPackage.getEClassifiers().add(testClass);

        testReference = EcoreFactory.eINSTANCE.createEReference();
        testReference.setName("oldReferenceName");
        testClass.getEStructuralFeatures().add(testReference);

        // Setup mock metamodel
        when(mockMetaModel.getURI()).thenReturn(URI.createFileURI(tempDir.resolve("test.ecore").toString()));
        when(mockMetaModel.getContents())
                .thenReturn(new org.eclipse.emf.common.util.BasicEList<>(List.of(testPackage)));

        // Create test ecore file
        Files.createFile(tempDir.resolve("test.ecore"));
    }

    @AfterEach
    void cleanup() {
        if (resourceSet != null) {
            resourceSet.getResources().clear();
        }
    }

    @Test
    void testSynchronizeXMIReferences_WithValidParameters() {
        // Create a test XMI file in temp directory
        Path xmiFile = tempDir.resolve("test.xmi");
        try {
            Files.write(xmiFile,
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?><test:TestClass xmlns:test=\"http://test.example.org\" oldReferenceName=\"value\"/>"
                            .getBytes());
        } catch (IOException e) {
            fail("Failed to create test XMI file");
        }

        // Test the synchronization
        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "oldReferenceName", "newReferenceName", "TestClass");
        });

        // Verify the method completed without throwing exceptions
        verify(mockMetaModel, atLeastOnce()).getURI();
        verify(mockMetaModel, atLeastOnce()).getContents();
    }

    @Test
    void testSynchronizeXMIReferences_WithNullMetaModel() {
        // Test with null metamodel
        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(null, "oldRef", "newRef", "TestClass");
        });

        // Should handle null gracefully without throwing exceptions
    }

    @Test
    void testSynchronizeXMIReferences_WithInvalidURI() {
        // Mock metamodel with null URI
        when(mockMetaModel.getURI()).thenReturn(null);

        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "oldRef", "newRef", "TestClass");
        });

        verify(mockMetaModel).getURI();
    }

    @Test
    void testSynchronizeXMIReferences_WithNonFileURI() {
        // Mock metamodel with non-file URI
        when(mockMetaModel.getURI()).thenReturn(URI.createURI("http://example.com/test.ecore"));

        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "oldRef", "newRef", "TestClass");
        });

        verify(mockMetaModel, atLeastOnce()).getURI();
    }

    @Test
    void testSynchronizeXMIReferences_WithEmptyParameters() {
        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "", "", "");
        });

        verify(mockMetaModel, atLeastOnce()).getURI();
    }

    @Test
    void testSynchronizeXMIReferences_WithNullParameters() {
        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, null, null, null);
        });

        verify(mockMetaModel, atLeastOnce()).getURI();
    }

    @Test
    void testSynchronizeXMIReferences_WithNonExistentWorkspace() {
        // Create URI pointing to non-existent directory
        Path nonExistent = Paths.get("/non/existent/path/test.ecore");
        when(mockMetaModel.getURI()).thenReturn(URI.createFileURI(nonExistent.toString()));

        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "oldRef", "newRef", "TestClass");
        });

        verify(mockMetaModel, atLeastOnce()).getURI();
    }

    @Test
    void testSynchronizeXMIReferences_WithMultipleXMIFiles() throws IOException {
        // Create multiple XMI files
        Files.write(tempDir.resolve("test1.xmi"),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><test:TestClass xmlns:test=\"http://test.example.org\" oldReferenceName=\"value1\"/>"
                        .getBytes());
        Files.write(tempDir.resolve("test2.xmi"),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><test:TestClass xmlns:test=\"http://test.example.org\" oldReferenceName=\"value2\"/>"
                        .getBytes());

        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "oldReferenceName", "newReferenceName", "TestClass");
        });

        // Verify the service processed both files without errors
        verify(mockMetaModel, atLeastOnce()).getURI();
        verify(mockMetaModel, atLeastOnce()).getContents();
    }

    @Test
    void testSynchronizeXMIReferences_ExceptionHandling() {
        // Test exception handling when metamodel throws exception
        when(mockMetaModel.getURI()).thenThrow(new RuntimeException("Test exception"));

        assertDoesNotThrow(() -> {
            service.synchronizeXMIReferences(mockMetaModel, "oldRef", "newRef", "TestClass");
        });

        verify(mockMetaModel).getURI();
    }
}
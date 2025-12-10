package org.eclipse.emf.henshin.web.base.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.util.Collections;

public class XmiFileUtilsTest {

    @TempDir
    Path tempDir;

    private Path ecoreFile;

    @BeforeEach
    void setupEcoreFile() throws IOException {
        // Create a test Ecore file
        ecoreFile = tempDir.resolve("test.ecore");
        createTestEcoreFile(ecoreFile);
    }

    @Test
    public void testCreateXmiFile_WithNonExistentEcoreFile() {
        // Arrange
        String folderPath = tempDir.toString();
        String fileName = "testInstance";
        String ecoreFilePath = tempDir.resolve("nonexistent.ecore").toString();

        // Act & Assert
        assertThrows(Exception.class, () -> {
            XmiFileUtils.createXmiFile(folderPath, fileName, ecoreFilePath);
        });
    }

    @Test
    public void testCreateXmiFile_WithPathPrefix() throws IOException {
        // Arrange
        String folderPath = "file:" + tempDir.toString();
        String fileName = "testInstance";
        String ecoreFilePath = "file:" + ecoreFile.toString();

        // Act
        XmiFileUtils.createXmiFile(folderPath, fileName, ecoreFilePath);

        // Assert
        Path xmiFile = tempDir.resolve("testInstance.xmi");
        assertTrue(Files.exists(xmiFile));
    }

    private void createTestEcoreFile(Path ecoreFilePath) throws IOException {
        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("ecore", new XMIResourceFactoryImpl());

        EPackage ePackage = EcoreFactory.eINSTANCE.createEPackage();
        ePackage.setName("TestPackage");
        ePackage.setNsURI("http://testpackage");
        ePackage.setNsPrefix("testpackage");

        EClass testClass = EcoreFactory.eINSTANCE.createEClass();
        testClass.setName("TestClass");

        EAttribute nameAttribute = EcoreFactory.eINSTANCE.createEAttribute();
        nameAttribute.setName("name");
        nameAttribute.setEType(EcorePackage.Literals.ESTRING);

        testClass.getEStructuralFeatures().add(nameAttribute);
        ePackage.getEClassifiers().add(testClass);

        URI fileURI = URI.createFileURI(ecoreFilePath.toString());
        Resource resource = resourceSet.createResource(fileURI);
        resource.getContents().add(ePackage);
        resource.save(Collections.EMPTY_MAP);
    }
}
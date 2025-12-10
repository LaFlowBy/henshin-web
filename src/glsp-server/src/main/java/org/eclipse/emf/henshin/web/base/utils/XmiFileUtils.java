package org.eclipse.emf.henshin.web.base.utils;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;

public class XmiFileUtils {

    /**
     * Creates an XMI file with example instances based on an existing Ecore file.
     * 
     * @param folderPath    The folder where the XMI file should be created
     * @param fileName      The name of the XMI file (without extension)
     * @param ecoreFilePath The path to the Ecore file to base the instances on
     * @throws IOException if file creation fails
     */
    public static void createXmiFile(String folderPath, String fileName, String ecoreFilePath) throws IOException {
        // Handle path prefix if present
        String actualFolderPath = folderPath;
        int colonIndex = folderPath.indexOf(':');
        if (colonIndex != -1 && colonIndex + 1 < folderPath.length()) {
            actualFolderPath = folderPath.substring(colonIndex + 1);
        }

        String actualEcorePath = ecoreFilePath;
        colonIndex = ecoreFilePath.indexOf(':');
        if (colonIndex != -1 && colonIndex + 1 < ecoreFilePath.length()) {
            actualEcorePath = ecoreFilePath.substring(colonIndex + 1);
        }

        Path folder = Paths.get(actualFolderPath);
        Path ecorePath = Paths.get(actualEcorePath);

        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("ecore", new XMIResourceFactoryImpl());

        URI ecoreURI = URI.createFileURI(ecorePath.toString());
        Resource ecoreResource = resourceSet.getResource(ecoreURI, true);
        EPackage ePackage = (EPackage) ecoreResource.getContents().get(0);

        EFactory factory = ePackage.getEFactoryInstance();

        // Find the first EClass in the package to create an example instance
        EClass exampleClass = findFirstEClass(ePackage);
        if (exampleClass == null) {
            throw new IOException("No EClass found in the Ecore model to create instances from");
        }

        EObject exampleInstance = factory.create(exampleClass);

        // Set default values for attributes
        setDefaultAttributeValues(exampleInstance, exampleClass);

        URI fileURI = URI.createFileURI(folder.resolve(fileName + ".xmi").toString());
        Resource resource = resourceSet.createResource(fileURI);
        resource.getContents().add(exampleInstance);

        resource.save(Collections.EMPTY_MAP);
    }

    /**
     * Creates an XMI file with example instances using a project name for both the
     * file and ecore reference.
     * This is a convenience method for backward compatibility with
     * CreateProjectOperationHandler.
     * 
     * @param folder      The folder where the XMI file should be created
     * @param projectName The name used for both the XMI file and to locate the
     *                    Ecore file
     * @throws IOException if file creation fails
     */
    public static void createXmiFile(Path folder, String projectName) throws IOException {
        String ecoreFilePath = folder.resolve(projectName + ".ecore").toString();
        createXmiFile(folder.toString(), projectName, ecoreFilePath);
    }

    /**
     * Finds the first EClass in an EPackage (including nested packages).
     */
    private static EClass findFirstEClass(EPackage ePackage) {
        for (EClassifier classifier : ePackage.getEClassifiers()) {
            if (classifier instanceof EClass) {
                return (EClass) classifier;
            }
        }

        // Search in nested packages
        for (EPackage subPackage : ePackage.getESubpackages()) {
            EClass found = findFirstEClass(subPackage);
            if (found != null) {
                return found;
            }
        }

        return null;
    }

    /**
     * Sets default values for string attributes in an EObject.
     */
    private static void setDefaultAttributeValues(EObject instance, EClass eClass) {
        for (EAttribute attribute : eClass.getEAllAttributes()) {
            if (attribute.getEType() == EcorePackage.Literals.ESTRING) {
                instance.eSet(attribute, "Example Instance");
            }
            // Add more default types as needed
        }
    }
}
package org.eclipse.emf.henshin.web.base.service;

import com.google.inject.Singleton;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.XMIResource;

import java.io.File;
import java.util.*;

/**
 * Service for synchronizing XMI instance model references when ecore reference
 * names change, and for managing XMI file closures and notation cleanup when
 * Henshin rule files are modified.
 * 
 * This service handles updating all XMI files in the workspace when reference
 * names in the metamodel are changed, ensuring that instance models remain
 * consistent
 * with the updated metamodel structure. It also manages closing XMI files and
 * clearing their notations when Henshin rules are modified.
 */
@Singleton
public class XMIReferenceSynchronizationService {

    /**
     * Synchronizes all XMI instance files in the workspace with the current
     * metamodel.
     * This method should be called after any reference name changes in the ecore
     * model.
     * 
     * @param metaModel        The metamodel resource
     * @param oldReferenceName The old name of the reference that was changed
     * @param newReferenceName The new name of the reference
     * @param sourceClassName  The name of the EClass that contains the reference
     */
    public void synchronizeXMIReferences(Resource metaModel, String oldReferenceName, String newReferenceName,
            String sourceClassName) {
        try {
            if (metaModel == null || metaModel.getURI() == null || !metaModel.getURI().isFile()) {
                System.err.println("Warning: Cannot synchronize XMI references - invalid metamodel URI");
                return;
            }

            File ecoreFile = new File(metaModel.getURI().toFileString());
            File workspaceDir = ecoreFile.getParentFile();

            if (workspaceDir == null || !workspaceDir.exists()) {
                System.err.println("Warning: Cannot synchronize XMI references - workspace directory not found");
                return;
            }

            List<File> xmiFiles = findXmiFiles(workspaceDir);

            for (File xmiFile : xmiFiles) {
                synchronizeXMIFile(xmiFile, oldReferenceName, newReferenceName, sourceClassName, metaModel);
            }

        } catch (Exception e) {
            System.err.println("Error during XMI reference synchronization: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Synchronizes a single XMI file with the updated reference names.
     * 
     * @param xmiFile          The XMI file to synchronize
     * @param oldReferenceName The old reference name
     * @param newReferenceName The new reference name
     * @param sourceClassName  The class containing the reference
     * @param metaModel        The metamodel resource
     */
    private void synchronizeXMIFile(File xmiFile, String oldReferenceName, String newReferenceName,
            String sourceClassName, Resource metaModel) {
        try {
            ResourceSet resourceSet = new ResourceSetImpl();

            resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap()
                    .put("ecore", new org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl());
            resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap()
                    .put("xmi", new org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl());

            EObject rootObject = metaModel.getContents().get(0);
            if (rootObject instanceof EPackage) {
                EPackage ePackage = (EPackage) rootObject;
                resourceSet.getPackageRegistry().put(ePackage.getNsURI(), ePackage);
            }

            URI xmiURI = URI.createFileURI(xmiFile.getAbsolutePath());
            Resource xmiResource = resourceSet.getResource(xmiURI, true);

            if (xmiResource == null) {
                System.err.println("Warning: Could not load XMI file: " + xmiFile.getName());
                return;
            }

            boolean modified = false;

            for (EObject rootElement : xmiResource.getContents()) {
                if (updateReferencesInObject(rootElement, oldReferenceName, newReferenceName, sourceClassName)) {
                    modified = true;
                }
            }

            if (modified) {
                Map<String, Object> saveOptions = new HashMap<>();
                if (xmiResource instanceof XMIResource) {
                    saveOptions.put(XMIResource.OPTION_ENCODING, "UTF-8");
                    saveOptions.put(XMIResource.OPTION_XML_VERSION, "1.0");
                }

                xmiResource.save(saveOptions);
            }

        } catch (Exception e) {
            System.err.println("Error synchronizing XMI file " + xmiFile.getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Recursively updates references in an EObject and its children.
     * 
     * @param eObject          The object to update
     * @param oldReferenceName The old reference name
     * @param newReferenceName The new reference name
     * @param sourceClassName  The class containing the reference
     * @return true if any modifications were made
     */
    private boolean updateReferencesInObject(EObject eObject, String oldReferenceName,
            String newReferenceName, String sourceClassName) {
        boolean modified = false;

        EClass eClass = eObject.eClass();
        if (eClass.getName().equals(sourceClassName)) {

            EReference oldContainmentRef = findReference(eClass, oldReferenceName);
            EReference newContainmentRef = findReference(eClass, newReferenceName);

            if (oldContainmentRef != null && newContainmentRef != null &&
                    oldContainmentRef.isContainment() && newContainmentRef.isContainment()) {

                Object oldValue = eObject.eGet(oldContainmentRef);
                if (oldValue != null) {
                    eObject.eUnset(oldContainmentRef);
                    eObject.eSet(newContainmentRef, oldValue);
                    modified = true;
                }
            }
        }

        for (EReference reference : eClass.getEAllReferences()) {
            if (!reference.isContainment() && reference.getName().equals(oldReferenceName)) {
                Object value = eObject.eGet(reference);
                if (value != null) {
                    EReference newReference = findReference(eClass, newReferenceName);
                    if (newReference != null) {
                        eObject.eUnset(reference);
                        eObject.eSet(newReference, value);
                        modified = true;
                    }
                }
            }
        }

        for (EObject child : eObject.eContents()) {
            if (updateReferencesInObject(child, oldReferenceName, newReferenceName, sourceClassName)) {
                modified = true;
            }
        }

        return modified;
    }

    /**
     * Finds a reference by name in an EClass.
     * 
     * @param eClass        The EClass to search in
     * @param referenceName The name of the reference to find
     * @return The EReference if found, null otherwise
     */
    private EReference findReference(EClass eClass, String referenceName) {
        for (EReference reference : eClass.getEAllReferences()) {
            if (reference.getName().equals(referenceName)) {
                return reference;
            }
        }
        return null;
    }

    /**
     * Recursively finds all .xmi files in the given directory.
     * 
     * @param directory The directory to search in
     * @return List of all .xmi files found
     */
    private List<File> findXmiFiles(File directory) {
        List<File> xmiFiles = new ArrayList<>();

        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            return xmiFiles;
        }

        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    if (!file.getName().startsWith(".")) {
                        xmiFiles.addAll(findXmiFiles(file));
                    }
                } else if (file.getName().toLowerCase().endsWith(".xmi")) {
                    xmiFiles.add(file);
                }
            }
        }

        return xmiFiles;
    }

    /**
     * Validates that the synchronization can be performed.
     * 
     * @param metaModel The metamodel resource to check
     * @return true if synchronization is possible, false otherwise
     */
    public boolean canSynchronize(Resource metaModel) {
        try {
            return metaModel != null &&
                    metaModel.getURI() != null &&
                    metaModel.getURI().isFile();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Gets the number of XMI files that would be affected by synchronization.
     * 
     * @param metaModel The metamodel resource
     * @return The number of XMI files in the workspace
     */
    public int getXMIFileCount(Resource metaModel) {
        try {
            if (metaModel == null || metaModel.getURI() == null || !metaModel.getURI().isFile()) {
                return 0;
            }

            File ecoreFile = new File(metaModel.getURI().toFileString());
            File workspaceDir = ecoreFile.getParentFile();

            if (workspaceDir == null || !workspaceDir.exists()) {
                return 0;
            }

            return findXmiFiles(workspaceDir).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Clears all notation files for XMI instance models in the workspace.
     * This should be called when Henshin rule files are modified, as the rule
     * changes
     * may invalidate existing instance model notations.
     * 
     * @param workspaceDir The workspace directory containing XMI files
     */
    public void clearAllXMINotations(File workspaceDir) {
        try {
            if (workspaceDir == null || !workspaceDir.exists()) {
                System.err.println("Warning: Cannot clear XMI notations - workspace directory not found");
                return;
            }

            List<File> xmiFiles = findXmiFiles(workspaceDir);

            for (File xmiFile : xmiFiles) {
                clearNotationForXMIFile(xmiFile);
            }

        } catch (Exception e) {
            System.err.println("Error during XMI notation cleanup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Clears notation file for a specific XMI instance model file.
     * 
     * @param xmiFile The XMI file whose notation should be cleared
     */
    private void clearNotationForXMIFile(File xmiFile) {
        try {
            File parentDir = xmiFile.getParentFile();
            File notationsDir = new File(parentDir, ".notations");

            if (!notationsDir.exists()) {
                return;
            }

            String xmiBaseName = xmiFile.getName();
            if (xmiBaseName.toLowerCase().endsWith(".xmi")) {
                xmiBaseName = xmiBaseName.substring(0, xmiBaseName.length() - 4);
            }

            File notationFile = new File(notationsDir, xmiBaseName + ".notation");

            if (notationFile.exists()) {
                boolean deleted = notationFile.delete();
                if (deleted) {
                    System.out.println("Cleared notation file for XMI instance model: " + xmiFile.getName());
                } else {
                    System.err.println("Failed to delete notation file for: " + xmiFile.getName());
                }
            }

        } catch (Exception e) {
            System.err.println("Error clearing notation for " + xmiFile.getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
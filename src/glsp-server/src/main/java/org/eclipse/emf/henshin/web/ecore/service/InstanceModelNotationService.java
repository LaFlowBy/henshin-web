package org.eclipse.emf.henshin.web.ecore.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service for managing notation files for instance models.
 * 
 * This service tracks changes to metamodel (ecore) files and clears XMI
 * notations
 * when the metamodel file is saved, ensuring that instance models are properly
 * refreshed after metamodel modifications are persisted.
 */
@Singleton
public class InstanceModelNotationService {

    @Inject
    protected EcoreModelState modelState;

    /**
     * Set of URIs of ecore files that have pending changes.
     * Changes are tracked here but only acted upon when the file is saved.
     */
    private final Set<URI> pendingMetamodelChanges = new HashSet<>();

    /**
     * Marks that the metamodel (ecore file) has been modified.
     * The change is remembered but XMI notations are not cleared until the file is
     * saved.
     */
    public void markMetamodelChanged() {
        try {
            URI ecoreURI = modelState.getMetaModel().getURI();
            if (ecoreURI == null) {
                return;
            }

            synchronized (pendingMetamodelChanges) {
                pendingMetamodelChanges.add(ecoreURI);
                System.out.println("Marked metamodel as changed (pending save): " + ecoreURI.lastSegment());
            }
        } catch (Exception e) {
            System.err.println("Warning: Failed to mark metamodel as changed: " + e.getMessage());
        }
    }

    /**
     * Handles the save event of a metamodel (ecore) file by clearing XMI notations
     * if changes were pending.
     * This should be called when the .ecore file is saved.
     * 
     * @return true if XMI notations were cleared, false if there were no pending
     *         changes
     */
    public boolean handleMetamodelSaved() {
        try {
            URI ecoreURI = modelState.getMetaModel().getURI();
            if (ecoreURI == null || !ecoreURI.isFile()) {
                System.err.println("Warning: Cannot handle metamodel save - invalid ecore URI");
                return false;
            }

            boolean hadPendingChanges;
            synchronized (pendingMetamodelChanges) {
                hadPendingChanges = pendingMetamodelChanges.remove(ecoreURI);
            }

            if (!hadPendingChanges) {
                return false;
            }

            File ecoreFile = new File(ecoreURI.toFileString());
            File workspaceDir = ecoreFile.getParentFile();

            if (workspaceDir == null || !workspaceDir.exists()) {
                System.err.println("Warning: Cannot handle metamodel save - workspace directory not found");
                return false;
            }

            List<File> xmiFiles = findXmiFiles(workspaceDir);

            for (File xmiFile : xmiFiles) {
                clearNotationForInstanceModel(xmiFile);
            }

            return true;

        } catch (Exception e) {
            System.err.println("Error handling metamodel save: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks if there are any pending changes for the current metamodel.
     * 
     * @return true if there are pending changes, false otherwise
     */
    public boolean hasPendingChanges() {
        try {
            URI ecoreURI = modelState.getMetaModel().getURI();
            if (ecoreURI == null) {
                return false;
            }
            synchronized (pendingMetamodelChanges) {
                return pendingMetamodelChanges.contains(ecoreURI);
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Clears all pending changes without processing them.
     * This can be used if changes are discarded or reset.
     */
    public void clearPendingChanges() {
        synchronized (pendingMetamodelChanges) {
            pendingMetamodelChanges.clear();
        }
    }

    /**
     * Clears notation files for a specific instance model file.
     * 
     * @param xmiFile The .xmi instance model file whose notation should be cleared
     */
    public void clearNotationForInstanceModel(File xmiFile) {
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
                    System.out.println("Cleared notation file for instance model: " + xmiFile.getName());
                }
            }

        } catch (Exception e) {
            System.err.println("Error clearing notation for " + xmiFile.getName() + ": " + e.getMessage());
        }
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
                      if (!file.getName().equals(".notations")) {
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
     * Checks if the current workspace has any instance model files that might be
     * affected.
     * 
     * @return true if there are .xmi files in the workspace, false otherwise
     */
    public boolean hasInstanceModels() {
        try {
            URI ecoreURI = modelState.getMetaModel().getURI();
            if (ecoreURI == null || !ecoreURI.isFile()) {
                return false;
            }

            File ecoreFile = new File(ecoreURI.toFileString());
            File workspaceDir = ecoreFile.getParentFile();

            if (workspaceDir == null || !workspaceDir.exists()) {
                return false;
            }

            List<File> xmiFiles = findXmiFiles(workspaceDir);
            return !xmiFiles.isEmpty();

        } catch (Exception e) {
            return false;
        }
    }
}
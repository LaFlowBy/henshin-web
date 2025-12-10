package org.eclipse.emf.henshin.web.base.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

/**
 * Service for managing XMI instance model state when Henshin rule files are
 * modified.
 * 
 * This service tracks changes to Henshin rule files and clears XMI notations
 * when
 * the rule file is saved, ensuring that instance models are properly refreshed
 * after rule modifications are persisted.
 */
@Singleton
public class HenshinRuleSynchronizationService {

    @Inject
    protected XMIReferenceSynchronizationService xmiSyncService;

    /**
     * Set of URIs of Henshin files that have pending changes.
     * Changes are tracked here but only acted upon when the file is saved.
     */
    private final Set<URI> pendingChanges = new HashSet<>();

    /**
     * Marks that a Henshin rule file has been modified.
     * The change is remembered but XMI notations are not cleared until the file is
     * saved.
     * 
     * @param henshinResource The Henshin rule resource that was modified
     */
    public void markRuleFileChanged(Resource henshinResource) {
        if (henshinResource == null || henshinResource.getURI() == null) {
            return;
        }

        synchronized (pendingChanges) {
            pendingChanges.add(henshinResource.getURI());
        }
    }

    /**
     * Marks that a Henshin rule file has been modified.
     * This overload accepts a URI directly instead of a Resource.
     * 
     * @param henshinURI The URI of the Henshin rule file that was modified
     */
    public void markRuleFileChanged(URI henshinURI) {
        if (henshinURI == null) {
            return;
        }

        synchronized (pendingChanges) {
            pendingChanges.add(henshinURI);
        }
    }

    /**
     * Handles the save event of a Henshin rule file by clearing XMI notations if
     * changes were pending.
     * This should be called when the .henshin file is saved.
     * 
     * @param henshinResource The Henshin rule resource that was saved
     * @return true if XMI notations were cleared, false if there were no pending
     *         changes
     */
    public boolean handleRuleFileSaved(Resource henshinResource) {
        try {
            if (henshinResource == null || henshinResource.getURI() == null || !henshinResource.getURI().isFile()) {
                System.err.println("Warning: Cannot handle rule file save - invalid Henshin resource URI");
                return false;
            }

            URI henshinURI = henshinResource.getURI();

            boolean hadPendingChanges;
            synchronized (pendingChanges) {
                hadPendingChanges = pendingChanges.remove(henshinURI);
            }

            if (!hadPendingChanges) {
                return false;
            }

            File henshinFile = new File(henshinURI.toFileString());
            File workspaceDir = henshinFile.getParentFile();

            if (workspaceDir == null || !workspaceDir.exists()) {
                System.err.println("Warning: Cannot handle rule file save - workspace directory not found");
                return false;
            }

            xmiSyncService.clearAllXMINotations(workspaceDir);

            return true;

        } catch (Exception e) {
            System.err.println("Error handling rule file save: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Handles the save event of a Henshin rule file by clearing XMI notations if
     * changes were pending.
     * This overload accepts a URI directly instead of a Resource.
     * 
     * @param henshinURI The URI of the Henshin rule file that was saved
     * @return true if XMI notations were cleared, false if there were no pending
     *         changes
     */
    public boolean handleRuleFileSaved(URI henshinURI) {
        try {
            if (henshinURI == null || !henshinURI.isFile()) {
                System.err.println("Warning: Cannot handle rule file save - invalid Henshin URI");
                return false;
            }

            boolean hadPendingChanges;
            synchronized (pendingChanges) {
                hadPendingChanges = pendingChanges.remove(henshinURI);
            }

            if (!hadPendingChanges) {
                return false;
            }

            File henshinFile = new File(henshinURI.toFileString());
            File workspaceDir = henshinFile.getParentFile();

            if (workspaceDir == null || !workspaceDir.exists()) {
                System.err.println("Warning: Cannot handle rule file save - workspace directory not found");
                return false;
            }

            xmiSyncService.clearAllXMINotations(workspaceDir);

            return true;

        } catch (Exception e) {
            System.err.println("Error handling rule file save: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks if there are any pending changes for a given Henshin rule file.
     * 
     * @param henshinURI The URI of the Henshin rule file to check
     * @return true if there are pending changes, false otherwise
     */
    public boolean hasPendingChanges(URI henshinURI) {
        if (henshinURI == null) {
            return false;
        }
        synchronized (pendingChanges) {
            return pendingChanges.contains(henshinURI);
        }
    }

    /**
     * Clears all pending changes without processing them.
     * This can be used if changes are discarded or reset.
     */
    public void clearPendingChanges() {
        synchronized (pendingChanges) {
            pendingChanges.clear();
        }
    }

    /**
     * Validates that rule synchronization can be performed.
     * 
     * @param henshinResource The Henshin resource to check
     * @return true if synchronization is possible, false otherwise
     */
    public boolean canSynchronize(Resource henshinResource) {
        try {
            return henshinResource != null &&
                    henshinResource.getURI() != null &&
                    henshinResource.getURI().isFile();
        } catch (Exception e) {
            return false;
        }
    }
}

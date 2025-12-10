package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.operations.Operation;

public class ManageEcorePackageOperation extends Operation {
    public static final String KIND = "manage-ecore-package";

    private String packageId;
    private String name;
    private String nsURI;
    private String nsPrefix;

    public ManageEcorePackageOperation() {
        super(KIND);
    }

    public ManageEcorePackageOperation(String packageId, String name, String nsURI, String nsPrefix) {
        super(KIND);
        this.packageId = packageId;
        this.name = name;
        this.nsURI = nsURI;
        this.nsPrefix = nsPrefix;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNsURI() {
        return nsURI;
    }

    public void setNsURI(String nsURI) {
        this.nsURI = nsURI;
    }

    public String getNsPrefix() {
        return nsPrefix;
    }

    public void setNsPrefix(String nsPrefix) {
        this.nsPrefix = nsPrefix;
    }
}

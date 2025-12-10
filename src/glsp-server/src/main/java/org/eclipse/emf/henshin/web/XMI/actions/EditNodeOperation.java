package org.eclipse.emf.henshin.web.XMI.actions;

import org.eclipse.glsp.server.operations.Operation;

public class EditNodeOperation extends Operation {

    public static final String KIND = "edit-node-operation";

    private String nodeId;

    private String feature;

    private String value;

    public EditNodeOperation() {
        super(KIND);
        this.nodeId = null;
        this.feature = null;
        this.value = null;
    }

    public EditNodeOperation(String nodeId, String feature, String value) {
        super(KIND);
        this.nodeId = nodeId;
        this.feature = feature;
        this.value = value;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}

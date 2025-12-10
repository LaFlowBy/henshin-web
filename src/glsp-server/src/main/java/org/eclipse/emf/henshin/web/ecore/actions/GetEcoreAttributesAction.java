package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.actions.RequestAction;
import org.eclipse.glsp.server.actions.ResponseAction;

public class GetEcoreAttributesAction extends RequestAction<GetEcoreAttributesResponseAction> {
    public static final String KIND = "get-ecore-attributes";

    private String nodeId;

    public GetEcoreAttributesAction() {
        super(KIND);
    }

    public GetEcoreAttributesAction(String nodeId) {
        super(KIND);
        this.nodeId = nodeId;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
}

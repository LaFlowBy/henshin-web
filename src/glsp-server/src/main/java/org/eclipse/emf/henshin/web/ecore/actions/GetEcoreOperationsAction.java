package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.actions.RequestAction;

public class GetEcoreOperationsAction extends RequestAction<GetEcoreOperationsResponseAction> {
    public static final String KIND = "get-ecore-operations";

    private String nodeId;

    public GetEcoreOperationsAction() {
        super(KIND);
    }

    public GetEcoreOperationsAction(String nodeId) {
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

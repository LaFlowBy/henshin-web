package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

import java.util.List;

public class GetEcoreOperationsResponseAction extends ResponseAction {
    public static final String KIND = "get-ecore-operations";

    private String nodeId;
    private List<ManageEcoreOperationsOperation.EcoreOperationDto> operations;

    public GetEcoreOperationsResponseAction() {
        super(KIND);
    }

    public GetEcoreOperationsResponseAction(String nodeId,
            List<ManageEcoreOperationsOperation.EcoreOperationDto> operations) {
        super(KIND);
        this.nodeId = nodeId;
        this.operations = operations;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public List<ManageEcoreOperationsOperation.EcoreOperationDto> getOperations() {
        return operations;
    }

    public void setOperations(List<ManageEcoreOperationsOperation.EcoreOperationDto> operations) {
        this.operations = operations;
    }
}

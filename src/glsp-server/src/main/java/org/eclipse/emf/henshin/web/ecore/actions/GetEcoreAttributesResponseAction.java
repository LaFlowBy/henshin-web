package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

import java.util.List;

public class GetEcoreAttributesResponseAction extends ResponseAction {
    public static final String KIND = "get-ecore-attributes";

    private String nodeId;
    private List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes;

    public GetEcoreAttributesResponseAction() {
        super(KIND);
    }

    public GetEcoreAttributesResponseAction(String nodeId,
            List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes) {
        super(KIND);
        this.nodeId = nodeId;
        this.attributes = attributes;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public List<ManageEcoreAttributesOperation.EcoreAttributeDto> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes) {
        this.attributes = attributes;
    }
}

package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.actions.Action;
import org.eclipse.glsp.server.actions.RequestAction;

public class GetRuleAttributesAction extends RequestAction<GetRuleAttributesResponseAction> {
    public static final String KIND = "get-rule-attributes";

    private String nodeId;

    public GetRuleAttributesAction() {
        super(KIND);
    }

    public GetRuleAttributesAction(String nodeId) {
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
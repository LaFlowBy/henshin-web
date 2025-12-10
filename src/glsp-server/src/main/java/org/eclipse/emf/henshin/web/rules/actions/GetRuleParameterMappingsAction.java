package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.actions.Action;

public class GetRuleParameterMappingsAction extends Action {
    public static final String KIND = "get-rule-parameter-mappings";

    private String nodeId;

    public GetRuleParameterMappingsAction() {
        super(KIND);
    }

    public GetRuleParameterMappingsAction(String nodeId) {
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
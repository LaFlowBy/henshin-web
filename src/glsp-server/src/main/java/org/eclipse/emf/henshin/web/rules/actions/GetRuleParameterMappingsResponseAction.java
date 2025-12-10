package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

import java.util.List;

public class GetRuleParameterMappingsResponseAction extends ResponseAction {
    public static final String KIND = "get-rule-parameter-mappings";

    private String nodeId;
    private List<RuleParameterMappingDto> mappings;

    public GetRuleParameterMappingsResponseAction() {
        super(KIND);
    }

    public GetRuleParameterMappingsResponseAction(String nodeId, List<RuleParameterMappingDto> mappings) {
        super(KIND);
        this.nodeId = nodeId;
        this.mappings = mappings;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public List<RuleParameterMappingDto> getMappings() {
        return mappings;
    }

    public void setMappings(List<RuleParameterMappingDto> mappings) {
        this.mappings = mappings;
    }

    public static class RuleParameterMappingDto {
        private String attributeName;
        private String parameterName;

        public RuleParameterMappingDto() {}

        public RuleParameterMappingDto(String attributeName, String parameterName) {
            this.attributeName = attributeName;
            this.parameterName = parameterName;
        }

        public String getAttributeName() {
            return attributeName;
        }

        public void setAttributeName(String attributeName) {
            this.attributeName = attributeName;
        }

        public String getParameterName() {
            return parameterName;
        }

        public void setParameterName(String parameterName) {
            this.parameterName = parameterName;
        }
    }
}
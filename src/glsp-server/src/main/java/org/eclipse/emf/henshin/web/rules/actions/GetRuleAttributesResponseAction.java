package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

import java.util.List;

public class GetRuleAttributesResponseAction extends ResponseAction {
    public static final String KIND = "get-rule-attributes";

    private String nodeId;
    private List<RuleAttributeDto> attributes;

    public GetRuleAttributesResponseAction() {
        super(KIND);
    }

    public GetRuleAttributesResponseAction(String nodeId, List<RuleAttributeDto> attributes) {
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

    public List<RuleAttributeDto> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<RuleAttributeDto> attributes) {
        this.attributes = attributes;
    }

    public static class RuleAttributeDto {
        private String name;
        private String type;

        public RuleAttributeDto() {
        }

        public RuleAttributeDto(String name, String type) {
            this.name = name;
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }
}
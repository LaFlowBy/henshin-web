package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.operations.Operation;

import java.util.List;

public class ManageEcoreAttributesOperation extends Operation {
    public static final String KIND = "manage-ecore-attributes";

    private String nodeId;
    private List<EcoreAttributeDto> attributes;

    public ManageEcoreAttributesOperation() {
        super(KIND);
    }

    public ManageEcoreAttributesOperation(String nodeId, List<EcoreAttributeDto> attributes) {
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

    public List<EcoreAttributeDto> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<EcoreAttributeDto> attributes) {
        this.attributes = attributes;
    }

    /**
     * Data Transfer Object for Ecore Attributes
     */
    public static class EcoreAttributeDto {
        private String name;
        private String type;
        private boolean isMany;
        private boolean isRequired;

        public EcoreAttributeDto() {
        }

        public EcoreAttributeDto(String name, String type, boolean isMany, boolean isRequired) {
            this.name = name;
            this.type = type;
            this.isMany = isMany;
            this.isRequired = isRequired;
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

        public boolean isMany() {
            return isMany;
        }

        public void setMany(boolean many) {
            isMany = many;
        }

        public boolean isRequired() {
            return isRequired;
        }

        public void setRequired(boolean required) {
            isRequired = required;
        }
    }
}

package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.operations.Operation;

import java.util.List;

public class ManageEcoreEnumLiteralsOperation extends Operation {
    public static final String KIND = "manage-ecore-enum-literals";

    private String nodeId;
    private List<EcoreEnumLiteralDto> literals;

    public ManageEcoreEnumLiteralsOperation() {
        super(KIND);
    }

    public ManageEcoreEnumLiteralsOperation(String nodeId, List<EcoreEnumLiteralDto> literals) {
        super(KIND);
        this.nodeId = nodeId;
        this.literals = literals;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public List<EcoreEnumLiteralDto> getLiterals() {
        return literals;
    }

    public void setLiterals(List<EcoreEnumLiteralDto> literals) {
        this.literals = literals;
    }

    /**
     * Data Transfer Object for Enum Literals
     */
    public static class EcoreEnumLiteralDto {
        private String name;
        private String literal;
        private int value;

        public EcoreEnumLiteralDto() {
        }

        public EcoreEnumLiteralDto(String name, String literal, int value) {
            this.name = name;
            this.literal = literal;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLiteral() {
            return literal;
        }

        public void setLiteral(String literal) {
            this.literal = literal;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }
}

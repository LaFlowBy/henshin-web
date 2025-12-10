package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.operations.Operation;

import java.util.List;

public class ManageEcoreOperationsOperation extends Operation {
    public static final String KIND = "manage-ecore-operations";

    private String nodeId;
    private List<EcoreOperationDto> operations;

    public ManageEcoreOperationsOperation() {
        super(KIND);
    }

    public ManageEcoreOperationsOperation(String nodeId, List<EcoreOperationDto> operations) {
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

    public List<EcoreOperationDto> getOperations() {
        return operations;
    }

    public void setOperations(List<EcoreOperationDto> operations) {
        this.operations = operations;
    }

    /**
     * Data Transfer Object for Ecore Operations
     */
    public static class EcoreOperationDto {
        private String name;
        private String returnType = "void";
        private boolean isReturnMany;
        private List<EcoreParameterDto> parameters;
        private boolean isAbstract;
        private String visibility = "public"; // "public", "private", "protected", "package"

        public EcoreOperationDto() {
        }

        public EcoreOperationDto(String name, String returnType, boolean isReturnMany,
                List<EcoreParameterDto> parameters, boolean isAbstract, String visibility) {
            this.name = name;
            this.returnType = returnType;
            this.isReturnMany = isReturnMany;
            this.parameters = parameters;
            this.isAbstract = isAbstract;
            this.visibility = visibility;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getReturnType() {
            return returnType;
        }

        public void setReturnType(String returnType) {
            this.returnType = returnType;
        }

        public boolean isReturnMany() {
            return isReturnMany;
        }

        public void setReturnMany(boolean returnMany) {
            isReturnMany = returnMany;
        }

        public List<EcoreParameterDto> getParameters() {
            return parameters;
        }

        public void setParameters(List<EcoreParameterDto> parameters) {
            this.parameters = parameters;
        }

        public boolean isAbstract() {
            return isAbstract;
        }

        public void setAbstract(boolean isAbstract) {
            this.isAbstract = isAbstract;
        }

        public String getVisibility() {
            return visibility;
        }

        public void setVisibility(String visibility) {
            this.visibility = visibility;
        }
    }

    /**
     * Data Transfer Object for Operation Parameters
     */
    public static class EcoreParameterDto {
        private String name;
        private String type = "String";
        private boolean isMany;

        public EcoreParameterDto() {
        }

        public EcoreParameterDto(String name, String type, boolean isMany) {
            this.name = name;
            this.type = type;
            this.isMany = isMany;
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
    }
}

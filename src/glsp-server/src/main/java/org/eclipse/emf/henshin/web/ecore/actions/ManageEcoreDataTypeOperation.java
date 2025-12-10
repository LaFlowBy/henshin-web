package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.operations.Operation;

public class ManageEcoreDataTypeOperation extends Operation {
    public static final String KIND = "manage-ecore-datatype";

    private String elementId;
    private EcoreDataTypeDto properties;

    public ManageEcoreDataTypeOperation() {
        super(KIND);
    }

    public ManageEcoreDataTypeOperation(String elementId, EcoreDataTypeDto properties) {
        super(KIND);
        this.elementId = elementId;
        this.properties = properties;
    }

    public String getElementId() {
        return elementId;
    }

    public void setElementId(String elementId) {
        this.elementId = elementId;
    }

    public EcoreDataTypeDto getProperties() {
        return properties;
    }

    public void setProperties(EcoreDataTypeDto properties) {
        this.properties = properties;
    }

    /**
     * Data Transfer Object for DataType properties
     */
    public static class EcoreDataTypeDto {
        private String name;
        private String instanceClassName;
        private String instanceTypeName;
        private boolean serializable;

        public EcoreDataTypeDto() {
        }

        public EcoreDataTypeDto(String name, String instanceClassName, String instanceTypeName, boolean serializable) {
            this.name = name;
            this.instanceClassName = instanceClassName;
            this.instanceTypeName = instanceTypeName;
            this.serializable = serializable;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getInstanceClassName() {
            return instanceClassName;
        }

        public void setInstanceClassName(String instanceClassName) {
            this.instanceClassName = instanceClassName;
        }

        public String getInstanceTypeName() {
            return instanceTypeName;
        }

        public void setInstanceTypeName(String instanceTypeName) {
            this.instanceTypeName = instanceTypeName;
        }

        public boolean isSerializable() {
            return serializable;
        }

        public void setSerializable(boolean serializable) {
            this.serializable = serializable;
        }
    }
}

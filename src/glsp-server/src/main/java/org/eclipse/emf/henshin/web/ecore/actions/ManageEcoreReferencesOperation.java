package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.operations.Operation;

import java.util.List;

public class ManageEcoreReferencesOperation extends Operation {
    public static final String KIND = "manage-ecore-reference";

    private EcoreReferenceDto reference;

    public ManageEcoreReferencesOperation() {
        super(KIND);
    }

    public ManageEcoreReferencesOperation(EcoreReferenceDto reference) {
        super(KIND);
        this.reference = reference;
    }

    public EcoreReferenceDto getReference() {
        return reference;
    }

    public void setReferences(EcoreReferenceDto reference) {
        this.reference = reference;
    }

    /**
     * Data Transfer Object for Ecore References
     */
    public static class EcoreReferenceDto {
        private String name;
        private String referenceId;
        private String sourceId;
        private String targetId;
        private boolean isContainment;
        private int lowerBound;
        private int upperBound;
        private String oppositeName; // For bidirectional references
        private int oppositeLowerBound;
        private int oppositeUpperBound;
        private boolean oppositeIsContainment;

        public EcoreReferenceDto() {
        }

        public EcoreReferenceDto(String name, String sourceId, String targetId, boolean isContainment,
                int lowerBound, int upperBound, String oppositeName) {
            this.name = name;
            this.sourceId = sourceId;
            this.targetId = targetId;
            this.isContainment = isContainment;
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
            this.oppositeName = oppositeName;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getReferenceId() {
            return referenceId;
        }

        public void setReferenceId(String referenceId) {
            this.referenceId = referenceId;
        }

        public String getSourceId() {
            return sourceId;
        }

        public void setSourceId(String sourceId) {
            this.sourceId = sourceId;
        }

        public String getTargetId() {
            return targetId;
        }

        public void setTargetId(String targetId) {
            this.targetId = targetId;
        }

        public boolean isContainment() {
            return isContainment;
        }

        public void setContainment(boolean containment) {
            isContainment = containment;
        }

        public int getLowerBound() {
            return lowerBound;
        }

        public void setLowerBound(int lowerBound) {
            this.lowerBound = lowerBound;
        }

        public int getUpperBound() {
            return upperBound;
        }

        public void setUpperBound(int upperBound) {
            this.upperBound = upperBound;
        }

        public String getOppositeName() {
            return oppositeName;
        }

        public void setOppositeName(String oppositeName) {
            this.oppositeName = oppositeName;
        }

        public int getOppositeUpperBound() {
            return oppositeUpperBound;
        }

        public void setOppositeUpperBound(int oppositeUpperBound) {
            this.oppositeUpperBound = oppositeUpperBound;
        }

        public int getOppositeLowerBound() {
            return oppositeLowerBound;
        }

        public void setOppositeLowerBound(int oppositeLowerBound) {
            this.oppositeLowerBound = oppositeLowerBound;
        }

        public boolean isOppositeIsContainment() {
            return oppositeIsContainment;
        }

        public void setOppositeIsContainment(boolean oppositeIsContainment) {
            this.oppositeIsContainment = oppositeIsContainment;
        }

        /**
         * Helper method to check if the reference is many-valued (upperBound != 1)
         */
        public boolean isMany() {
            return upperBound != 1;
        }

        /**
         * Helper method to check if the reference is required (lowerBound > 0)
         */
        public boolean isRequired() {
            return lowerBound > 0;
        }
    }
}

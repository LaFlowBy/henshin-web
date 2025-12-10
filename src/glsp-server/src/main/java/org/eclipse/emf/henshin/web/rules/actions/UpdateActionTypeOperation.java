package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.operations.Operation;

public class UpdateActionTypeOperation extends Operation {
    public static final String KIND = "update-action-type";

    private String actionType;
    private String elementId;
    private boolean isMulti = false;
    private String fragment = null;

    public UpdateActionTypeOperation() {
        super(KIND);
    }

    public UpdateActionTypeOperation(String actionType, String elementId) {
        super(KIND);
        this.actionType = actionType;
        this.elementId = elementId;
    }

    public UpdateActionTypeOperation(String actionType, String elementId, boolean isMulti) {
        super(KIND);
        this.actionType = actionType;
        this.elementId = elementId;
        this.isMulti = isMulti;
    }

    public UpdateActionTypeOperation(String actionType, String elementId, boolean isMulti, String fragment) {
        super(KIND);
        this.actionType = actionType;
        this.elementId = elementId;
        this.isMulti = isMulti;
        this.fragment = fragment;
    }

    public String getElementId() {
        return elementId;
    }

    public String getActionType() {
        return actionType;
    }

    public boolean isMulti() {
        return isMulti;
    }

    public String getFragment() {
        return fragment;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public void setElementId(String elementId) {
        this.elementId = elementId;
    }

    public void setMulti(boolean isMulti) {
        this.isMulti = isMulti;
    }

    public void setFragment(String fragment) {
        this.fragment = fragment;
    }
}

package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.operations.Operation;

public class DeleteRuleOperation extends Operation {
    public static final String KIND = "delete-rule";
    private final String ruleName;

    public DeleteRuleOperation(String ruleName) {
        super(KIND);
        this.ruleName = ruleName;
    }

    public DeleteRuleOperation() {
        super(KIND);
        this.ruleName = null;
    }

    public String getRuleName() {
        return ruleName;
    }
}
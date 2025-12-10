package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.actions.RequestAction;
import org.eclipse.glsp.server.operations.Operation;

public class AddRuleOperation extends Operation {
    public static final String KIND = "add-rule";
    private String ruleName;
    public AddRuleOperation() {
        super(KIND);
    }

    public AddRuleOperation(String ruleName) {
        super(KIND);
        this.ruleName = ruleName;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
}
package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

public class AddRuleResponseAction extends ResponseAction {
    public static final String KIND = "add-rule-response";
    private String newRuleName;
    public AddRuleResponseAction() {
        super(KIND);
    }

    public AddRuleResponseAction(String newRuleName) {
        super(KIND);
        this.newRuleName = newRuleName;
    }

    public String getNewRuleName() {
        return newRuleName;
    }

    public void setNewRuleName(String newRuleName) {
        this.newRuleName = newRuleName;
    }
}

package org.eclipse.emf.henshin.web.base.actions;

import org.eclipse.glsp.server.actions.Action;

public class SelectRuleAction extends Action {
    public static final String KIND = "select-rule";
    public final String ruleName;

    public SelectRuleAction(String ruleName) {
        super(KIND);
        this.ruleName = ruleName;
    }

    public SelectRuleAction() {
        super(KIND);
        this.ruleName = null;
    }
}

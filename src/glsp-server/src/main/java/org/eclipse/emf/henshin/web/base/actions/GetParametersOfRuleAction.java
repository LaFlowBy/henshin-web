package org.eclipse.emf.henshin.web.base.actions;
import org.eclipse.glsp.server.actions.RequestAction;

public class GetParametersOfRuleAction extends RequestAction<GetParametersOfRuleResponseAction> {
    public static final String KIND = "get-rule-parameter";
    public final String ruleName;

    public GetParametersOfRuleAction() {
            super(KIND);
            this.ruleName = null;
        }
    public GetParametersOfRuleAction(String ruleName) {
        super(KIND);
        this.ruleName = ruleName;
    }
}

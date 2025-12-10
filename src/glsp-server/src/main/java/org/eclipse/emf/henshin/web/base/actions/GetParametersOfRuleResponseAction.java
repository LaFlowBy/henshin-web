package org.eclipse.emf.henshin.web.base.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

public class GetParametersOfRuleResponseAction extends ResponseAction {
    public static final String KIND = "get-rule-parameter-response";
    public final String ruleName;
    public final ParameterDto[] parameters;

    public GetParametersOfRuleResponseAction(String ruleName, ParameterDto[] parameterNames) {
        super(KIND);
        this.ruleName = ruleName;
        this.parameters = parameterNames;
    }
}

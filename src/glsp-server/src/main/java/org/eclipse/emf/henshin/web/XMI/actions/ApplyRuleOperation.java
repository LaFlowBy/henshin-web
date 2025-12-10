package org.eclipse.emf.henshin.web.XMI.actions;

import org.eclipse.glsp.server.operations.Operation;

import java.util.Map;

public class ApplyRuleOperation extends Operation {
    public static final String KIND = "applyRule";

    private String ruleName;

    private Map<String,Object> parameters;

    public ApplyRuleOperation() {
        super(KIND);
    }

    public ApplyRuleOperation(String ruleName) {
        super(KIND);
        this.ruleName = ruleName;
    }

    public ApplyRuleOperation(String ruleName, Map<String, Object> parameters) {
        super(KIND);
        this.ruleName = ruleName;
        this.parameters = parameters;
    }


    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
}

package org.eclipse.emf.henshin.web.rules.actions;

import org.eclipse.emf.henshin.web.base.actions.ParameterDto;
import org.eclipse.glsp.server.operations.Operation;

public class UpdateRuleOperation extends Operation {
    public static final String KIND = "update-rule";
    private final String oldRuleName;
    private final String newRuleName;
    private ParameterDto[] parameters;


    public UpdateRuleOperation(String oldRuleName, String newRuleName, ParameterDto[] parameters) {
        super(KIND);
        this.oldRuleName = oldRuleName;
        this.newRuleName = newRuleName;
        this.parameters = parameters;
    }

    public UpdateRuleOperation() {
        super(KIND);
        this.oldRuleName = null;
        this.newRuleName = null;
        this.parameters = new ParameterDto[0];
    }

    public String getOldRuleName() {
        return oldRuleName;
    }

    public String getNewRuleName() {
        return newRuleName;
    }

    public ParameterDto[] getParameters() {
        return parameters;
    }
}

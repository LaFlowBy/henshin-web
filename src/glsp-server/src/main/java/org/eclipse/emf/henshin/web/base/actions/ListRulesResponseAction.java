package org.eclipse.emf.henshin.web.base.actions;

import org.eclipse.glsp.server.actions.ResponseAction;

import java.util.List;

public class ListRulesResponseAction extends ResponseAction {
    public static final String KIND = "henshinRulesResponse";
    public final List<String> ruleNames;

    public ListRulesResponseAction(List<String> ruleNames) {
        super(KIND);
        this.ruleNames = ruleNames;
    }
}

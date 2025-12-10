package org.eclipse.emf.henshin.web.base.actions;

import org.eclipse.glsp.server.actions.RequestAction;

public class ListRulesAction extends RequestAction<ListRulesResponseAction> {
    public static final String KIND = "requestHenshinRules";
    public ListRulesAction() {
        super(KIND);
    }
}

package org.eclipse.emf.henshin.web.XMI.actions;

import org.eclipse.glsp.server.actions.Action;

public class OpenParameterFormAction extends Action {
    public static final String KIND = "open-parameter-form";
    public final String ruleName;

    public OpenParameterFormAction(String ruleName) {
        super(KIND);
        this.ruleName = ruleName;
    }
}

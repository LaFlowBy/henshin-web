package org.eclipse.emf.henshin.web.XMI.actions;
import org.eclipse.glsp.server.operations.Operation;

public class SetShowRootNodeAction extends Operation {
    public static final String KIND = "set-show-root-node";
    public final boolean showRootNode;

    public SetShowRootNodeAction(boolean showRootNode) {
        super(KIND);
        this.showRootNode = showRootNode;
    }

    public SetShowRootNodeAction() {
        super(KIND);
        this.showRootNode = true;
    }
}

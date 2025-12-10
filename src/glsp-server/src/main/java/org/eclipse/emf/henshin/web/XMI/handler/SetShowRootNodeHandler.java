package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.web.XMI.actions.SetShowRootNodeAction;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import java.util.Optional;

public class SetShowRootNodeHandler extends EMFOperationHandler<SetShowRootNodeAction> {

    @Inject
    private XMIModelState modelState;

    @Override
    public Optional<Command> createCommand(SetShowRootNodeAction operation) {

        Command showRootNodeCommand = new ChangeCommand(modelState.getInstanceModel()) {
            @Override
            protected void doExecute() {
                modelState.setShowRootNode(operation.showRootNode);
            }

            @Override
            public String getLabel() {
                return "Set Show Root Node";
            }

            @Override
            public boolean canUndo() {
                return false;
            }
        };

        return Optional.of(showRootNodeCommand);
    }
}

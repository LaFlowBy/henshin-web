package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.Action;
import org.eclipse.emf.henshin.model.GraphElement;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.rules.actions.UpdateActionTypeOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.Optional;

public class UpdateActionTypeHandler extends EMFOperationHandler<UpdateActionTypeOperation> {

    @Inject
    private RuleModelState modelState;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    @Override
    public Optional<Command> createCommand(UpdateActionTypeOperation operation) {
        if (operation == null || operation.getElementId() == null) {
            return Optional.empty();
        }

        String rawElementId = operation.getElementId();
        int lastIndex = rawElementId.lastIndexOf("_action_label");
        if (lastIndex == -1) {
            return Optional.empty();
        }

        String elementId = rawElementId.substring(0, lastIndex);
        GraphElement node = modelState.getIndex().getRuleElement(elementId);

        return Optional.of(new ChangeCommand(modelState.getRules()) {

            @Override
            protected void doExecute() {
                try {
                    String actionTypeStr = operation.getActionType();
                    Action.Type actionType = toActionType(actionTypeStr);

                    String fragment = operation.getFragment();

                    Action action = new Action(actionType, operation.isMulti(), new String[0], fragment);

                    node.setAction(action);
                    System.out.println("DEBUG: Action set successfully on node: " + elementId);

                    handleRuleFileChange();
                } catch (Exception e) {
                    System.err.println("ERROR: Failed to execute UpdateActionType: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public String getLabel() {
                return "Update Action Type";
            }
        });
    }

    /**
     * Handles the aftermath of rule file changes by marking them as changed.
     * The actual XMI notation clearing will happen when the file is saved.
     */
    private void handleRuleFileChange() {
        try {
            if (modelState.getRules() != null && modelState.getRules().eResource() != null) {
                var ruleResource = modelState.getRules().eResource();

                if (ruleSyncService.canSynchronize(ruleResource)) {
                    ruleSyncService.markRuleFileChanged(ruleResource);
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Failed to mark rule file as changed: " + e.getMessage());
        }
    }

    public Action.Type toActionType(String actionName) {
        switch (actionName) {
            case "preserve":
                return Action.Type.PRESERVE;
            case "create":
                return Action.Type.CREATE;
            case "delete":
                return Action.Type.DELETE;
            case "forbid":
                return Action.Type.FORBID;
            case "require":
                return Action.Type.REQUIRE;
            default:
                return null;
        }
    }
}

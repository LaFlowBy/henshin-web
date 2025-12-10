package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.Unit;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.rules.actions.DeleteRuleOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.List;
import java.util.Optional;

public class DeleteRuleOperationHandler extends EMFOperationHandler<DeleteRuleOperation> {

    @Inject
    private RuleModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    @Override
    public Optional<Command> createCommand(DeleteRuleOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        Unit ruleToDelete = modelState.getRules().getUnit(operation.getRuleName());

        Command deleteCommand = new ChangeCommand(modelState.getNotationModel()) {

            @Override
            protected void doExecute() {
                if (ruleToDelete != null) {
                    modelState.getRules().getUnits().remove(ruleToDelete);
                    modelState.setCurrentRule("");
                }

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                modelState.getRules().getUnits().add(ruleToDelete);
                modelState.setCurrentRule(ruleToDelete.getName());

                handleRuleFileChange();
            }

            @Override
            public void redo() {
                doExecute();
            }

            @Override
            public String getLabel() {
                return "Delete Rule";
            }

            @Override
            public boolean canUndo() {
                return false;
            }
        };
        return Optional.of(deleteCommand);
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

    @Override
    public String getLabel() {
        return "DeleteRule";
    }
}

package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.HenshinFactory;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.rules.actions.AddRuleOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.utils.MessageActionUtil;

import java.util.Optional;

public class AddRuleOperationHandler extends EMFOperationHandler<AddRuleOperation> {

    @Inject
    private RuleModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    @Override
    public Optional<Command> createCommand(AddRuleOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        Module module = modelState.getRules();

        Rule newRule = HenshinFactory.eINSTANCE.createRule();
        newRule.setName(operation.getRuleName());

        Command updateCommand = new ChangeCommand(modelState.getNotationModel()) {

            @Override
            protected void doExecute() {
                module.getUnits().add(newRule);
                modelState.setCurrentRule(newRule.getName());
                actionDispatcher
                        .dispatch(MessageActionUtil.info("Rule '" + newRule.getName() + "' created successfully."));

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                module.getUnits().remove(newRule);
                modelState.setCurrentRule("");

                handleRuleFileChange();
            }

            @Override
            public void redo() {
                doExecute();
            }

            @Override
            public String getLabel() {
                return "Rename Rule";
            }

            @Override
            public boolean canUndo() {
                return false;
            }
        };

        return Optional.of(updateCommand);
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
        return "AddRule";
    }
}

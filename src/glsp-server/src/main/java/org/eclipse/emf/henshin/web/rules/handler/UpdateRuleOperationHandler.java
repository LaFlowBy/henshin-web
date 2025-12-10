package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.Parameter;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.actions.ParameterDto;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.rules.actions.UpdateRuleOperation;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.Optional;

public class UpdateRuleOperationHandler extends EMFOperationHandler<UpdateRuleOperation> {

    @Inject
    private RuleModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    @Override
    public Optional<Command> createCommand(UpdateRuleOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        Rule rule = modelState.getCurrentRule();
        if (rule == null) {
            return Optional.empty();
        }

        Command renameCommand = new ChangeCommand(modelState.getNotationModel()) {

            @Override
            protected void doExecute() {
                rule.setName(operation.getNewRuleName());
                modelState.setCurrentRule(operation.getNewRuleName());

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                rule.setName(operation.getOldRuleName());
                modelState.setCurrentRule(operation.getOldRuleName());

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

        Command parameterCommand = new ChangeCommand(modelState.getNotationModel()) {
            EList<Parameter> parameters;

            @Override
            protected void doExecute() {
                parameters = rule.getParameters();
                updateParameters(rule, operation.getParameters());

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                rule.getParameters().clear();
                rule.getParameters().addAll(parameters);

                handleRuleFileChange();
            }

            @Override
            public void redo() {
                doExecute();
            }

            @Override
            public String getLabel() {
                return "Update Rule Parameters";
            }

            @Override
            public boolean canUndo() {
                return false;
            }
        };

        CompoundCommand command = new CompoundCommand("Update Rule Command");
        command.append(renameCommand);
        command.append(parameterCommand);

        return Optional.of(command);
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
            e.printStackTrace();
        }
    }

    private void updateParameters(Rule rule, ParameterDto[] parameters) {

        rule.getParameters().removeIf(existing -> java.util.Arrays.stream(parameters)
                .noneMatch(updated -> updated.getName().equals(existing.getName())));

        for (var updatedDto : parameters) {
            Parameter stored = rule.getParameter(updatedDto.getName());
            if (stored == null) {
                Parameter newParam = org.eclipse.emf.henshin.model.HenshinFactory.eINSTANCE.createParameter();
                newParam.setName(updatedDto.getName());
                newParam.setType(updatedDto.getType());
                newParam.setKind(updatedDto.getKind());
                rule.getParameters().add(newParam);
            } else {
                stored.setType(updatedDto.getType());
                stored.setName(updatedDto.getName());
                stored.setKind(updatedDto.getKind());
            }
        }
    }

    @Override
    public String getLabel() {
        return "UpdateRule";
    }
}

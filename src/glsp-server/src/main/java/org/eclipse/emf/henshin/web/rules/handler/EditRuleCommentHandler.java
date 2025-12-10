package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.Annotation;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.features.directediting.ApplyLabelEditOperation;

import java.util.Optional;

public class EditRuleCommentHandler extends EMFOperationHandler<ApplyLabelEditOperation> {

    @Inject
    protected RuleModelState modelState;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    @Override
    public Optional<Command> createCommand(ApplyLabelEditOperation operation) {
        String labelId = operation.getLabelId();
        String newText = operation.getText();

        if (!labelId.endsWith("_label")) {
            return Optional.empty();
        }

        String annotationId = labelId.replace("_label", "");
        Rule rule = modelState.getCurrentRule();

        if (rule == null) {
            return Optional.empty();
        }

        Annotation annotation = null;
        for (Annotation ann : rule.getAnnotations()) {
            if ("comment".equals(ann.getKey())) {
                String annId = ann.eResource().getURIFragment(ann);
                if (annotationId.equals(annId)) {
                    annotation = ann;
                    break;
                }
            }
        }

        if (annotation == null) {
            return Optional.empty();
        }

        final Annotation finalAnnotation = annotation;
        Command command = new ChangeCommand(modelState.getNotationModel()) {
            String oldValue;

            @Override
            protected void doExecute() {
                oldValue = finalAnnotation.getValue();
                finalAnnotation.setValue(newText);
                handleRuleFileChange();
            }

            @Override
            public void undo() {
                finalAnnotation.setValue(oldValue);
                handleRuleFileChange();
            }

            @Override
            public void redo() {
                doExecute();
            }

            @Override
            public String getLabel() {
                return "Edit Comment";
            }

            @Override
            public boolean canUndo() {
                return true;
            }
        };

        return Optional.of(command);
    }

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
}

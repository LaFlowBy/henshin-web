package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.model.Annotation;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.emf.henshin.web.rules.operations.EditRuleCommentOperation;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.Optional;

public class EditRuleCommentOperationHandler extends EMFOperationHandler<EditRuleCommentOperation> {

    @Inject
    protected RuleModelState modelState;

    @Override
    public Optional<Command> createCommand(EditRuleCommentOperation operation) {
        if (operation.getElementId() == null || operation.getNewComment() == null) {
            return Optional.empty();
        }

        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand();

        Rule rule = modelState.getCurrentRule();
        if (rule == null) {
            return Optional.empty();
        }

        // Find the annotation that corresponds to this comment
        Annotation annotation = null;
        for (Annotation ann : rule.getAnnotations()) {
            if ("comment".equals(ann.getKey())) {
                String annId = ann.eResource().getURIFragment(ann);
                if (operation.getElementId().equals(annId)) {
                    annotation = ann;
                    break;
                }
            }
        }

        if (annotation != null) {
            // Update the annotation value
            Command setValueCommand = SetCommand.create(editingDomain, annotation,
                    annotation.eClass().getEStructuralFeature("value"), operation.getNewComment());
            compoundCommand.append(setValueCommand);
        }

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    @Override
    public String getLabel() {
        return "Edit Rule Comment";
    }
}
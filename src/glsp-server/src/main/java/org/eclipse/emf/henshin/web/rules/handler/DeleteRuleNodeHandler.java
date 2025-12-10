package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.Annotation;
import org.eclipse.emf.henshin.model.Edge;
import org.eclipse.emf.henshin.model.Node;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.operations.DeleteOperation;

import java.util.Objects;
import java.util.Optional;

public class DeleteRuleNodeHandler extends EMFOperationHandler<DeleteOperation> {

    @Inject
    protected RuleModelState modelState;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    @Override
    public Optional<Command> createCommand(final DeleteOperation operation) {
        if (operation == null || operation.getElementIds() == null) {
            return Optional.empty();
        }

        CompoundCommand command = new CompoundCommand();
        Rule rule = modelState.getCurrentRule();

        for (String id : operation.getElementIds()) {
            EObject eObject = rule.eResource().getEObject(id);

            Command removeCommand = new ChangeCommand(rule.eResource()) {
                @Override
                protected void doExecute() {
                    if (eObject instanceof Node) {
                        rule.removeNode((Node) eObject, true);
                        // Remove shape notation for node
                        removeNotationForElement(id);
                    } else if (eObject instanceof Edge) {
                        rule.removeEdge((Edge) eObject, true);
                        // Remove edge notation for edge
                        removeNotationForElement(id);
                    } else if (eObject instanceof Annotation) {
                        rule.getAnnotations().remove(eObject);
                        // Remove shape notation for annotation
                        removeNotationForElement(id);
                    }

                    handleRuleFileChange();
                }

                @Override
                public String getLabel() {
                    return "Remove Rule Element";
                }
            };

            command.append(removeCommand);
        }

        return Optional.of(command);
    }

    /**
     * Removes notation for the given element ID from the notation model.
     */
    private void removeNotationForElement(String elementId) {
        NotationElement notationElement = modelState.getNotationModel().getElements().stream()
                .filter(e -> Objects.equals(e.getSemanticElement().getElementId(), elementId))
                .findFirst()
                .orElse(null);

        if (notationElement != null) {
            modelState.getNotationModel().getElements().remove(notationElement);
        }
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
        return "Delete";
    }
}

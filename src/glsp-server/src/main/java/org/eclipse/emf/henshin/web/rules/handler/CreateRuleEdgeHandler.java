package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.Edge;
import org.eclipse.emf.henshin.model.Node;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.layout.RuleNotationFactory;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.actions.MessageAction;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.operations.CreateEdgeOperation;
import org.eclipse.glsp.server.types.Severity;

import java.util.Optional;

public class CreateRuleEdgeHandler extends EMFCreateOperationHandler<CreateEdgeOperation> {

    @Inject
    protected RuleModelState modelState;

    @Inject
    protected ActionDispatcher actionDispatcher;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    public CreateRuleEdgeHandler() {
        super(DefaultTypes.EDGE);
    }

    @Override
    public Optional<Command> createCommand(CreateEdgeOperation operation) {
        if (operation == null || operation.getArgs() == null) {
            return Optional.empty();
        }

        if (operation.getSourceElementId() == null || operation.getTargetElementId() == null) {
            return Optional.empty();
        }

        Rule rule = modelState.getCurrentRule();
        Node source = (Node) modelState.getIndex().getRuleElement(operation.getSourceElementId());
        Node target = (Node) modelState.getIndex().getRuleElement(operation.getTargetElementId());

        if (source == null || target == null) {
            if (actionDispatcher != null) {
                actionDispatcher.dispatch(new MessageAction(Severity.ERROR, "Source or target node not found"));
            }
            return Optional.empty();
        }

        String edgeType = operation.getArgs().get("edgeType");
        if (edgeType == null) {
            edgeType = operation.getArgs().get("classType");
        }
        final String finalEdgeType = (edgeType != null) ? edgeType : "auto";

        EReference reference;
        if ("auto".equals(finalEdgeType)) {
            reference = source.getType().getEAllReferences().stream()
                    .filter(ref -> ref.getEType() == target.getType())
                    .findFirst()
                    .orElse(null);
        } else {
            reference = source.getType().getEAllReferences().stream()
                    .filter(ref -> ref.getEType() == target.getType() && ref.getName().equals(finalEdgeType))
                    .findFirst()
                    .orElse(null);
        }

        if (reference == null) {
            if (actionDispatcher != null) {
                actionDispatcher.dispatch(new MessageAction(Severity.ERROR, "No such reference exists"));
            }
            return Optional.empty();
        }

        if (!rule.canCreateEdge(source, target, reference)) {
            if (actionDispatcher != null) {
                actionDispatcher.dispatch(new MessageAction(Severity.ERROR, "Can't create edge"));
            }
        }

        Rule finalRule = rule;
        final boolean withOpposite = "true".equals(operation.getArgs().get("withOpposite"));
        Command command = new ChangeCommand(modelState.getRules()) {
            Edge newEdge;
            Edge oppositeEdge;
            org.eclipse.glsp.server.emf.model.notation.Edge edgeNotation;
            org.eclipse.glsp.server.emf.model.notation.Edge oppositeEdgeNotation;

            @Override
            protected void doExecute() {
                newEdge = finalRule.createEdge(source, target, reference);
                if (withOpposite) {
                    oppositeEdge = finalRule.createEdge(target, source, reference.getEOpposite());
                }

                // Create notation for the edges
                edgeNotation = RuleNotationFactory.createNewEdge(newEdge);
                modelState.getNotationModel().getElements().add(edgeNotation);

                if (withOpposite && oppositeEdge != null) {
                    oppositeEdgeNotation = RuleNotationFactory.createNewEdge(oppositeEdge);
                    modelState.getNotationModel().getElements().add(oppositeEdgeNotation);
                }

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                finalRule.removeEdge(newEdge, true);
                if (withOpposite) {
                    finalRule.removeEdge(oppositeEdge, true);
                }

                // Remove notation for the edges
                modelState.getNotationModel().getElements().remove(edgeNotation);
                if (withOpposite && oppositeEdgeNotation != null) {
                    modelState.getNotationModel().getElements().remove(oppositeEdgeNotation);
                }

                handleRuleFileChange();
            }

            @Override
            public void redo() {
                doExecute();
            }

            @Override
            public String getLabel() {
                return "Add Rule Node Notation";
            }

            @Override
            public boolean canUndo() {
                return true;
            }
        };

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
        }
    }

    @Override
    public String getLabel() {
        return "Edge";
    }

}

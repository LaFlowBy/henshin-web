package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.model.Node;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.*;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.eclipse.glsp.server.utils.LayoutUtil;

import java.util.Optional;

public class CreateRuleNodeHandler extends EMFCreateOperationHandler<CreateNodeOperation> {

    @Inject
    protected RuleModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    public CreateRuleNodeHandler() {
        super(DefaultTypes.NODE);
    }

    @Override
    public Optional<Command> createCommand(final CreateNodeOperation operation) {
        if (operation == null || operation.getArgs() == null) {
            return Optional.empty();
        }

        String className = operation.getArgs().get("classType");
        if (className == null) {
            return Optional.empty();
        }

        EditingDomain editingDomain = modelState.getEditingDomain();
        Rule rule = modelState.getCurrentRule();
        EClass nodeType = (EClass) ((EPackage) modelState.getMetaModel().getContents().get(0))
                .getEClassifier(className);

        Diagram diagram = modelState.getNotationModel();
        GModelElement container = modelState.getIndex().get(operation.getContainerId()).orElseGet(modelState::getRoot);
        Optional<GPoint> absoluteLocation = operation.getLocation();
        Optional<GPoint> relativeLocation = absoluteLocation
                .map(location -> LayoutUtil.getRelativeLocation(location, container));
        Command command = new ChangeCommand(modelState.getNotationModel()) {
            Node newNode;
            Shape shape;

            @Override
            protected void doExecute() {
                newNode = rule.createNode(nodeType);
                shape = createShape(newNode.eResource().getURIFragment(newNode), relativeLocation);
                modelState.getNotationModel().getElements().add(shape);

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                rule.removeNode(newNode, true);

                modelState.getNotationModel().getElements().remove(shape);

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
        return "Node";
    }

    protected Shape createShape(final String elementId, final Optional<GPoint> relativeLocation) {
        Shape newNodeShape = NotationFactory.eINSTANCE.createShape();
        newNodeShape.setPosition(relativeLocation.orElse(GraphUtil.point(0, 0)));
        newNodeShape.setSize(GraphUtil.dimension(60, 25));
        SemanticElementReference reference = NotationFactory.eINSTANCE.createSemanticElementReference();
        reference.setElementId(elementId);
        newNodeShape.setSemanticElement(reference);
        return newNodeShape;
    }

}

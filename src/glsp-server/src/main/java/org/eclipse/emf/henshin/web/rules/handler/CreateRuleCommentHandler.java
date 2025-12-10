package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.edit.command.ChangeCommand;
import org.eclipse.emf.henshin.model.Annotation;
import org.eclipse.emf.henshin.model.HenshinFactory;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.emf.henshin.web.base.service.HenshinRuleSynchronizationService;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.*;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.eclipse.glsp.server.utils.LayoutUtil;

import java.util.Optional;

public class CreateRuleCommentHandler extends EMFCreateOperationHandler<CreateNodeOperation> {

    @Inject
    protected RuleModelState modelState;

    @Inject
    protected HenshinRuleSynchronizationService ruleSyncService;

    public CreateRuleCommentHandler() {
        super(HenshinTypes.COMMENT);
    }

    @Override
    public Optional<Command> createCommand(final CreateNodeOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        Rule rule = modelState.getCurrentRule();
        if (rule == null) {
            return Optional.empty();
        }

        GModelElement container = modelState.getIndex().get(operation.getContainerId()).orElseGet(modelState::getRoot);
        Optional<GPoint> absoluteLocation = operation.getLocation();
        Optional<GPoint> relativeLocation = absoluteLocation
                .map(location -> LayoutUtil.getRelativeLocation(location, container));

        Command command = new ChangeCommand(modelState.getNotationModel()) {
            Annotation comment;
            Shape shape;

            @Override
            protected void doExecute() {
                comment = HenshinFactory.eINSTANCE.createAnnotation();
                comment.setKey("comment");
                comment.setValue("New Comment");
                rule.getAnnotations().add(comment);

                shape = createShape(comment.eResource().getURIFragment(comment), relativeLocation);
                modelState.getNotationModel().getElements().add(shape);

                handleRuleFileChange();
            }

            @Override
            public void undo() {
                rule.getAnnotations().remove(comment);
                modelState.getNotationModel().getElements().remove(shape);
                handleRuleFileChange();
            }

            @Override
            public void redo() {
                doExecute();
            }

            @Override
            public String getLabel() {
                return "Add Comment";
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

    @Override
    public String getLabel() {
        return "Comment";
    }

    protected Shape createShape(final String elementId, final Optional<GPoint> relativeLocation) {
        Shape commentShape = NotationFactory.eINSTANCE.createShape();
        commentShape.setPosition(relativeLocation.orElse(GraphUtil.point(0, 0)));
        commentShape.setSize(GraphUtil.dimension(150, 80));
        SemanticElementReference reference = NotationFactory.eINSTANCE.createSemanticElementReference();
        reference.setElementId(elementId);
        commentShape.setSemanticElement(reference);
        return commentShape;
    }
}

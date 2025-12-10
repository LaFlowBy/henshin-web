package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.operations.ChangeBoundsOperation;
import org.eclipse.glsp.server.types.ElementAndBounds;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChangeBoundsOperationHandler extends EMFOperationHandler<ChangeBoundsOperation> {

    @Inject
    protected RuleModelState modelState;

    @Override
    public Optional<Command> createCommand(final ChangeBoundsOperation operation) {
        EditingDomain editingDomain = modelState.getEditingDomain();

        CompoundCommand compoundCommand = new CompoundCommand();
        for (ElementAndBounds element : operation.getNewBounds()) {
            Shape shape = (Shape) modelState.getIndex().getNotation(element.getElementId());
            List<Command> commands = updateShape(editingDomain, shape, element);
            for (Command command : commands) {
                compoundCommand.append(command);
            }
        }

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    protected List<Command> updateShape(final EditingDomain editingDomain, final Shape shape,
            final ElementAndBounds elementAndBounds) {
        List<Command> commands = new ArrayList<>();
        if (elementAndBounds.getNewPosition() != null) {
            Command setPosCommand = SetCommand.create(editingDomain, shape,
                    NotationPackage.Literals.SHAPE__POSITION, EcoreUtil.copy(elementAndBounds.getNewPosition()));
            commands.add(setPosCommand);
        }
        if (elementAndBounds.getNewSize() != null) {
            // Guard against missing notation mapping
            if (shape == null) {
                return commands;
            }
            // Only resize comments. We can find the corresponding GModelElement in the
            // index
            // and check whether it's a `HenshinTypes.COMMENT`.
            boolean allowSizeUpdate = false;
            if (shape.getSemanticElement() != null && shape.getSemanticElement().getElementId() != null) {
                String semanticElementId = shape.getSemanticElement().getElementId();
                var gElementOpt = modelState.getIndex().get(semanticElementId);
                if (gElementOpt.isPresent()) {
                    GModelElement gElem = gElementOpt.get();
                    // Allow automatic resizing for comment nodes as before, and
                    // additionally for rule attribute compartments and node shapes
                    // so the diagram can shrink again when text gets shorter.
                    String type = gElem.getType();
                    allowSizeUpdate = HenshinTypes.COMMENT.equals(type);
                }
            }

            if (allowSizeUpdate) {
                Command setSizeCommand = SetCommand.create(editingDomain, shape,
                        NotationPackage.Literals.SHAPE__SIZE, EcoreUtil.copy(elementAndBounds.getNewSize()));
                commands.add(setSizeCommand);
            }
        }

        return commands;
    }

    @Override
    public String getLabel() {
        return "Change Bounds";
    }
}

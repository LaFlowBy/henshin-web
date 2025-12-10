package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.emf.model.notation.Edge;
import org.eclipse.glsp.server.operations.ChangeRoutingPointsOperation;
import org.eclipse.glsp.server.types.ElementAndRoutingPoints;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ChangeRoutingPointsOperationHandler extends EMFOperationHandler<ChangeRoutingPointsOperation> {

    @Inject
    protected RuleModelState modelState;

    @Override
    public Optional<Command> createCommand(final ChangeRoutingPointsOperation operation) {
        if (operation == null || operation.getNewRoutingPoints() == null) {
            return Optional.empty();
        }

        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand();

        for (ElementAndRoutingPoints elementAndRoutingPoints : operation.getNewRoutingPoints()) {
            String elementId = elementAndRoutingPoints.getElementId();
            if (elementId == null) {
                continue;
            }

            // Find the notation element by ID
            NotationElement notationElement = modelState.getNotationModel().getElements().stream()
                    .filter(e -> Objects.equals(e.getSemanticElement().getElementId(), elementId))
                    .findFirst()
                    .orElse(null);

            if (notationElement instanceof Shape) {
                compoundCommand.append(updateShape(editingDomain, (Shape) notationElement, elementAndRoutingPoints));
            } else if (notationElement instanceof Edge) {
                compoundCommand.append(updateEdge(editingDomain, (Edge) notationElement, elementAndRoutingPoints));
            }
        }

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    protected CompoundCommand updateShape(final EditingDomain editingDomain, final Shape shape,
            final ElementAndRoutingPoints elementAndRoutingPoints) {
        CompoundCommand compoundCommand = new CompoundCommand();
        if (elementAndRoutingPoints.getNewRoutingPoints() != null
                && !elementAndRoutingPoints.getNewRoutingPoints().isEmpty()) {
            List<GPoint> routingPoints = elementAndRoutingPoints.getNewRoutingPoints();

            Command setPosCommand = SetCommand.create(editingDomain, shape,
                    NotationPackage.Literals.SHAPE__POSITION, EcoreUtil.copy(routingPoints.get(0)));
            compoundCommand.append(setPosCommand);

            Command setSizeCommand = SetCommand.create(editingDomain, shape,
                    NotationPackage.Literals.SHAPE__SIZE, EcoreUtil.copy(routingPoints.get(2)));
            compoundCommand.append(setSizeCommand);
        }
        return compoundCommand;
    }

    protected CompoundCommand updateEdge(final EditingDomain editingDomain, final Edge edge,
            final ElementAndRoutingPoints elementAndRoutingPoints) {
        CompoundCommand compoundCommand = new CompoundCommand();
        if (elementAndRoutingPoints.getNewRoutingPoints() != null) {
            List<GPoint> routingPoints = elementAndRoutingPoints.getNewRoutingPoints();

            // Create a copy of the routing points for the bend points
            List<GPoint> bendPoints = routingPoints.stream()
                    .map(EcoreUtil::copy)
                    .toList();

            Command setBendPointsCommand = SetCommand.create(editingDomain, edge,
                    NotationPackage.Literals.EDGE__BEND_POINTS, bendPoints);
            compoundCommand.append(setBendPointsCommand);
        }
        return compoundCommand;
    }

    @Override
    public String getLabel() {
        return "Change Routing Points";
    }
}
package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.operations.ChangeBoundsOperation;
import org.eclipse.glsp.server.operations.ChangeRoutingPointsOperation;
import org.eclipse.glsp.server.types.ElementAndBounds;
import org.eclipse.glsp.server.types.ElementAndRoutingPoints;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChangeRoutingPointsOperationHandler extends EMFOperationHandler<ChangeRoutingPointsOperation> {

    @Inject
    protected XMIModelState modelState;

    @Override
    public Optional<Command> createCommand(final ChangeRoutingPointsOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand();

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

    @Override
    public String getLabel() {
        return "Change Routing Points";
    }
}
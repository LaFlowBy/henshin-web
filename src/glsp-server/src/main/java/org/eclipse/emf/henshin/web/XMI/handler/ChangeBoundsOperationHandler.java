package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.graph.GPoint;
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
    protected XMIModelState modelState;

    @Override
    public Optional<Command> createCommand(final ChangeBoundsOperation operation) {
        if (operation == null) {
            return Optional.empty();
        }

        EditingDomain editingDomain = modelState.getEditingDomain();

        CompoundCommand compoundCommand = new CompoundCommand();
        for (ElementAndBounds element : operation.getNewBounds()) {
            Shape shape = NotationAdapter.getOrAssignNotation(element.getElementId());
            if (shape != null) {
                List<Command> commands = updateShape(editingDomain, shape, element);
                for (Command command : commands) {
                    compoundCommand.append(command);
                }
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
            Command setSizeCommand = SetCommand.create(editingDomain, shape,
                    NotationPackage.Literals.SHAPE__SIZE, EcoreUtil.copy(elementAndBounds.getNewSize()));
            commands.add(setSizeCommand);
        }
        return commands;
    }

    @Override
    public String getLabel() {
        return "Change Bounds";
    }
}

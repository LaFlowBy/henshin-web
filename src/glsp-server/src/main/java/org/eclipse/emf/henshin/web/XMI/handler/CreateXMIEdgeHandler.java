package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreEList;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.server.actions.*;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.operations.CreateEdgeOperation;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.eclipse.glsp.server.operations.CreateOperationHandler;
import org.eclipse.glsp.server.operations.Operation;
import org.eclipse.glsp.server.types.Severity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class CreateXMIEdgeHandler extends EMFCreateOperationHandler<CreateEdgeOperation> {

    @Inject
    protected XMIModelState modelState;

    @Inject
    protected ActionDispatcher actionDispatcher;

    public CreateXMIEdgeHandler() {
        super(DefaultTypes.EDGE);
    }

    @Override
    public Optional<Command> createCommand(CreateEdgeOperation operation) {
        EObject sourceNode = UUIDAdapter.getEObjectById(operation.getSourceElementId());
        EObject targetNode = UUIDAdapter.getEObjectById(operation.getTargetElementId());
        String edgeType = operation.getArgs().get("edgeType");
        EReference reference;
        if (edgeType.equals("auto")) {
            reference = sourceNode.eClass().getEAllReferences().stream()
                    .filter(ref -> ref.getEReferenceType().isInstance(targetNode))
                    .findFirst()
                    .orElse(null);
        } else {
            reference = sourceNode.eClass().getEAllReferences().stream()
                    .filter(ref -> ref.getEReferenceType().isInstance(targetNode) && ref.getName().equals(edgeType))
                    .findFirst()
                    .orElse(null);
        }

        if (reference == null) {
            if (edgeType.equals("auto")) {
                actionDispatcher.dispatch(new MessageAction(Severity.WARNING, "No compatible reference found between "
                        + sourceNode.eClass().getName() + " and " + targetNode.eClass().getName() + "."));
            } else {
                actionDispatcher.dispatch(
                        new MessageAction(Severity.ERROR, "Reference '" + edgeType + "' does not exist between "
                                + sourceNode.eClass().getName() + " and " + targetNode.eClass().getName() + "."));
            }
            return Optional.empty();
        }

        var object = sourceNode.eGet(reference);
        if (object != null) {
            if (object instanceof DynamicEObjectImpl eObject) {
                if (UUIDAdapter.getOrAssignId(eObject).equals(operation.getTargetElementId())) {
                    actionDispatcher.dispatch(new MessageAction(Severity.WARNING,
                            "Reference '" + reference.getName() + "' already exists between these nodes."));
                    return Optional.empty();
                }
            }
        }

        EditingDomain editingDomain = modelState.getEditingDomain();
        Command command;
        if (reference.isMany()) {
            command = AddCommand.create(editingDomain, sourceNode, reference, targetNode);
        } else {
            command = SetCommand.create(editingDomain, sourceNode, reference, targetNode);
        }

        return Optional.of(command);
    }

    @Override
    public String getLabel() {
        return "Edge";
    }

}

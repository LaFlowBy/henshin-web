package org.eclipse.emf.henshin.web.XMI.handler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.ReferenceInstance;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.operations.DeleteOperation;

import com.google.inject.Inject;

public class DeleteXMINodeHandler extends EMFOperationHandler<DeleteOperation> {

    @Inject
    protected XMIModelState modelState;

    @Override
    public Optional<Command> createCommand(final DeleteOperation operation) {
        List<String> elementIds = operation.getElementIds();
        if (elementIds == null || elementIds.size() == 0) {
            return Optional.empty();
        }

        List<Command> commands = createDeleteCommands(elementIds);
        return commands.isEmpty() ? Optional.empty() : Optional.of(new CompoundCommand(commands));
    }

    private List<Command> createDeleteCommands(final List<String> elementIds) {
        List<Command> commands = new ArrayList<>();
        EditingDomain editingDomain = modelState.getEditingDomain();
        for (String elementId : elementIds) {
            EObject semanticElement = UUIDAdapter.getEObjectById(elementId);
            if (semanticElement != null) {
                NotationElement notationElement = NotationAdapter
                        .getOrAssignNotation((DynamicEObjectImpl) semanticElement);

                commands.add(RemoveCommand.create(editingDomain, semanticElement.eContainer(),
                        semanticElement.eContainingFeature(), semanticElement));

                Collection<EStructuralFeature.Setting> usages = EcoreUtil.UsageCrossReferencer.find(semanticElement,
                        semanticElement.eResource());
                for (EStructuralFeature.Setting setting : usages) {
                    EObject owner = setting.getEObject();
                    EStructuralFeature feature = setting.getEStructuralFeature();

                    if (feature.isMany()) {
                        commands.add(RemoveCommand.create(editingDomain, owner, feature, semanticElement));
                    } else {
                        commands.add(SetCommand.create(editingDomain, owner, feature, null));
                    }
                }

                commands.add(RemoveCommand.create(editingDomain, notationElement.eContainer(),
                        notationElement.eContainingFeature(), notationElement));
                UUIDAdapter.removeIndex(elementId);
                NotationAdapter.removeNotationIndex(elementId);

                return commands;
            }
            ReferenceInstance referenceInstance = UUIDAdapter.getReferenceInstanceById(elementId);
            if (referenceInstance != null) {
                DynamicEObjectImpl source = (DynamicEObjectImpl) UUIDAdapter
                        .getEObjectById(referenceInstance.sourceId());

                if (referenceInstance.reference().isMany()) {
                    DynamicEObjectImpl target = (DynamicEObjectImpl) UUIDAdapter
                            .getEObjectById(referenceInstance.targetId());
                    commands.add(RemoveCommand.create(editingDomain, source, referenceInstance.reference(), target));
                } else {
                    commands.add(SetCommand.create(editingDomain, source, referenceInstance.reference(), null));
                }
                UUIDAdapter.removeEdgeIndex(elementId);
            }
        }
        return commands;
    }

}

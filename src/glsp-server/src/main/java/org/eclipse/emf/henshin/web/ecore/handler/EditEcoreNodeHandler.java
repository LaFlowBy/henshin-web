package org.eclipse.emf.henshin.web.ecore.handler;

import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.features.directediting.ApplyLabelEditOperation;

import com.google.inject.Inject;

public class EditEcoreNodeHandler extends EMFOperationHandler<ApplyLabelEditOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Inject
    protected InstanceModelNotationService notationService;

    @Override
    public Optional<Command> createCommand(ApplyLabelEditOperation operation) {
        String labelId = operation.getLabelId();
        String newValue = operation.getText();

        Optional<EObject> elementToEdit = modelState.getIndex()
                .getSemantic(labelId.substring(0, labelId.lastIndexOf("_header_label")));

        if (elementToEdit.isPresent() && elementToEdit.get() instanceof ENamedElement) {
            ENamedElement namedElement = (ENamedElement) elementToEdit.get();
            String oldName = namedElement.getName();
            return createRenameCommand(namedElement, newValue, oldName);
        }

        return Optional.empty();
    }

    private Optional<Command> createRenameCommand(ENamedElement element, String newName, String oldName) {
        EditingDomain editingDomain = modelState.getEditingDomain();

        if (newName == null || newName.trim().isEmpty()) {
            return Optional.empty();
        }

        String validName = newName.trim();

        Command renameCommand = SetCommand.create(editingDomain, element,
                EcorePackage.Literals.ENAMED_ELEMENT__NAME, validName);

        CompoundCommand compoundCommand = new CompoundCommand();
        compoundCommand.append(renameCommand);

        Optional<NotationElement> notation = modelState.getIndex().getNotation(oldName);

        if (notation.isPresent() && notation.get() instanceof Shape shape) {
            Command shapeCommand = SetCommand.create(editingDomain, shape.getSemanticElement(),
                    NotationPackage.Literals.SEMANTIC_ELEMENT_REFERENCE__ELEMENT_ID,
                    validName);
            compoundCommand.append(shapeCommand);

            modelState.getIndex().updateNotation(oldName, validName);

            notationService.markMetamodelChanged();
        } else {
            throw new IllegalArgumentException("No notation element found for the EClass");
        }

        return Optional.of(compoundCommand);
    }
}

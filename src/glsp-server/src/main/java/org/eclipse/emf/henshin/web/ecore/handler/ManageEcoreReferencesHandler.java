package org.eclipse.emf.henshin.web.ecore.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreReferencesOperation;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.Optional;

/**
 * Handler for managing references in Ecore classes.
 * This handler processes operations to create, update, and delete references
 * for EClass elements, including support for multiplicity and bidirectional
 * references.
 */
public class ManageEcoreReferencesHandler extends EMFOperationHandler<ManageEcoreReferencesOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Inject
    protected InstanceModelNotationService notationService;

    @Inject
    protected ActionDispatcher actionDispatcher;

    @Override
    public Optional<Command> createCommand(ManageEcoreReferencesOperation operation) {
        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand("Manage Ecore References");

        processReference(operation.getReference(), editingDomain, compoundCommand);

        notationService.markMetamodelChanged();

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    /**
     * Processes a single reference DTO by creating or updating the reference.
     */
    private void processReference(ManageEcoreReferencesOperation.EcoreReferenceDto reference,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        Optional<EObject> ref = modelState.getIndex().getSemantic(reference.getReferenceId());

        if (ref.isPresent() && ref.get() instanceof EReference eReference) {
            updateExistingReference(eReference, reference, editingDomain, compoundCommand);
        }
    }

    /**
     * Updates an existing EReference with new values from the DTO.
     */
    private void updateExistingReference(EReference reference, ManageEcoreReferencesOperation.EcoreReferenceDto dto,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        if (!reference.getName().equals(dto.getName())) {
            Command setNameCommand = SetCommand.create(editingDomain, reference,
                    EcorePackage.Literals.ENAMED_ELEMENT__NAME, dto.getName());
            compoundCommand.append(setNameCommand);

            notationService.markMetamodelChanged();
        }

        if (reference.isContainment() != dto.isContainment()) {
            Command setContainmentCommand = SetCommand.create(editingDomain, reference,
                    EcorePackage.Literals.EREFERENCE__CONTAINMENT, dto.isContainment());
            compoundCommand.append(setContainmentCommand);
        }

        if (reference.getLowerBound() != dto.getLowerBound()) {
            Command setLowerBoundCommand = SetCommand.create(editingDomain, reference,
                    EcorePackage.Literals.ETYPED_ELEMENT__LOWER_BOUND, dto.getLowerBound());
            compoundCommand.append(setLowerBoundCommand);
        }

        if (reference.getUpperBound() != dto.getUpperBound()) {
            Command setUpperBoundCommand = SetCommand.create(editingDomain, reference,
                    EcorePackage.Literals.ETYPED_ELEMENT__UPPER_BOUND, dto.getUpperBound());
            compoundCommand.append(setUpperBoundCommand);
        }

        String newOppositeName = dto.getOppositeName();
        EReference currentOpposite = reference.getEOpposite();

        if (newOppositeName != null && !newOppositeName.isBlank()) {
            if (currentOpposite == null) {
                EClass targetType = (EClass) reference.getEType();
                EReference newOpposite = EcoreFactory.eINSTANCE.createEReference();
                newOpposite.setName(newOppositeName);
                newOpposite.setEType(reference.getEContainingClass());
                newOpposite.setContainment(dto.isOppositeIsContainment());
                newOpposite.setLowerBound(dto.getOppositeLowerBound());
                newOpposite.setUpperBound(dto.getOppositeUpperBound());
                newOpposite.setEOpposite(reference);
                reference.setEOpposite(newOpposite);

                Command addOppositeCommand = AddCommand.create(
                        editingDomain,
                        targetType,
                        EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES,
                        newOpposite);
                compoundCommand.append(addOppositeCommand);

                Command setEOppositeCommand = SetCommand.create(
                        editingDomain,
                        reference,
                        EcorePackage.Literals.EREFERENCE__EOPPOSITE,
                        newOpposite);
                compoundCommand.append(setEOppositeCommand);
            } else {
                if (!currentOpposite.getName().equals(newOppositeName)) {
                    Command setOppositeNameCommand = SetCommand.create(
                            editingDomain,
                            currentOpposite,
                            EcorePackage.Literals.ENAMED_ELEMENT__NAME,
                            newOppositeName);
                    compoundCommand.append(setOppositeNameCommand);
                }

                if (currentOpposite.isContainment() != dto.isOppositeIsContainment()) {
                    Command setOppositeContainmentCommand = SetCommand.create(
                            editingDomain,
                            currentOpposite,
                            EcorePackage.Literals.EREFERENCE__CONTAINMENT,
                            dto.isOppositeIsContainment());
                    compoundCommand.append(setOppositeContainmentCommand);
                }

                if (currentOpposite.getLowerBound() != dto.getOppositeLowerBound()) {
                    Command setOppositeLowerBoundCommand = SetCommand.create(
                            editingDomain,
                            currentOpposite,
                            EcorePackage.Literals.ETYPED_ELEMENT__LOWER_BOUND,
                            dto.getOppositeLowerBound());
                    compoundCommand.append(setOppositeLowerBoundCommand);
                }

                if (currentOpposite.getUpperBound() != dto.getOppositeUpperBound()) {
                    Command setOppositeUpperBoundCommand = SetCommand.create(
                            editingDomain,
                            currentOpposite,
                            EcorePackage.Literals.ETYPED_ELEMENT__UPPER_BOUND,
                            dto.getOppositeUpperBound());
                    compoundCommand.append(setOppositeUpperBoundCommand);
                }
            }
        } else if (currentOpposite != null) {
            EClass targetType = (EClass) currentOpposite.getEContainingClass();

            Command unsetEOppositeCommand = SetCommand.create(
                    editingDomain,
                    reference,
                    EcorePackage.Literals.EREFERENCE__EOPPOSITE,
                    null);
            compoundCommand.append(unsetEOppositeCommand);

            Command unsetOppositeEOppositeCommand = SetCommand.create(
                    editingDomain,
                    currentOpposite,
                    EcorePackage.Literals.EREFERENCE__EOPPOSITE,
                    null);
            compoundCommand.append(unsetOppositeEOppositeCommand);

            Command removeOppositeCommand = RemoveCommand.create(
                    editingDomain,
                    targetType,
                    EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES,
                    currentOpposite);
            compoundCommand.append(removeOppositeCommand);
        }

    }

    @Override
    public String getLabel() {
        return "Manage Ecore References";
    }
}

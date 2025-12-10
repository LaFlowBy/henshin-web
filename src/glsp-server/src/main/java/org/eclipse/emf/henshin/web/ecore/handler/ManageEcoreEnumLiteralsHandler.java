package org.eclipse.emf.henshin.web.ecore.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreEnumLiteralsOperation;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handler for managing enum literals in Ecore enums.
 * This handler processes operations to create, update, and delete enum literals
 * for EEnum elements.
 */
public class ManageEcoreEnumLiteralsHandler extends EMFOperationHandler<ManageEcoreEnumLiteralsOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Override
    public Optional<Command> createCommand(ManageEcoreEnumLiteralsOperation operation) {
        String nodeId = operation.getNodeId();
        List<ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto> newLiterals = operation.getLiterals();

        Optional<EObject> element = modelState.getIndex().getSemantic(nodeId);
        if (element.isEmpty() || !(element.get() instanceof EEnum)) {
            return Optional.empty();
        }

        EEnum eEnum = (EEnum) element.get();
        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand("Manage Ecore Enum Literals");

        replaceAllEnumLiterals(eEnum, newLiterals, editingDomain, compoundCommand);

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    /**
     * Replaces all enum literals in the EEnum with the new literals from the
     * operation.
     * This is simpler and more reliable than trying to match and update existing
     * literals.
     */
    private void replaceAllEnumLiterals(EEnum eEnum,
            List<ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto> newLiterals,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        if (!eEnum.getELiterals().isEmpty()) {
            Command removeAllCommand = RemoveCommand.create(editingDomain, eEnum,
                    EcorePackage.Literals.EENUM__ELITERALS, new ArrayList<>(eEnum.getELiterals()));
            compoundCommand.append(removeAllCommand);
        }

        for (ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto dto : newLiterals) {
            createNewEnumLiteral(eEnum, dto, editingDomain, compoundCommand);
        }
    }

    /**
     * Creates a new EEnumLiteral based on the DTO and adds it to the EEnum.
     */
    private void createNewEnumLiteral(EEnum eEnum, ManageEcoreEnumLiteralsOperation.EcoreEnumLiteralDto dto,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        EEnumLiteral newLiteral = EcoreFactory.eINSTANCE.createEEnumLiteral();

        newLiteral.setName(dto.getName());

        String literalValue = dto.getLiteral();
        if (literalValue == null || literalValue.trim().isEmpty()) {
            literalValue = dto.getName();
        }
        newLiteral.setLiteral(literalValue);

        newLiteral.setValue(dto.getValue());

        Command addCommand = AddCommand.create(editingDomain, eEnum,
                EcorePackage.Literals.EENUM__ELITERALS, newLiteral);
        compoundCommand.append(addCommand);
    }

    @Override
    public String getLabel() {
        return "Manage Ecore Enum Literals";
    }
}

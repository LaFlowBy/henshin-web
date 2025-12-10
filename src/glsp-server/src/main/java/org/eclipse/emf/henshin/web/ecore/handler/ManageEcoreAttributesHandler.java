package org.eclipse.emf.henshin.web.ecore.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreAttributesOperation;
import org.eclipse.emf.henshin.web.ecore.actions.CloseXmiFilesAction;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.emf.henshin.web.ecore.service.InstanceModelNotationService;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handler for managing attributes in Ecore classes.
 * This handler processes operations to create, update, and delete attributes
 * for EClass elements.
 */
public class ManageEcoreAttributesHandler extends EMFOperationHandler<ManageEcoreAttributesOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Inject
    protected InstanceModelNotationService notationService;

    @Inject
    protected ActionDispatcher actionDispatcher;

    @Override
    public Optional<Command> createCommand(ManageEcoreAttributesOperation operation) {
        String nodeId = operation.getNodeId();
        List<ManageEcoreAttributesOperation.EcoreAttributeDto> newAttributes = operation.getAttributes();

        Optional<EObject> element = modelState.getIndex().getSemantic(nodeId);
        if (element.isEmpty() || !(element.get() instanceof EClass)) {
            return Optional.empty();
        }

        EClass eClass = (EClass) element.get();
        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand("Manage Ecore Attributes");

        List<EAttribute> currentAttributes = new ArrayList<>(eClass.getEAttributes());

        updateAttributes(eClass, currentAttributes, newAttributes, editingDomain, compoundCommand);

        if (!compoundCommand.getCommandList().isEmpty()) {
            notationService.markMetamodelChanged();
        }

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    /**
     * Updates the attributes of an EClass based on the provided attribute DTOs.
     * This method will create, update, or delete attributes as needed.
     */
    private void updateAttributes(EClass eClass, List<EAttribute> currentAttributes,
            List<ManageEcoreAttributesOperation.EcoreAttributeDto> newAttributes,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        for (EAttribute currentAttr : currentAttributes) {
            boolean shouldKeep = newAttributes.stream()
                    .anyMatch(dto -> dto.getName().equals(currentAttr.getName()));
            if (!shouldKeep) {
                Command removeCommand = RemoveCommand.create(editingDomain, eClass,
                        EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, currentAttr);
                compoundCommand.append(removeCommand);
            }
        }

        for (ManageEcoreAttributesOperation.EcoreAttributeDto dto : newAttributes) {
            EAttribute existingAttr = currentAttributes.stream()
                    .filter(attr -> attr.getName().equals(dto.getName()))
                    .findFirst()
                    .orElse(null);

            if (existingAttr != null) {
                updateExistingAttribute(existingAttr, dto, editingDomain, compoundCommand);
            } else {
                createNewAttribute(eClass, dto, editingDomain, compoundCommand);
            }
        }
    }

    /**
     * Updates an existing EAttribute with new values from the DTO.
     */
    private void updateExistingAttribute(EAttribute attribute, ManageEcoreAttributesOperation.EcoreAttributeDto dto,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        if (!attribute.getName().equals(dto.getName())) {
            Command setNameCommand = SetCommand.create(editingDomain, attribute,
                    EcorePackage.Literals.ENAMED_ELEMENT__NAME, dto.getName());
            compoundCommand.append(setNameCommand);
        }

        EDataType newType = getEDataType(dto.getType());
        if (newType != null && !attribute.getEType().equals(newType)) {
            Command setTypeCommand = SetCommand.create(editingDomain, attribute,
                    EcorePackage.Literals.ETYPED_ELEMENT__ETYPE, newType);
            compoundCommand.append(setTypeCommand);
        }

        if (attribute.isMany() != dto.isMany()) {
            int upperBound = dto.isMany() ? -1 : 1;
            Command setUpperBoundCommand = SetCommand.create(editingDomain, attribute,
                    EcorePackage.Literals.ETYPED_ELEMENT__UPPER_BOUND, upperBound);
            compoundCommand.append(setUpperBoundCommand);
        }

        if (attribute.isRequired() != dto.isRequired()) {
            int lowerBound = dto.isRequired() ? 1 : 0;
            Command setLowerBoundCommand = SetCommand.create(editingDomain, attribute,
                    EcorePackage.Literals.ETYPED_ELEMENT__LOWER_BOUND, lowerBound);
            compoundCommand.append(setLowerBoundCommand);
        }

    }

    /**
     * Creates a new EAttribute based on the DTO and adds it to the EClass.
     */
    private void createNewAttribute(EClass eClass, ManageEcoreAttributesOperation.EcoreAttributeDto dto,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        EAttribute newAttribute = EcoreFactory.eINSTANCE.createEAttribute();

        newAttribute.setName(dto.getName());

        EDataType type = getEDataType(dto.getType());
        if (type != null) {
            newAttribute.setEType(type);
        }

        newAttribute.setUpperBound(dto.isMany() ? -1 : 1);
        newAttribute.setLowerBound(dto.isRequired() ? 1 : 0);

        Command addCommand = AddCommand.create(editingDomain, eClass,
                EcorePackage.Literals.ECLASS__ESTRUCTURAL_FEATURES, newAttribute);
        compoundCommand.append(addCommand);
    }

    /**
     * Maps a string type name to the corresponding EDataType.
     * First checks for user-created EDataTypes and EEnums in the current package,
     * then falls back to built-in ECore types.
     */
    private EDataType getEDataType(String typeName) {
        if (typeName == null || typeName.trim().isEmpty()) {
            return EcorePackage.Literals.ESTRING; // Default to String
        }

        if (modelState.getMetaModel() != null) {
            EPackage ePackage = (EPackage) modelState.getMetaModel().getContents().get(0);
            for (EClassifier classifier : ePackage.getEClassifiers()) {
                if (classifier instanceof EDataType && classifier.getName().equals(typeName)) {
                    return (EDataType) classifier;
                }
            }
        }

        switch (typeName.toLowerCase()) {
            case "string":
            case "estring":
                return EcorePackage.Literals.ESTRING;
            case "int":
            case "integer":
            case "eint":
                return EcorePackage.Literals.EINT;
            case "boolean":
            case "eboolean":
                return EcorePackage.Literals.EBOOLEAN;
            case "double":
            case "edouble":
                return EcorePackage.Literals.EDOUBLE;
            case "float":
            case "efloat":
                return EcorePackage.Literals.EFLOAT;
            case "long":
            case "elong":
                return EcorePackage.Literals.ELONG;
            case "short":
            case "eshort":
                return EcorePackage.Literals.ESHORT;
            case "byte":
            case "ebyte":
                return EcorePackage.Literals.EBYTE;
            case "char":
            case "echar":
                return EcorePackage.Literals.ECHAR;
            case "date":
            case "edate":
                return EcorePackage.Literals.EDATE;
            default:
                return EcorePackage.Literals.ESTRING;
        }
    }

    @Override
    public String getLabel() {
        return "Manage Ecore Attributes";
    }
}
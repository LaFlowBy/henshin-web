package org.eclipse.emf.henshin.web.ecore.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.command.RemoveCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreOperationsOperation;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.server.emf.EMFOperationHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handler for managing operations in Ecore classes.
 * This handler processes operations to create, update, and delete operations
 * for EClass elements.
 */
public class ManageEcoreOperationsHandler extends EMFOperationHandler<ManageEcoreOperationsOperation> {

    @Inject
    protected EcoreModelState modelState;

    @Override
    public Optional<Command> createCommand(ManageEcoreOperationsOperation operation) {
        String nodeId = operation.getNodeId();
        List<ManageEcoreOperationsOperation.EcoreOperationDto> newOperations = operation.getOperations();

        Optional<EObject> element = modelState.getIndex().getSemantic(nodeId);
        if (element.isEmpty() || !(element.get() instanceof EClass)) {
            return Optional.empty();
        }

        EClass eClass = (EClass) element.get();
        EditingDomain editingDomain = modelState.getEditingDomain();
        CompoundCommand compoundCommand = new CompoundCommand("Manage Ecore Operations");

        replaceAllOperations(eClass, newOperations, editingDomain, compoundCommand);

        return compoundCommand.getCommandList().isEmpty() ? Optional.empty() : Optional.of(compoundCommand);
    }

    /**
     * Completely replaces all operations in the EClass with new ones from the
     * operation DTOs. This is simpler and more reliable than trying to match and
     * update existing operations.
     */
    private void replaceAllOperations(EClass eClass,
            List<ManageEcoreOperationsOperation.EcoreOperationDto> newOperations,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        if (!eClass.getEOperations().isEmpty()) {
            Command removeAllCommand = RemoveCommand.create(editingDomain, eClass,
                    EcorePackage.Literals.ECLASS__EOPERATIONS, new ArrayList<>(eClass.getEOperations()));
            compoundCommand.append(removeAllCommand);
        }

        for (ManageEcoreOperationsOperation.EcoreOperationDto dto : newOperations) {
            createNewOperation(eClass, dto, editingDomain, compoundCommand);
        }
    }

    /**
     * Creates a new EOperation based on the DTO and adds it to the EClass.
     */
    private void createNewOperation(EClass eClass, ManageEcoreOperationsOperation.EcoreOperationDto dto,
            EditingDomain editingDomain, CompoundCommand compoundCommand) {

        EOperation newOperation = EcoreFactory.eINSTANCE.createEOperation();

        newOperation.setName(dto.getName());

        EClassifier returnType = getEClassifier(dto.getReturnType());
        if (returnType != null) {
            newOperation.setEType(returnType);
        }

        newOperation.setUpperBound(dto.isReturnMany() ? -1 : 1);


        if (dto.getParameters() != null) {
            for (ManageEcoreOperationsOperation.EcoreParameterDto paramDto : dto.getParameters()) {
                EParameter parameter = createParameter(paramDto);
                newOperation.getEParameters().add(parameter);
            }
        }

        Command addCommand = AddCommand.create(editingDomain, eClass,
                EcorePackage.Literals.ECLASS__EOPERATIONS, newOperation);
        compoundCommand.append(addCommand);
    }

    /**
     * Creates a new EParameter from a parameter DTO.
     */
    private EParameter createParameter(ManageEcoreOperationsOperation.EcoreParameterDto paramDto) {
        EParameter parameter = EcoreFactory.eINSTANCE.createEParameter();
        parameter.setName(paramDto.getName());

        EClassifier paramType = getEClassifier(paramDto.getType());
        if (paramType != null) {
            parameter.setEType(paramType);
        }

        parameter.setUpperBound(paramDto.isMany() ? -1 : 1);

        return parameter;
    }

    /**
     * Maps a string type name to the corresponding EClassifier (EDataType or
     * EClass).
     */
    private EClassifier getEClassifier(String typeName) {
        if (typeName == null || typeName.trim().isEmpty()) {
            return null;
        }

        if ("void".equalsIgnoreCase(typeName)) {
            return null;
        }

        EDataType dataType = getEDataType(typeName);
        if (dataType != null) {
            return dataType;
        }

        if (modelState.getMetaModel() != null) {
            EPackage ePackage = (EPackage) modelState.getMetaModel().getContents().get(0);
            for (EClassifier classifier : ePackage.getEClassifiers()) {
                if (classifier.getName().equals(typeName)) {
                    return classifier;
                }
            }
        }

        return EcorePackage.Literals.ESTRING;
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
            case "void":
                return null;
            default:
                return null;
        }
    }

    @Override
    public String getLabel() {
        return "Manage Ecore Operations";
    }
}

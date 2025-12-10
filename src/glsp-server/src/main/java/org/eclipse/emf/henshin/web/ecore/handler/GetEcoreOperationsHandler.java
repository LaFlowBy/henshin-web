package org.eclipse.emf.henshin.web.ecore.handler;

import com.google.inject.Inject;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EOperation;
import org.eclipse.emf.ecore.EParameter;
import org.eclipse.emf.henshin.web.ecore.actions.GetEcoreOperationsAction;
import org.eclipse.emf.henshin.web.ecore.actions.GetEcoreOperationsResponseAction;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreOperationsOperation;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handler for retrieving operation information from Ecore classes.
 * This handler processes requests to get the current operations of an EClass.
 */
public class GetEcoreOperationsHandler extends AbstractActionHandler<GetEcoreOperationsAction> {

    @Inject
    protected EcoreModelState modelState;

    @Override
    protected List<Action> executeAction(GetEcoreOperationsAction action) {
        if (action == null) {
            return List.of();
        }

        String nodeId = action.getNodeId();

        if (nodeId == null) {
            return List.of(new GetEcoreOperationsResponseAction(nodeId, new ArrayList<>()));
        }

        Optional<EObject> element = modelState.getIndex().getSemantic(nodeId);
        if (element == null || element.isEmpty() || !(element.get() instanceof EClass)) {
            return List.of(new GetEcoreOperationsResponseAction(nodeId, new ArrayList<>()));
        }

        EClass eClass = (EClass) element.get();
        List<ManageEcoreOperationsOperation.EcoreOperationDto> operations = new ArrayList<>();

        for (EOperation eOperation : eClass.getEOperations()) {
            List<ManageEcoreOperationsOperation.EcoreParameterDto> parameters = new ArrayList<>();

            if (eOperation.getEParameters() != null) {
                for (EParameter eParam : eOperation.getEParameters()) {
                    ManageEcoreOperationsOperation.EcoreParameterDto paramDto = new ManageEcoreOperationsOperation.EcoreParameterDto(
                            eParam.getName(),
                            eParam.getEType() != null ? eParam.getEType().getName() : "String",
                            eParam.isMany());
                    parameters.add(paramDto);
                }
            }

            ManageEcoreOperationsOperation.EcoreOperationDto dto = new ManageEcoreOperationsOperation.EcoreOperationDto(
                    eOperation.getName(),
                    eOperation.getEType() != null ? eOperation.getEType().getName() : "void",
                    eOperation.isMany(),
                    parameters,
                    false,
                    "public"
            );
            operations.add(dto);
        }

        return List.of(new GetEcoreOperationsResponseAction(nodeId, operations));
    }
}

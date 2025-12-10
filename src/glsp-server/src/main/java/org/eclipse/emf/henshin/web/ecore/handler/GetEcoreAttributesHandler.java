package org.eclipse.emf.henshin.web.ecore.handler;

import com.google.inject.Inject;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.henshin.web.ecore.actions.GetEcoreAttributesAction;
import org.eclipse.emf.henshin.web.ecore.actions.GetEcoreAttributesResponseAction;
import org.eclipse.emf.henshin.web.ecore.actions.ManageEcoreAttributesOperation;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handler for retrieving attribute information from Ecore classes.
 * This handler processes requests to get the current attributes of an EClass.
 */
public class GetEcoreAttributesHandler extends AbstractActionHandler<GetEcoreAttributesAction> {

    @Inject
    protected EcoreModelState modelState;

    @Override
    protected List<Action> executeAction(GetEcoreAttributesAction action) {
        if (action == null) {
            return List.of();
        }

        String nodeId = action.getNodeId();

        if (nodeId == null) {
            return List.of(new GetEcoreAttributesResponseAction(nodeId, new ArrayList<>()));
        }

        Optional<EObject> element = modelState.getIndex().getSemantic(nodeId);
        if (element == null || element.isEmpty() || !(element.get() instanceof EClass)) {
            return List.of(new GetEcoreAttributesResponseAction(nodeId, new ArrayList<>()));
        }

        EClass eClass = (EClass) element.get();
        List<ManageEcoreAttributesOperation.EcoreAttributeDto> attributes = new ArrayList<>();

        for (EAttribute eAttribute : eClass.getEAttributes()) {
            ManageEcoreAttributesOperation.EcoreAttributeDto dto = new ManageEcoreAttributesOperation.EcoreAttributeDto(
                    eAttribute.getName(),
                    eAttribute.getEType() != null ? eAttribute.getEType().getName() : "String",
                    eAttribute.isMany(),
                    eAttribute.isRequired());
            attributes.add(dto);
        }

        return List.of(new GetEcoreAttributesResponseAction(nodeId, attributes));
    }
}

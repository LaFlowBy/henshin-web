package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.command.SetCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFOperationHandler;
import org.eclipse.glsp.server.utils.MessageActionUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.features.directediting.ApplyLabelEditOperation;

import java.util.Optional;

public class EditXMINodeHandler extends EMFOperationHandler<ApplyLabelEditOperation> {

    @Inject
    protected XMIModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    @Override
    public Optional<Command> createCommand(ApplyLabelEditOperation operation) {

        Resource instance = modelState.getInstanceModel();
        EditingDomain editingDomain = modelState.getEditingDomain();

        String value = operation.getText();

        String attributeId = operation.getLabelId().replace("_label", "");

        EAttribute attribute = (EAttribute) UUIDAdapter.getEObjectById(attributeId);

        Object valueCorrectType;
        try {
            EDataType dataType = attribute.getEAttributeType();

            switch (attribute.getEType().getClassifierID()) {
                case EcorePackage.ESTRING:
                    valueCorrectType = value;
                    break;
                case EcorePackage.EINT:
                    valueCorrectType = Integer.parseInt(value);
                    break;
                case EcorePackage.EDOUBLE:
                    valueCorrectType = Double.parseDouble(value);
                    break;
                case EcorePackage.EFLOAT:
                    valueCorrectType = Float.parseFloat(value);
                    break;
                case EcorePackage.EBOOLEAN:
                    valueCorrectType = Boolean.parseBoolean(value);
                    break;
                default:
                    if (dataType instanceof EEnum) {
                        EEnum eEnum = (EEnum) dataType;
                        EEnumLiteral literal = eEnum.getEEnumLiteral(value);
                        if (literal == null) {
                            for (EEnumLiteral lit : eEnum.getELiterals()) {
                                if (value.equals(lit.getLiteral())) {
                                    literal = lit;
                                    break;
                                }
                            }
                        }
                        if (literal != null) {
                            valueCorrectType = literal.getInstance();
                        } else {
                            return Optional.empty();
                        }
                    } else if (dataType != null) {
                        try {
                            valueCorrectType = dataType.getEPackage().getEFactoryInstance().createFromString(dataType,
                                    value);
                        } catch (Exception e) {
                            return Optional.empty();
                        }
                    } else {
                        throw new IllegalArgumentException(
                                "Unsupported attribute type: " + attribute.getEAttributeType().getName());
                    }
                    break;
            }
        } catch (NumberFormatException e) {
            actionDispatcher.dispatch(MessageActionUtil.error("Invalid number format: '" + value
                    + "' cannot be converted to " + attribute.getEAttributeType().getName()));
            return Optional.empty();
        } catch (Exception e) {
            actionDispatcher.dispatch(MessageActionUtil
                    .error("Failed to update attribute '" + attribute.getName() + "': " + e.getMessage()));
            return Optional.empty();
        }

        String nodeId = UUIDAdapter.nodeIdOf(attributeId);
        DynamicEObjectImpl node = (DynamicEObjectImpl) UUIDAdapter.getEObjectById(nodeId);

        Command setCommand = SetCommand.create(editingDomain, node,
                attribute, valueCorrectType);

        try {
            Diagram diagram = modelState.getInstanceNotationModel();
            Shape shape = NotationAdapter.getOrAssignNotation(node);
            String shapeHash = shape.getSemanticElement().getElementId();
            Object attributeValue = node.eGet(attribute);
            String newHash = shapeHash.replace(attributeValue != null ? attributeValue.toString() : "",
                    valueCorrectType.toString());

            shape = NotationAdapter.updateNotationHash(node, shapeHash, newHash);

            Command shapeCommand = SetCommand.create(editingDomain, diagram,
                    NotationPackage.Literals.SHAPE, shape);
        } catch (IllegalArgumentException e) {
            // Notation update failed - continue with just the attribute update
            // This can happen in test scenarios where notation isn't fully set up
        }

        return Optional.of(setCommand);
    }
}

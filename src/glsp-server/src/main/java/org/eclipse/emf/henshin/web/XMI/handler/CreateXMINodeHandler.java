package org.eclipse.emf.henshin.web.XMI.handler;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.graph.GraphPackage;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.SemanticElementReference;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.eclipse.glsp.server.utils.LayoutUtil;

import com.google.inject.Inject;

public class CreateXMINodeHandler extends EMFCreateOperationHandler<CreateNodeOperation> {

    @Inject
    protected XMIModelState modelState;

    public CreateXMINodeHandler() {
        super(DefaultTypes.NODE);
    }

    @Override
    public Optional<Command> createCommand(final CreateNodeOperation operation) {
        GModelElement container = modelState.getIndex().get(operation.getContainerId()).orElseGet(modelState::getRoot);
        Optional<GPoint> absoluteLocation = operation.getLocation();
        Optional<GPoint> relativeLocation = absoluteLocation
                .map(location -> LayoutUtil.getRelativeLocation(location, container));

        return Optional.of(createNodeAndShape(relativeLocation, operation.getArgs().get("classType")));
    }

    @Override
    public String getLabel() {
        return "Node";
    }

    protected Command createNodeAndShape(final Optional<GPoint> relativeLocation, String classType) {
        Resource instance = modelState.getInstanceModel();
        DynamicEObjectImpl root = (DynamicEObjectImpl) instance.getContents().get(0);

        Diagram diagram = modelState.getInstanceNotationModel();
        EditingDomain editingDomain = modelState.getEditingDomain();

        DynamicEObjectImpl newNode = createNode(classType);

        Optional<EStructuralFeature> structuralFeature = root.eClass().getEAllStructuralFeatures().stream()
                .filter(c -> Objects.equals(c.getEType().getName(), classType)).findFirst();

        Command nodeCommand = null;
        if (structuralFeature.isEmpty()) {
            nodeCommand = AddCommand.create(editingDomain, root,
                    GraphPackage.Literals.GNODE, newNode);
        } else if (structuralFeature.get() instanceof EReference reference && reference.isContainment()) {
            nodeCommand = AddCommand.create(editingDomain, root,
                    reference, newNode);
        }


        Shape shape = createShape(NotationAdapter.hashENodeObject(newNode), relativeLocation);
        Command shapeCommand = AddCommand.create(editingDomain, diagram,
                NotationPackage.Literals.DIAGRAM__ELEMENTS, shape);

        NotationAdapter.indexShape(shape);

        CompoundCommand compoundCommand = new CompoundCommand();
        compoundCommand.append(nodeCommand);
        compoundCommand.append(shapeCommand);
        return compoundCommand;
    }

    protected DynamicEObjectImpl createNode(String classType) {
        EPackage metaPackage = (EPackage) modelState.getMetaModel().getContents().get(0);
        EClass nodeType = (EClass) metaPackage.getEClassifier(classType);

        DynamicEObjectImpl newNode = (DynamicEObjectImpl) metaPackage.getEFactoryInstance().create(nodeType);
        for (EAttribute attribute : nodeType.getEAllAttributes()) {
            switch (attribute.getEAttributeType().getClassifierID()) {
                case EcorePackage.ESTRING:
                    Function<Integer, String> nameProvider = i -> "New" + attribute.getName() + i;
                    int nodeCounter = modelState.getIndex().getCounter(GraphPackage.Literals.GNODE, nameProvider);
                    newNode.eSet(attribute, nameProvider.apply(nodeCounter));
                    break;
                case EcorePackage.EINT:
                    int id = modelState.getIndex().getCounter(GraphPackage.Literals.GNODE, Object::toString);
                    newNode.eSet(attribute, id);
                    break;
                case EcorePackage.EFLOAT:
                case EcorePackage.EDOUBLE:
                    newNode.eSet(attribute, 0.0);
                    break;
                case EcorePackage.EBOOLEAN:
                    newNode.eSet(attribute, false);
                    break;
                default:
                    break;
            }
        }

        return newNode;
    }

    protected Shape createShape(final String elementId, final Optional<GPoint> relativeLocation) {
        Shape newNodeShape = NotationFactory.eINSTANCE.createShape();
        newNodeShape.setPosition(relativeLocation.orElse(GraphUtil.point(0, 0)));
        newNodeShape.setSize(GraphUtil.dimension(60, 25));
        SemanticElementReference reference = NotationFactory.eINSTANCE.createSemanticElementReference();
        reference.setElementId(elementId);
        newNodeShape.setSemanticElement(reference);
        return newNodeShape;
    }
}

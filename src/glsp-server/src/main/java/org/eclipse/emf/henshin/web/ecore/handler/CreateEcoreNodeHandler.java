package org.eclipse.emf.henshin.web.ecore.handler;

import java.util.Optional;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.command.CompoundCommand;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.edit.command.AddCommand;
import org.eclipse.emf.edit.domain.EditingDomain;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.graph.DefaultTypes;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.GPoint;
import org.eclipse.glsp.server.emf.EMFCreateOperationHandler;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.NotationPackage;
import org.eclipse.glsp.server.emf.model.notation.SemanticElementReference;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.operations.CreateNodeOperation;
import org.eclipse.glsp.server.utils.LayoutUtil;

import com.google.inject.Inject;

public class CreateEcoreNodeHandler extends EMFCreateOperationHandler<CreateNodeOperation> {

    @Inject
    protected EcoreModelState modelState;
    private static int counter = 0;

    public CreateEcoreNodeHandler() {
        super(DefaultTypes.NODE);
    }

    @Override
    public Optional<Command> createCommand(final CreateNodeOperation operation) {
        GModelElement container = modelState.getIndex().get(operation.getContainerId()).orElseGet(modelState::getRoot);
        Optional<GPoint> absoluteLocation = operation.getLocation();
        Optional<GPoint> relativeLocation = absoluteLocation
                .map(location -> LayoutUtil.getRelativeLocation(location, container));

        return Optional.of(createEcoreElementAndShape(relativeLocation, operation.getArgs().get("nodeType")));
    }

    @Override
    public String getLabel() {
        return "Create Ecore Element";
    }

    protected Command createEcoreElementAndShape(final Optional<GPoint> relativeLocation, String elementTypeId) {
        Resource metaModel = modelState.getMetaModel();
        EPackage rootPackage = (EPackage) metaModel.getContents().get(0);

        Diagram diagram = modelState.getNotationModel();
        EditingDomain editingDomain = modelState.getEditingDomain();

        EClassifier newElement = createEcoreElement(elementTypeId);

        Command elementCommand = AddCommand.create(editingDomain, rootPackage,
                EcorePackage.Literals.EPACKAGE__ECLASSIFIERS, newElement);

        Shape shape = createShape(newElement.getName(), relativeLocation);
        Command shapeCommand = AddCommand.create(editingDomain, diagram,
                NotationPackage.Literals.DIAGRAM__ELEMENTS, shape);

        modelState.getIndex().indexNotation(shape);

        CompoundCommand compoundCommand = new CompoundCommand();
        compoundCommand.append(elementCommand);
        compoundCommand.append(shapeCommand);
        return compoundCommand;
    }

    protected EClassifier createEcoreElement(String elementTypeId) {
        switch (elementTypeId) {
            case EcoreTypes.ECLASS:
                EClass eClass = EcoreFactory.eINSTANCE.createEClass();
                eClass.setName("NewEClass" + ++counter);
                return eClass;
            case EcoreTypes.ABSTRACT:
                EClass abstractClass = EcoreFactory.eINSTANCE.createEClass();
                abstractClass.setName("NewAbstractClass" + ++counter);
                abstractClass.setAbstract(true);
                return abstractClass;
            case EcoreTypes.INTERFACE:
                EClass interfaceClass = EcoreFactory.eINSTANCE.createEClass();
                interfaceClass.setName("NewInterface" + ++counter);
                interfaceClass.setInterface(true);
                return interfaceClass;
            case EcoreTypes.ENUM:
                EEnum eEnum = EcoreFactory.eINSTANCE.createEEnum();
                eEnum.setName("NewEEnum" + ++counter);
                return eEnum;
            case EcoreTypes.DATATYPE:
                EDataType eDataType = EcoreFactory.eINSTANCE.createEDataType();
                eDataType.setName("NewEDataType" + ++counter);
                return eDataType;
            default:
                EClass defaultClass = EcoreFactory.eINSTANCE.createEClass();
                defaultClass.setName("NewEClass" + ++counter);
                return defaultClass;
        }
    }

    protected Shape createShape(final String elementId, final Optional<GPoint> relativeLocation) {
        final Shape shape = NotationFactory.eINSTANCE.createShape();
        shape.setPosition(relativeLocation.orElse(org.eclipse.glsp.graph.util.GraphUtil.point(0, 0)));
        shape.setSize(org.eclipse.glsp.graph.util.GraphUtil.dimension(100, 40));

        final SemanticElementReference reference = NotationFactory.eINSTANCE.createSemanticElementReference();
        reference.setElementId(elementId);
        shape.setSemanticElement(reference);

        return shape;
    }
}

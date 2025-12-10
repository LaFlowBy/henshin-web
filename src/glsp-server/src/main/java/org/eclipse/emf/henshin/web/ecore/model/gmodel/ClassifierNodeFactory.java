
package org.eclipse.emf.henshin.web.ecore.model.gmodel;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.*;
import org.eclipse.emf.henshin.web.HenshinCss;
import org.eclipse.emf.henshin.web.ecore.EcoreLayout;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.EcoreGModelFactory;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;
import org.eclipse.glsp.graph.GCompartment;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.GNode;
import org.eclipse.glsp.graph.builder.impl.*;
import org.eclipse.glsp.graph.util.GConstants;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.emf.model.notation.impl.ShapeImpl;
import org.eclipse.glsp.server.emf.notation.util.NotationUtil;

public class ClassifierNodeFactory extends AbstractIndexedFactory {

    private EcoreGModelFactory parentFactory;

    public ClassifierNodeFactory(EcoreGModelFactory parentFactory, EcoreModelState modelState) {
        super(modelState);
        this.parentFactory = parentFactory;
    }

    public GNode create(EClassifier classifier) {

        if (classifier instanceof EClass) {
            return create((EClass) classifier);
        } else if (classifier instanceof EEnum) {
            return create((EEnum) classifier);
        } else if (classifier instanceof EDataType) {
            return create((EDataType) classifier);
        }
        return null;
    }

    public GNode create(EClass eClass) {
        int operationCount = eClass.getEOperations().size();
        int attributeCount = eClass.getEAttributes().size();
        int attributeStartHeight = EcoreLayout.NODE_HEADER_HEIGHT;
        int operationStartHeight = attributeStartHeight
                + attributeCount * EcoreLayout.ATTRIBUTE_HEIGHT
                + (attributeCount > 0 ? EcoreLayout.ATTRIBUTES_HEIGHT_MARGIN : EcoreLayout.MIN_ATTRIBUTES_HEIGHT);
        int height = operationStartHeight + operationCount * EcoreLayout.ATTRIBUTE_HEIGHT
                + (operationCount > 0 ? EcoreLayout.ATTRIBUTES_HEIGHT_MARGIN : EcoreLayout.MIN_ATTRIBUTES_HEIGHT);

        GNodeBuilder b = new GNodeBuilder(EcoreTypes.ECLASS) //
                .id(toId(eClass)) //
                .layout(GConstants.Layout.VBOX) //
                .addArguments(GArguments.cornerRadius(3))
                .addCssClass(HenshinCss.ECORE_NODE) //
                .layoutOptions(new GLayoutOptions().resizeContainer(true)) //
                .add(buildHeader(eClass))//
                .addAll(createLabeledChildrenCompartments(eClass.getEAttributes(), eClass.getEOperations(), eClass,
                        attributeStartHeight, operationStartHeight));

        if (eClass.isAbstract()) {
            b.addCssClass(HenshinCss.ABSTRACT);
        } else if (eClass.isInterface()) {
            b.addCssClass(HenshinCss.INTERFACE);
        }

        applyShapeData(eClass, b, height);
        return b.build();
    }

    public GNode create(EEnum eEnum) {
        GNodeBuilder b = new GNodeBuilder(EcoreTypes.ENUM) //
                .id(toId(eEnum)) //
                .layout(GConstants.Layout.VBOX) //
                .layoutOptions(new GLayoutOptions().resizeContainer(true)) //
                .addArguments(GArguments.cornerRadius(3))
                .addCssClass(HenshinCss.ECORE_NODE) //
                .add(buildHeader(eEnum))//
                .add(createLabeledChildrenCompartments(eEnum.getELiterals(), eEnum));
        applyShapeData(eEnum, b);

        return b.build();
    }

    public GNode create(EDataType eDataType) {
        GNodeBuilder b = new GNodeBuilder(EcoreTypes.DATATYPE) //
                .id(toId(eDataType)) //
                .layout(GConstants.Layout.VBOX) //
                .layoutOptions(new GLayoutOptions().resizeContainer(true)) //
                .addCssClass(HenshinCss.ECORE_NODE) //
                .addArguments(GArguments.cornerRadius(3))
                .add(buildHeader(eDataType,true))//
                .add(new GCompartmentBuilder(EcoreTypes.COMP_CONTENT) //
                        .id(toId(eDataType) + "_childCompartment")//
                        .layout(GConstants.Layout.VBOX) //
                        .position(0, EcoreLayout.NODE_HEADER_HEIGHT)//
                        .layoutOptions(new GLayoutOptions() //
                                .hAlign(GConstants.HAlign.LEFT) //
                                .resizeContainer(true)) //
                        .add(new GLabelBuilder(EcoreTypes.LABEL_INSTANCE) //
                                .addCssClass(HenshinCss.ITALIC)//
                                .id(toId(eDataType) + EcoreTypes.LABEL_INSTANCE)//
                                .text(eDataType.getInstanceClassName()) //
                                .build())
                        .build());

        applyShapeData(eDataType, b, EcoreLayout.NODE_HEADER_HEIGHT + EcoreLayout.ATTRIBUTE_HEIGHT);
        return b.build();

    }

    protected GNodeBuilder applyShapeData(final ENamedElement node, final GNodeBuilder builder, int height) {
        Optional<NotationElement> element = modelState.getIndex().getNotation(node.getName());
        if (element.isPresent() && element.get() instanceof Shape shape) {
            shape.getSize().setHeight(height);
            NotationUtil.applyShapeData(shape, builder);
        } else {
            final Shape shape = NotationFactory.eINSTANCE.createShape();
            shape.setSize(org.eclipse.glsp.graph.util.GraphUtil.dimension(100, height));
            NotationUtil.applyShapeData(shape, builder);
        }
        return builder;
    }

    protected GNodeBuilder applyShapeData(final ENamedElement node, final GNodeBuilder builder) {
        Optional<NotationElement> element = modelState.getIndex().getNotation(node.getName());
        if (element.isPresent() && element.get() instanceof Shape shape) {
            NotationUtil.applyShapeData(shape, builder);
        }
        return builder;
    }

    private GCompartment buildHeader(EClassifier classifier) {
        return buildHeader(classifier, false);
    }

    private GCompartment buildHeader(EClassifier classifier, boolean isDataType) {
        return new GCompartmentBuilder(EcoreTypes.COMP_HEADER) //
                .layout(GConstants.Layout.HBOX) //
                .layoutOptions(new GLayoutOptions() //
                        .hAlign(GConstants.HAlign.CENTER) //
                        .vAlign(GConstants.VAlign.TOP) //
                        .paddingTop(-2)
                        .paddingBottom(1d)
                        .resizeContainer(true)) //
                .id(toId(classifier) + "_header").add(new GCompartmentBuilder(getType(classifier)) //
                        .id(toId(classifier) + "_header_icon").build()) //
                .add(new GLabelBuilder(isDataType ? EcoreTypes.LABEL_NAME_DATATYPE : EcoreTypes.LABEL_NAME) //
                        .id(toId(classifier) + "_header_label").text(classifier.getName()) //
                        .build()) //
                .build();
    }

    private GCompartment createLabeledChildrenCompartments(Collection<? extends EObject> children, EClassifier parent) {
        String compartmentType = (parent instanceof EEnum) ? EcoreTypes.COMP_ENUM_CONTENT : EcoreTypes.COMP;

        return new GCompartmentBuilder(compartmentType) //
                .id(toId(parent) + "_attributesCompartment")
                .layout(GConstants.Layout.VBOX) //
                .layoutOptions(new GLayoutOptions() //
                        .hAlign(GConstants.HAlign.LEFT) //
                        .resizeContainer(true)) //
                .position(0, EcoreLayout.NODE_HEADER_HEIGHT)//
                .addAll(children.stream() //
                        .map(parentFactory::create) //
                        .collect(Collectors.toList()))
                .build();
    }

    private List<? extends GModelElement> createLabeledChildrenCompartments(Collection<? extends EObject> attributes,
                                                                            Collection<? extends EObject> operations, EClassifier parent, int attributesHeight, int operationsHeight) {

        GCompartmentBuilder attributesCompartment = new GCompartmentBuilder(EcoreTypes.COMP_CONTENT)
                .id(toId(parent) + "_attributeCompartment")
                .layout(GConstants.Layout.VBOX)
                .layoutOptions(new GLayoutOptions()
                        .hAlign(GConstants.HAlign.LEFT)
                        .vAlign(GConstants.VAlign.TOP)
                        .minHeight(5)
                        .resizeContainer(true))
                .addAll(attributes.stream()
                        .map(parentFactory::create)
                        .collect(Collectors.toList()));

        attributesCompartment.position(0, attributesHeight);

        GCompartmentBuilder operationsCompartment = new GCompartmentBuilder(EcoreTypes.COMP_CONTENT)
                .id(toId(parent) + "_operationsCompartment")
                .layout(GConstants.Layout.VBOX)
                .addAll(operations.stream()
                        .map(parentFactory::create)
                        .collect(Collectors.toList()));

        operationsCompartment.position(0, operationsHeight);
        if (attributesHeight == 18 && operationsHeight == 23) {
            operationsCompartment.layoutOptions(new GLayoutOptions()
                    .hAlign(GConstants.HAlign.LEFT)
                    .vAlign(GConstants.VAlign.TOP)
                    .minHeight(5)
                    .resizeContainer(false));
        } else {
            operationsCompartment.layoutOptions(new GLayoutOptions()
                    .hAlign(GConstants.HAlign.LEFT)
                    .vAlign(GConstants.VAlign.TOP)
                    .minHeight(5)
                    .resizeContainer(true));
        }

        return List.of(attributesCompartment.build(), operationsCompartment.build());
    }

    public static String getType(EClassifier classifier) {
        if (classifier instanceof EClass) {
            EClass eClass = (EClass) classifier;
            if (eClass.isAbstract()) {
                return EcoreTypes.ICON_ABSTRACT;
            } else if (eClass.isInterface()) {
                return EcoreTypes.ICON_INTERFACE;
            }
            return EcoreTypes.ICON_CLASS;
        } else if (classifier instanceof EEnum) {
            return EcoreTypes.ICON_ENUM;
        } else if (classifier instanceof EDataType) {
            return EcoreTypes.ICON_DATATYPE;
        }

        return "Classifier not found";
    }
}

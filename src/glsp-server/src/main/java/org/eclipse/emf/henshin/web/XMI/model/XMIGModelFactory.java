package org.eclipse.emf.henshin.web.XMI.model;

import com.google.inject.Inject;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.web.HenshinCss;
import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.ReferenceInstance;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.graph.*;
import org.eclipse.glsp.graph.builder.impl.*;
import org.eclipse.glsp.graph.util.GConstants;
import org.eclipse.glsp.server.emf.EMFGModelFactory;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.emf.notation.util.NotationUtil;
import java.util.*;

public class XMIGModelFactory extends EMFGModelFactory {

    @Inject
    protected XMIModelState modelState;

    private int edgeCount = 0;

    @Override
    protected void fillRootElement(GModelRoot newRoot) {
        EGraph instanceNodes = modelState.getInstanceGraph();
        if (instanceNodes == null) {
            return;
        }

        newRoot.getChildren().addAll(instanceNodes.stream()
                .map(eObject -> (DynamicEObjectImpl) eObject) //
                .map(this::createNode)//
                .toList());

        for (EObject obj : instanceNodes) {
            for (EReference reference : obj.eClass().getEAllReferences()) {
                if (reference.isMany() && obj.eContainer() == null) {
                    @SuppressWarnings("unchecked")
                    List<EObject> targets = (List<EObject>) obj.eGet(reference);
                    for (EObject target : targets) {
                        ReferenceInstance referenceInstance = new ReferenceInstance(reference,
                                UUIDAdapter.getOrAssignId(obj), UUIDAdapter.getOrAssignId(target));
                        if (!modelState.getIndex().referenceExists(referenceInstance)) {
                            newRoot.getChildren().add(createEdge(referenceInstance, true));
                            modelState.getIndex().indexReferenceInstance(
                                    HenshinModelIndex.hashEReference(referenceInstance), referenceInstance);
                        }
                    }
                } else if (obj.eGet(reference) instanceof EObject target) {
                    ReferenceInstance referenceInstance = new ReferenceInstance(reference,
                            UUIDAdapter.getOrAssignId(obj), UUIDAdapter.getOrAssignId(target));
                    newRoot.getChildren().add(createEdge(referenceInstance, false));
                }
            }
        }
    }

    public GNode createNode(DynamicEObjectImpl eObject) {
        String type = DefaultTypes.NODE;
        if (eObject.eContainer() == null) {
            type = HenshinTypes.XMI_ROOT_NODE;
        }

        GNodeBuilder b = new GNodeBuilder(type) //
                .id(UUIDAdapter.getOrAssignId(eObject)) //
                .layout(GConstants.Layout.VBOX) //
                .addCssClass(HenshinCss.XMI_NODE) //
                .addArguments(GArguments.cornerRadius(3))
                .add(buildHeader(eObject));
        if (eObject.eContainer() == null && !modelState.showRootNode()) {
            b.addCssClass(HenshinCss.XMI_LOW_OPACITY);
        }
        if (!eObject.eClass().getEAllAttributes().isEmpty()) {
            b.add(createAttributesCompartment(eObject.eClass().getEAllAttributes(), eObject));
        }
        applyShapeData(eObject, b);
        return b.build();
    }

    private GLabel buildHeader(EObject eObject) {
        return new GLabelBuilder(DefaultTypes.LABEL) //
                .id(UUIDAdapter.toLabelId(eObject))
                .addCssClass(HenshinCss.XMI_LABEL)
                .text(eObject.eClass().getName()) //
                .build();
    }

    private GCompartment createAttributesCompartment(Collection<EAttribute> children, EObject parent) {
        GCompartmentBuilder b = new GCompartmentBuilder(HenshinTypes.TOP_BORDER_COMPARTMENT) //
                .id(UUIDAdapter.toCompartmentId(parent))
                .layout(GConstants.Layout.VBOX) //
                .addCssClass(HenshinCss.XMI_COMPOSITION);
        int index = 0;
        for (EAttribute attribute : children) {
            b.add(createAttribute(attribute, parent, index++));
        }
        return b.build();
    }

    private GLabel createAttribute(EAttribute attribute, EObject parent, int attributeCount) {
        Object value = parent.eGet(attribute);
        if (value == null) {
            value = "";
        } else {
            value = value.toString();
        }
        return new GLabelBuilder(HenshinTypes.ATTRIBUTE_LABEL) //
                .id(UUIDAdapter.toAttributeId(attribute, (DynamicEObjectImpl) parent, attributeCount)) //
                .addCssClass(HenshinCss.XMI_ATTRIBUTE)
                .text(attribute.getName() + ": " + value) //
                .build();
    }

    public GEdge createEdge(ReferenceInstance referenceInstance, boolean sourceRoot) {
        String id = UUIDAdapter.toEdgeId(referenceInstance, edgeCount++);

        EGraph instanceNodes = modelState.getInstanceGraph();
        boolean sourceIsRoot = sourceRoot;
        boolean targetIsRoot = false;
        if (instanceNodes != null) {
            for (EObject obj : instanceNodes) {
                String objId = UUIDAdapter.getOrAssignId(obj);
                if (obj.eContainer() == null) {
                    if (objId.equals(referenceInstance.sourceId())) {
                        sourceIsRoot = true;
                    }
                    if (objId.equals(referenceInstance.targetId())) {
                        targetIsRoot = true;
                    }
                }
            }
        }

        GEdgeBuilder builder = new GEdgeBuilder().id(id) //
                .addCssClass(HenshinCss.XMI_EDGE) //
                .id(id)
                .sourceId(referenceInstance.sourceId()) //
                .targetId(referenceInstance.targetId()) //
                .routerKind(GConstants.RouterKind.POLYLINE)
                .add(createEdgeLabel(referenceInstance.reference(), edgeCount, true));

        if (sourceIsRoot || targetIsRoot) {
            builder.type(HenshinTypes.XMI_ROOT_COMPOSITION);
        } else {
            builder.type(HenshinTypes.XMI_EDGE);
        }

        if (sourceIsRoot && !modelState.showRootNode()) {
            builder.addCssClass(HenshinCss.XMI_LOW_OPACITY);
        }

        if (referenceInstance.reference().getEOpposite() != null) {
            builder.add(createEdgeLabel(referenceInstance.reference().getEOpposite(), edgeCount, false)); //

        }

        return builder.build();
    }

    private GLabel createEdgeLabel(EReference reference, int edgeCount, boolean start) {
        return new GLabelBuilder(DefaultTypes.LABEL) //
                .addCssClass(HenshinCss.XMI_EDGE_LABEL)
                .edgePlacement(new GEdgePlacementBuilder()//
                        .side(GConstants.EdgeSide.BOTTOM)//
                        .position(start ? 0.95 : 0.05)//
                        .offset(2d) //
                        .rotate(true) //
                        .build())//
                .id(UUIDAdapter.toEdgeLabelId(reference, edgeCount)) //
                .text(reference.getName()).build();
    }

    protected GNodeBuilder applyShapeData(final DynamicEObjectImpl node, final GNodeBuilder builder) {
        Shape shape = (Shape) NotationAdapter.getOrAssignNotation(node);
        NotationUtil.applyShapeData(shape, builder);
        return builder;
    }
}

package org.eclipse.emf.henshin.web.ecore.model;

import com.google.inject.Inject;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.web.HenshinCss;
import org.eclipse.emf.henshin.web.ecore.EcoreTypes;
import org.eclipse.emf.henshin.web.ecore.model.gmodel.ClassifierNodeFactory;
import org.eclipse.emf.henshin.web.ecore.model.gmodel.LabelFactory;
import org.eclipse.glsp.graph.*;
import org.eclipse.glsp.graph.builder.impl.*;
import org.eclipse.glsp.graph.util.GConstants;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.EMFGModelFactory;
import org.eclipse.glsp.server.emf.model.notation.Edge;
import org.eclipse.glsp.server.types.GLSPServerException;

import java.util.*;
import java.util.stream.Collectors;

import static org.eclipse.emf.henshin.web.ecore.model.EcoreModelIndex.getInheritanceEdgeId;

public class EcoreGModelFactory extends EMFGModelFactory {

    @Inject
    protected EcoreModelState modelState;

    private ClassifierNodeFactory classifierNodeFactory;
    private LabelFactory labelFactory;

    public EcoreGModelFactory() {
    }

    @Override
    protected void fillRootElement(GModelRoot newRoot) {
        classifierNodeFactory = new ClassifierNodeFactory(this, modelState);
        labelFactory = new LabelFactory(modelState);

        Resource resource = modelState.getMetaModel();
        if (resource == null) {
            return;
        }
        EPackage ePackage = (EPackage) resource.getContents().get(0);

        modelState.getIndex().indexNotations(modelState.getNotationModel());

        newRoot.getChildren().addAll(ePackage.getEClassifiers().stream()//
                .map(this::create)//
                .collect(Collectors.toList()));

        newRoot.getChildren().addAll(ePackage.getEClassifiers().stream() //
                .filter(EClass.class::isInstance) //
                .map(EClass.class::cast) //
                .flatMap(eClass -> createEdges(eClass).stream()) //
                .collect(Collectors.toList()));
    }

    public GModelElement create(EObject semanticElement) {
        GModelElement result = null;
        if (semanticElement instanceof EClassifier) {
            result = classifierNodeFactory.create((EClassifier) semanticElement);
        } else if (semanticElement instanceof EPackage) {
            result = create((EPackage) semanticElement);
        } else if (semanticElement instanceof EReference) {
            result = create((EReference) semanticElement);
        } else if (semanticElement instanceof ENamedElement) {
            result = labelFactory.create((ENamedElement) semanticElement);
        }
        if (result == null) {
            throw createFailed(semanticElement);
        }
        return result;
    }

    private List<GModelElement> createEdges(EClass eClass) {
        List<GModelElement> children = new ArrayList<>();
        eClass.getEReferences().stream().map(this::create).filter(Objects::nonNull).forEach(children::add);
        eClass.getESuperTypes().stream().map(s -> createInheritanceEdge(eClass, s)).forEach(children::add);
        return children;
    }

    public GEdge create(EReference eReference) {
        String source = toId(eReference.getEContainingClass());
        String target = toId(eReference.getEReferenceType());
        String id = toId(eReference);

        GEdgeBuilder builder = new GEdgeBuilder().id(id) //
                .addCssClass(HenshinCss.ECORE_EDGE) //
                .addCssClass(eReference.isContainment() ? HenshinCss.COMPOSITION : null) //
                .sourceId(source) //
                .targetId(target) //
                .routerKind(GConstants.RouterKind.POLYLINE);

        if (eReference.getEOpposite() != null) {
            if (!createBidirectionalEdge(eReference, builder)) {
                return null;
            }
        } else {

            String labelMultiplicity = createMultiplicity(eReference);
            String labelName = eReference.getName();
            builder.type(eReference.isContainment() ? EcoreTypes.COMPOSITION : EcoreTypes.REFERENCE) //
                    .add(createEdgeMultiplicityLabel(labelMultiplicity, id + "_label_multiplicity", 0.5d))
                    .add(createEdgeNameLabel(labelName, id + "_label_name", 0.5d));
        }

        modelState.getIndex().getNotation(eReference, Edge.class).ifPresent(edge -> {

            if (edge.getBendPoints() != null) {
                ArrayList<GPoint> gPoints = new ArrayList<>();
                edge.getBendPoints().forEach(p -> gPoints.add(GraphUtil.copy(p)));
                builder.addRoutingPoints(gPoints);
            }
        });
        return builder.build();
    }

    private boolean createBidirectionalEdge(EReference eReference, GEdgeBuilder builder) {
        Set<String> referenceSet = this.modelState.getIndex().getBidirectionalReferences();

        if ((!eReference.isContainment() && referenceSet.contains(getStringId(eReference.getEOpposite())))
                || eReference.isContainer()) {
            return false;
        }

        referenceSet.add(getStringId(eReference));

        String sourceLabelMultiplicity = createMultiplicity(eReference.getEOpposite());
        String sourceLabelName = eReference.getEOpposite().getName();
        String sourceId = toId(eReference.getEOpposite());

        String targetLabelMultiplicity = createMultiplicity(eReference);
        String targetLabelName = eReference.getName();
        String targetId = toId(eReference);

        builder.type(
                eReference.isContainment() ? EcoreTypes.BIDIRECTIONAL_COMPOSITION : EcoreTypes.BIDIRECTIONAL_REFERENCE) //
                .add(createEdgeMultiplicityLabel(sourceLabelMultiplicity, targetId + "_sourcelabel_multiplicity", 0.1d))//
                .add(createEdgeNameLabel(sourceLabelName, targetId + "_sourcelabel_name", 0.1d))//
                .add(createEdgeMultiplicityLabel(targetLabelMultiplicity, targetId + "_targetlabel_multiplicity", 0.9d))//
                .add(createEdgeNameLabel(targetLabelName, targetId + "_targetlabel_name", 0.9d));
        return true;

    }

    private String createMultiplicity(EReference eReference) {
        return String.format("[%s..%s]", eReference.getLowerBound(),
                eReference.getUpperBound() == -1 ? "*" : eReference.getUpperBound());
    }

    private GLabel createEdgeMultiplicityLabel(String value, String id, double position) {
        return createEdgeLabel(value, position, id, EcoreTypes.LABEL_EDGE_MULTIPLICITY, GConstants.EdgeSide.BOTTOM);
    }

    private GLabel createEdgeNameLabel(String name, String id, double position) {
        return createEdgeLabel(name, position, id, EcoreTypes.LABEL_EDGE_NAME, GConstants.EdgeSide.TOP);
    }

    private GLabel createEdgeLabel(String name, double position, String id, String type, String side) {
        return new GLabelBuilder(type) //
                .edgePlacement(new GEdgePlacementBuilder()//
                        .side(side)//
                        .position(position)//
                        .offset(2d) //
                        .rotate(true) //
                        .build())//
                .id(id) //
                .text(name).build();
    }

    public GEdge createInheritanceEdge(EClass baseClass, EClass superClass) {
        String sourceId = toId(baseClass);
        String targetId = toId(superClass);
        if (sourceId.isEmpty() || sourceId.isEmpty()) {
            return null;
        }
        String id = getInheritanceEdgeId(sourceId, targetId);
        GEdgeBuilder builder = new GEdgeBuilder(EcoreTypes.INHERITANCE) //
                .id(id)//
                .addCssClass(HenshinCss.ECORE_EDGE) //
                .addCssClass(HenshinCss.INHERITANCE) //
                .sourceId(sourceId) //
                .targetId(targetId) //
                .routerKind(GConstants.RouterKind.MANHATTAN);

        GEdge edge = builder.build();
        modelState.getIndex().indexInheritanceEdge(edge);
        return edge;
    }

    public static GLSPServerException createFailed(EObject semanticElement) {
        return new GLSPServerException("Error during model initialization!", new Throwable(
                "No matching GModelElement found for the semanticElement of type: " + semanticElement.getClass()));
    }

    public static String getStringId(EReference reference) {
        return Integer.toString(reference.hashCode());
    }

    protected String toId(EObject semanticElement) {
        String id = modelState.getIndex().getSemanticId(semanticElement).orElse(null);
        if (id == null) {
            id = UUID.randomUUID().toString();
            modelState.getIndex().indexSemantic(id, semanticElement);
        }
        return id;
    }
}
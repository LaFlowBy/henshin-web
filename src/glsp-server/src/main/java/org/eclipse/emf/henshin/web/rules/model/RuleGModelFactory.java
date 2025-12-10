package org.eclipse.emf.henshin.web.rules.model;

import com.google.inject.Inject;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.model.*;
import org.eclipse.emf.henshin.web.HenshinCss;
import org.eclipse.emf.henshin.web.base.HenshinTypes;
import org.eclipse.emf.henshin.web.base.layout.RuleNotationFactory;
import org.eclipse.glsp.graph.*;
import org.eclipse.glsp.graph.builder.impl.*;
import org.eclipse.glsp.graph.util.GConstants;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.emf.EMFGModelFactory;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.model.notation.SemanticElementReference;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.glsp.server.emf.notation.util.NotationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RuleGModelFactory extends EMFGModelFactory {

    public static final String PRESERVE_TAG = "<<preserve>>";
    public static final String CREATE_TAG = "<<create>>";
    public static final String DELETE_TAG = "<<delete>>";
    public static final String FORBID_TAG = "<<forbid>>";
    public static final String REQUIRE_TAG = "<<require>>";

    @Inject
    protected RuleModelState modelState;

    @Inject
    protected ActionDispatcher actionDispatcher;

    private Resource resource;

    @Override
    protected void fillRootElement(GModelRoot newRoot) {
        Rule rule = modelState.getCurrentRule();
        if (rule == null) {
            // No rule loaded; nothing to build for the GModel root.
            return;
        }
        this.resource = rule.eResource();

        this.modelState.getIndex().registerRuleMappings(rule.getAllMappings(), rule.getName());

        for (Node node : rule.getActionNodes(null)) {
            if (node.getAction() != null && !node.getAction().isMulti()) {
                newRoot.getChildren().add(buildNode(node, node.getAction().getType(), false));
            }
        }

        for (Edge edge : rule.getActionEdges(null)) {
            if (edge.getAction() != null && !edge.getAction().isMulti()) {
                newRoot.getChildren().add(buildEdge(edge, edge.getAction().getType(), false));
            }
        }

        var multiRules = rule.getAllMultiRules();
        for (Rule multiRule : multiRules) {

            for (Node node : multiRule.getActionNodes(null)) {
                if (!modelState.getIndex().ruleElementIndex.containsKey(resource.getURIFragment(node))) {
                    newRoot.getChildren().add(buildNode(node, node.getAction().getType(), true));
                }
            }
            for (Edge edge : multiRule.getActionEdges(null)) {
                if (!modelState.getIndex().ruleElementIndex.containsKey(resource.getURIFragment(edge))) {
                    newRoot.getChildren().add(buildEdge(edge, edge.getAction().getType(), true));
                }
            }
        }

        for (Annotation annotation : rule.getAnnotations()) {
            if ("comment".equals(annotation.getKey())) {
                newRoot.getChildren().add(buildComment(annotation));
            }
        }
    }

    private GNode buildNode(Node node, Action.Type actionType, boolean isMulti) {
        String id = getId(node);

        var builder = new GNodeBuilder(isMulti ? HenshinTypes.MULTI_NODE : DefaultTypes.NODE) //
                .id(id) //
                .layout(GConstants.Layout.VBOX) //
                .layoutOptions(new GLayoutOptions())
                .addCssClass(HenshinCss.RULE_NODE) //
                .addArguments(GArguments.cornerRadius(3))
                .addCssClass(HenshinCss.getRuleCss(actionType))
                .addAll(buildHeader(id, node.getType().getName(), node.getAction())) //
                .add(buildAttributes(node, actionType));

        applyShapeData(node, builder);
        return builder.build();
    }

    private List<GLabel> buildHeader(String nodeId, String name, Action action) {
        Action.Type actionType = action.getType();
        boolean isMulti = action.isMulti();
        String fragment = action.getFragment();

        return List.of(new GLabelBuilder(HenshinTypes.ACTIONTYPE_LABEL)
                .addCssClass(HenshinCss.RULE_ACTIONTYPE_LABEL)
                .addCssClass(HenshinCss.getRuleCss(actionType))
                .id(nodeId + "_action_label")
                .position(0, 0)
                .text(":" + getName(actionType, isMulti, fragment))
                .build(),
                new GLabelBuilder(DefaultTypes.LABEL)
                        .addCssClass(HenshinCss.RULE_NAME_LABEL)
                        .id(nodeId + "_name_label")
                        .position(0, 10)
                        .text(name)
                        .build());
    }

    private GNode buildComment(Annotation annotation) {
        String id = getId(annotation);
        String text = annotation.getValue() != null ? annotation.getValue() : "New Comment";

        var builder = new GNodeBuilder(HenshinTypes.COMMENT)
                .id(id)
                .layout(GConstants.Layout.VBOX)
                .layoutOptions(new GLayoutOptions())
                .addCssClass("comment-node");

        // Create a compartment for the text content
        var textCompartmentBuilder = new GCompartmentBuilder("comment-text-compartment")
                .id(id + "_text_compartment")
                .layout(GConstants.Layout.VBOX)
                .layoutOptions(new GLayoutOptions().hAlign("left"))
                .addCssClass("comment-text-compartment");

        // Split text by newlines and create a label for each line
        String[] lines = text.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String lineText = lines[i];
            // For empty lines, use a non-breaking space to ensure they have height
            if (lineText.trim().isEmpty()) {
                lineText = "\u00A0"; // Non-breaking space
            }

            textCompartmentBuilder.add(new GLabelBuilder(HenshinTypes.COMMENT_LABEL)
                    .id(id + "_label_" + i)
                    .text(lineText)
                    .size(100, 16) // Set minimum width and height for empty lines
                    .addCssClass("comment-text")
                    .build());
        }

        builder.add(textCompartmentBuilder.build());

        applyShapeDataForAnnotation(annotation, builder);
        return builder.build();
    }

    private GCompartment buildAttributes(Node node, Action.Type actionType) {
        var builder = new GCompartmentBuilder(HenshinTypes.RULE_ATTRIBUTE_COMP)
                .id(getId(node) + "_attributes")
                .size(60, node.getAttributes().size() * 10)
                .addCssClass(HenshinCss.RULE_COMPOSITION)
                .addCssClass(HenshinCss.getRuleCss(actionType));
        int height = 0;
        for (Attribute attribute : node.getAttributes()) {
            String displayText;

            if (attribute.getValue() != null && attribute.getValue().startsWith("__param_mapping__")) {
                String[] parts = attribute.getValue().split(":");
                if (parts.length == 3) {
                    String attributeName = parts[1];
                    String parameterName = parts[2];
                    displayText = attributeName + "= " + parameterName;
                } else {
                    displayText = attribute.getType().getName() + "= " + attribute.getValue();
                }
            } else {
                displayText = attribute.getType().getName() + "= " + attribute.getValue();
            }

            builder.add(new GLabelBuilder(DefaultTypes.LABEL)
                    .addCssClass(HenshinCss.RULE_ATTRIBUTE)
                    .id(getId(attribute))
                    .position(0, height + 2)
                    .text(displayText)
                    .build());
            height += 10;
        }

        return builder.build();
    }

    private GEdge buildEdge(Edge edge, Action.Type actionType, boolean isMulti) {
        boolean isSourceRoot = edge.getSource().getType().getName() == modelState.getMetaRootName();
        String sourceId = getId(edge.getSource());
        String targetId = getId(edge.getTarget());

        GEdgeBuilder builder = new GEdgeBuilder(isSourceRoot ? HenshinTypes.ROOT_EDGE : HenshinTypes.ARROW_EDGE)
                .id(getId(edge))
                .sourceId(sourceId)
                .targetId(targetId)
                .addCssClass(HenshinCss.RULE_EDGE)
                .addCssClass(HenshinCss.getRuleCss(actionType))
                .routerKind(GConstants.RouterKind.POLYLINE)
                .addAll(buildEdgeLabel(edge, edge.getAction()));

        applyEdgeData(edge, builder);

        return builder.build();
    }

    private List<GLabel> buildEdgeLabel(Edge edge, Action action) {
        Action.Type actionType = action.getType();
        boolean isMulti = action.isMulti();
        String fragment = action.getFragment();

        return List.of(
                new GLabelBuilder(HenshinTypes.ACTIONTYPE_LABEL)
                        .addCssClass(HenshinCss.RULE_ACTIONTYPE_LABEL)
                        .addCssClass(HenshinCss.getRuleCss(actionType))
                        .id(getId(edge) + "_action_label")
                        .position(0, 0)
                        .edgePlacement(new GEdgePlacementBuilder()//
                                .position(0.5)//
                                .offset(1d) //
                                .side(GConstants.EdgeSide.BOTTOM) //
                                .rotate(true) //
                                .build())//
                        .text(getName(actionType, isMulti, fragment))
                        .build(),
                new GLabelBuilder(DefaultTypes.LABEL)
                        .addCssClass(HenshinCss.RULE_EDGE_LABEL)
                        .id(getId(edge) + "_name_label")
                        .position(0, 10)
                        .edgePlacement(new GEdgePlacementBuilder()//
                                .side(GConstants.EdgeSide.TOP) //
                                .position(0.5)//
                                .offset(1d) //
                                .rotate(true) //
                                .build())//
                        .text(edge.getType().getName())
                        .build());
    }

    private String getName(Action.Type actionType, boolean isMulti, String fragment) {
        String tag = "<<";
        tag += actionType.name().toLowerCase();
        if (isMulti) {
            tag += "*";
        }
        if (fragment != null && !fragment.isEmpty()) {
            tag += "#" + fragment;
        }
        return tag + ">>";
    }

    protected GNodeBuilder applyShapeData(final GraphElement node, final GNodeBuilder builder) {
        Shape element = (Shape) modelState.getIndex().getNotation(node);
        if (element == null) {
            element = (Shape) modelState.getNotationModel().getElements().stream()
                    .filter(e -> Objects.equals(e.getSemanticElement().getElementId(), getId(node)))
                    .findFirst()
                    .orElseGet(() -> {
                        Shape newShape = RuleNotationFactory.createNewShape(node);
                        modelState.getNotationModel().getElements().add(newShape);
                        return newShape;
                    });
            modelState.getIndex().indexNotation(getId(node), element);
        }
        NotationUtil.applyShapeData(element, builder);
        return builder;
    }

    protected GNodeBuilder applyShapeDataForAnnotation(final Annotation annotation, final GNodeBuilder builder) {
        String annotationId = getId(annotation);
        Shape element = (Shape) modelState.getNotationModel().getElements().stream()
                .filter(e -> Objects.equals(e.getSemanticElement().getElementId(), annotationId))
                .findFirst()
                .orElseGet(() -> {
                    Shape newShape = NotationFactory.eINSTANCE.createShape();
                    newShape.setPosition(GraphUtil.point(0, 0));
                    newShape.setSize(GraphUtil.dimension(150, 80));
                    SemanticElementReference reference = NotationFactory.eINSTANCE.createSemanticElementReference();
                    reference.setElementId(annotationId);
                    newShape.setSemanticElement(reference);
                    modelState.getNotationModel().getElements().add(newShape);
                    return newShape;
                });
        modelState.getIndex().indexNotation(annotationId, element);
        NotationUtil.applyShapeData(element, builder);
        return builder;
    }

    protected GEdgeBuilder applyEdgeData(final Edge edge, final GEdgeBuilder builder) {
        String edgeId = getId(edge);

        NotationElement notationElement = modelState.getIndex().getNotation(edge);

        if (notationElement == null) {
            notationElement = modelState.getNotationModel().getElements().stream()
                    .filter(e -> Objects.equals(e.getSemanticElement().getElementId(), edgeId))
                    .findFirst()
                    .orElseGet(() -> {
                        // Create new edge notation if it doesn't exist
                        org.eclipse.glsp.server.emf.model.notation.Edge newEdgeNotation = RuleNotationFactory
                                .createNewEdge(edge);
                        modelState.getNotationModel().getElements().add(newEdgeNotation);
                        return newEdgeNotation;
                    });

            if (notationElement != null) {
                modelState.getIndex().indexNotation(edgeId, notationElement);
            }
        }

        if (notationElement instanceof org.eclipse.glsp.server.emf.model.notation.Edge) {
            org.eclipse.glsp.server.emf.model.notation.Edge edgeNotation = (org.eclipse.glsp.server.emf.model.notation.Edge) notationElement;

            if (edgeNotation.getBendPoints() != null && !edgeNotation.getBendPoints().isEmpty()) {
                ArrayList<GPoint> gPoints = new ArrayList<>();
                edgeNotation.getBendPoints().forEach(p -> gPoints.add(GraphUtil.copy(p)));
                builder.addRoutingPoints(gPoints);
            }
        }

        return builder;
    }

    private String getId(GraphElement element) {

        String id = modelState.getIndex().getRuleElementId(element);
        if (id == null) {
            id = this.resource.getURIFragment(element);
            modelState.getIndex().indexRuleElement(id, element);
        }
        return id;
    }

    private String getId(Annotation annotation) {
        String id = this.resource.getURIFragment(annotation);
        return id;
    }
}

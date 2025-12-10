package org.eclipse.emf.henshin.web.base.layout;

import org.eclipse.emf.henshin.model.GraphElement;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.SemanticElementReference;
import org.eclipse.glsp.server.emf.model.notation.Shape;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Edge;

public class RuleNotationFactory extends HenshinNotationFactory {
    public static Diagram createRuleNotationDiagram(Module module) {
        Diagram diagram = NotationFactory.eINSTANCE.createDiagram();

        for (Rule rule : module.getAllRules()) {
            for (GraphElement element : rule.getActionNodes(null)) {
                Shape shape = createNewShape(element);
                diagram.getElements().add(shape);
            }
            for (Edge edge : rule.getActionEdges(null)) {
                org.eclipse.glsp.server.emf.model.notation.Edge edgeNotation = createNewEdge(edge);
                diagram.getElements().add(edgeNotation);
            }
            for (Rule multiRule : rule.getAllMultiRules()) {
                for (GraphElement element : multiRule.getActionNodes(null)) {
                    Shape shape = createNewShape(element);
                    diagram.getElements().add(shape);
                }
                for (Edge edge : multiRule.getActionEdges(null)) {
                    org.eclipse.glsp.server.emf.model.notation.Edge edgeNotation = createNewEdge(edge);
                    diagram.getElements().add(edgeNotation);
                }
            }
        }

        return diagram;
    }

    public static Shape createNewShape(GraphElement element) {
        Shape shape = NotationFactory.eINSTANCE.createShape();
        SemanticElementReference semanticRef = NotationFactory.eINSTANCE.createSemanticElementReference();
        semanticRef.setElementId(element.eResource().getURIFragment(element));
        shape.setSemanticElement(semanticRef);

        shape.setPosition(getIncrementedPosition());
        shape.setSize(GraphUtil.dimension(60, 25));

        return shape;
    }

    public static org.eclipse.glsp.server.emf.model.notation.Edge createNewEdge(Edge edge) {
        org.eclipse.glsp.server.emf.model.notation.Edge edgeNotation = NotationFactory.eINSTANCE.createEdge();
        SemanticElementReference semanticRef = NotationFactory.eINSTANCE.createSemanticElementReference();
        semanticRef.setElementId(edge.eResource().getURIFragment(edge));
        edgeNotation.setSemanticElement(semanticRef);

        return edgeNotation;
    }
}

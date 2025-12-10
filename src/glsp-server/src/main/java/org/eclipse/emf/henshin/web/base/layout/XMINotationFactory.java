package org.eclipse.emf.henshin.web.base.layout;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.*;

public class XMINotationFactory extends HenshinNotationFactory {

    public static Diagram createXMINotationDiagram(EGraph graph) {
        Diagram diagram = NotationFactory.eINSTANCE.createDiagram();

        for (EObject eObject : graph) {

            Shape shape = createNewShape((DynamicEObjectImpl) eObject);
            diagram.getElements().add(shape);
        }
        return diagram;
    }

    public static Shape createNewShape(DynamicEObjectImpl eObject) {
        Shape shape = NotationFactory.eINSTANCE.createShape();
        SemanticElementReference semanticRef = NotationFactory.eINSTANCE.createSemanticElementReference();
        semanticRef.setElementId(NotationAdapter.hashENodeObject(eObject));
        shape.setSemanticElement(semanticRef);

        shape.setPosition(getIncrementedPosition());
        shape.setSize(GraphUtil.dimension(60, 25));

        return shape;
    }
}

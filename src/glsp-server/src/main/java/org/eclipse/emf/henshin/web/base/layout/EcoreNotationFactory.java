package org.eclipse.emf.henshin.web.base.layout;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.impl.EClassImpl;
import org.eclipse.emf.ecore.impl.EcorePackageImpl;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.glsp.graph.util.GraphUtil;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationFactory;
import org.eclipse.glsp.server.emf.model.notation.SemanticElementReference;
import org.eclipse.glsp.server.emf.model.notation.Shape;

public class EcoreNotationFactory extends HenshinNotationFactory {

    public static Diagram createEcoreNotationDiagram(EGraph graph) {
        Diagram diagram = NotationFactory.eINSTANCE.createDiagram();
        for (EObject eObject : graph.stream().filter(EClassImpl.class::isInstance)
                .filter(e -> !EcorePackageImpl.class.isInstance(((EClassImpl) e).getEPackage())).toList()) {
            Shape shape = createNewShape((EClass) eObject);
            diagram.getElements().add(shape);
        }
        return diagram;
    }

    public static Shape createNewShape(EClass eObject) {
        Shape shape = NotationFactory.eINSTANCE.createShape();
        SemanticElementReference semanticRef = NotationFactory.eINSTANCE.createSemanticElementReference();
        semanticRef.setElementId(eObject.getName());
        shape.setSemanticElement(semanticRef);

        shape.setPosition(getIncrementedPosition());
        shape.setSize(GraphUtil.dimension(60, 35));

        return shape;
    }
}
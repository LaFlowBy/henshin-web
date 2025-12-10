package org.eclipse.emf.henshin.web.ecore.model.gmodel;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.henshin.web.ecore.model.EcoreModelState;

import java.util.UUID;

public class AbstractIndexedFactory {

    public EcoreModelState modelState;

    public AbstractIndexedFactory(EcoreModelState modelState) {
        this.modelState = modelState;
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

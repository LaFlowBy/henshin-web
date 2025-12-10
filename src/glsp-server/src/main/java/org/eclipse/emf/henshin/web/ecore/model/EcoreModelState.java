package org.eclipse.emf.henshin.web.ecore.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;

public interface EcoreModelState extends HenshinModelState {

    Engine getEngine();

    Resource getMetaModel();

    void setMetaModel(Resource metaModel);

    EGraph getMetaModelGraph();

    @Override
    EcoreModelIndex getIndex();

    URI getMetaModelURI();

    void setMetaModelURI(URI metaModelURI);

}
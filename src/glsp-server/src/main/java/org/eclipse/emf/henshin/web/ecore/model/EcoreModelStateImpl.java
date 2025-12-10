package org.eclipse.emf.henshin.web.ecore.model;

import com.google.inject.Inject;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.interpreter.impl.EGraphImpl;
import org.eclipse.emf.henshin.interpreter.impl.EngineImpl;
import org.eclipse.emf.henshin.web.base.model.HenshinModelStateImpl;
import org.eclipse.glsp.graph.GModelIndex;
import org.eclipse.glsp.graph.GModelRoot;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.session.ClientSession;

public class EcoreModelStateImpl extends HenshinModelStateImpl
        implements EcoreModelState {

    @Inject
    protected EMFSemanticIdConverter semanticIdConverter;

    protected Resource metaModel;

    protected URI metaModelUri;

    protected Engine engine = new EngineImpl();

    protected EcoreModelIndex index;

    @Override
    public Resource getMetaModel() {
        return metaModel;
    }

    @Override
    public void setMetaModel(Resource metaModel) {
        this.metaModel = metaModel;
    }

    public EGraph getMetaModelGraph() {
        return new EGraphImpl(this.metaModel);
    }

    @Override
    public Engine getEngine() {
        return this.engine;
    }

    @Override
    public EcoreModelIndex getIndex() {
        return index;
    }

    @Override
    protected GModelIndex getOrUpdateIndex(final GModelRoot newRoot) {
        index = EcoreModelIndex.getOrCreate(getRoot(), semanticIdConverter);
        return index;
    }

    @Override
    public void sessionDisposed(final ClientSession clientSession) {
        this.metaModel = null;
        this.metaModelUri = null;
        this.engine = null;
        super.sessionDisposed(clientSession);
    }
}

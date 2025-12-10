package org.eclipse.emf.henshin.web.XMI.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.interpreter.impl.EGraphImpl;
import org.eclipse.emf.henshin.interpreter.impl.EngineImpl;
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.base.model.HenshinModelStateImpl;
import org.eclipse.emf.henshin.web.base.model.NotationAdapter;
import org.eclipse.emf.henshin.web.base.model.UUIDAdapter;
import org.eclipse.glsp.graph.GModelIndex;
import org.eclipse.glsp.graph.GModelRoot;
import org.eclipse.glsp.server.emf.EMFModelStateImpl;

import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.emf.model.notation.NotationElement;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.session.ClientSession;

import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class XMIModelStateImpl extends HenshinModelStateImpl
        implements XMIModelState {

    @Inject
    protected EMFSemanticIdConverter semanticIdConverter;

    protected Resource instanceModel;

    protected Engine engine = new EngineImpl();

    protected HenshinModelIndex index;

    boolean showRootNode = true;

    @Override
    public EGraph getInstanceGraph() {
        if(instanceModel == null) {
            return null;
        }
        return new EGraphImpl(instanceModel);
    }

    @Override
    public void setInstanceModel(Resource instanceModel) {
        this.instanceModel = instanceModel;
    }

    @Override
    public Resource getInstanceModel() {
        return instanceModel;
    }

    @Override
    public Diagram getInstanceNotationModel() {
        return this.notationModel;
    }

    @Override
    public Resource getMetaModel() {
        return getResourceSet().getResource(getMetaModelURI(), true);
    }

    @Override
    public Module getRules() {
        return this.ruleModule;
    }

    @Override
    public Engine getEngine() {
        return this.engine;
    }

    @Override
    public HenshinModelIndex getIndex() {
        return index;
    }

    @Override
    public boolean showRootNode() {
        return this.showRootNode;
    }

    public void setShowRootNode(boolean showRootNode){
        this.showRootNode = showRootNode;
    }


    @Override
    protected GModelIndex getOrUpdateIndex(final GModelRoot newRoot) {
        index = HenshinModelIndex.getOrCreate(getRoot(), semanticIdConverter);
        return index;
    }

    @Override
    public void sessionDisposed(final ClientSession clientSession) {
        this.instanceModel = null;
        this.metaModelUri = null;
        this.engine = null;
        this.index = null;
        super.sessionDisposed(clientSession);
    }

    void setRootNode(final boolean showRootNode) {
        this.showRootNode = showRootNode;
    }
}

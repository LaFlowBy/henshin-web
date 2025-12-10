package org.eclipse.emf.henshin.web.XMI.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.interpreter.EGraph;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;
import org.eclipse.glsp.server.emf.EMFModelState;
import org.eclipse.glsp.server.emf.model.notation.Diagram;

public interface XMIModelState extends HenshinModelState {

    void setInstanceModel(Resource instanceModel);

    Resource getInstanceModel();
    Diagram getInstanceNotationModel();

    Resource getMetaModel();

    Engine getEngine();

    Module getRules();

    EGraph getInstanceGraph();

    @Override
    HenshinModelIndex getIndex();

    boolean showRootNode();
    void setShowRootNode(boolean showRootNode);
}
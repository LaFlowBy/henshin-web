package org.eclipse.emf.henshin.web.rules.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;

public interface RuleModelState extends HenshinModelState {

    Resource getMetaModel();

    Engine getEngine();

    Module getRules();

    @Override
    RuleModelIndex getIndex();

    URI getMetaModelURI();

    void setMetaModelURI(URI metaModelURI);

    String getCurrentRuleName();

    String getMetaRootName();

    Rule getCurrentRule();

}
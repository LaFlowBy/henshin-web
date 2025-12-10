package org.eclipse.emf.henshin.web.rules.model;

import com.google.inject.Inject;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.henshin.interpreter.Engine;
import org.eclipse.emf.henshin.interpreter.impl.EngineImpl;
import org.eclipse.emf.henshin.model.Module;

import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.emf.henshin.web.base.model.HenshinModelIndex;
import org.eclipse.emf.henshin.web.base.model.HenshinModelStateImpl;
import org.eclipse.glsp.graph.GModelElement;
import org.eclipse.glsp.graph.GModelIndex;
import org.eclipse.glsp.graph.GModelRoot;
import org.eclipse.glsp.graph.util.RootAdapterUtil;
import org.eclipse.glsp.server.actions.ActionDispatcher;
import org.eclipse.glsp.server.actions.MessageAction;
import org.eclipse.glsp.server.emf.EMFModelStateImpl;
import org.eclipse.glsp.server.emf.notation.EMFSemanticIdConverter;
import org.eclipse.glsp.server.session.ClientSession;
import org.eclipse.glsp.server.types.Severity;
import org.eclipse.glsp.server.utils.StatusActionUtil;

public class RuleModelStateImpl extends HenshinModelStateImpl
        implements RuleModelState {

    @Inject
    protected ActionDispatcher actionDispatcher;
    @Inject
    protected EMFSemanticIdConverter semanticIdConverter;

    protected Engine engine = new EngineImpl();

    protected RuleModelIndex index;

    protected String metaRootName;

    @Override
    public Resource getMetaModel() {
        return getResourceSet().getResource(getMetaModelURI(), true);
    }

    @Override
    public org.eclipse.emf.henshin.model.Module getRules() {
        return this.ruleModule;
    }

    @Override
    public Engine getEngine() {
        return this.engine;
    }

    @Override
    public RuleModelIndex getIndex() {
        return index;
    }

    @Override
    public String getCurrentRuleName() {
        if (this.currentRuleName == null || this.currentRuleName.isEmpty()) {
            this.currentRuleName = this.getRules().getAllRules().get(0).getName();
        }
        return this.currentRuleName;
    }

    public String getMetaRootName() {
        if (this.metaRootName == null) {
            Resource resource = getResourceSet().getResource(getMetaModelURI(), true);
            EPackage object = (EPackage) resource.getContents().get(0);
            this.metaRootName = object.getEClassifiers().get(0).getName();
        }
        return this.metaRootName;
    }

    @Override
    public Rule getCurrentRule() {
        if (this.currentRuleName == null || this.currentRuleName.isEmpty()) {
            actionDispatcher.dispatch(
                    StatusActionUtil.warn("No rule is selected, the first rule was selected automatically.", 1000));
            return (Rule) this.ruleModule.getUnits().get(0);
        }
        return (Rule) this.ruleModule.getUnit(this.currentRuleName);
    }

    @Override
    protected GModelIndex getOrUpdateIndex(final GModelRoot newRoot) {

        index = RuleModelIndex.getOrCreate(getRoot(), semanticIdConverter);

        return index;
    }

    @Override
    public void sessionDisposed(final ClientSession clientSession) {
        this.metaModelUri = null;
        this.engine = null;
        super.sessionDisposed(clientSession);
    }
}

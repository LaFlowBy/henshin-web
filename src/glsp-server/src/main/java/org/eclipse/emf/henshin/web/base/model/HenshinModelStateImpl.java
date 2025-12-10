package org.eclipse.emf.henshin.web.base.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.henshin.model.Rule;
import org.eclipse.glsp.server.emf.EMFModelStateImpl;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.glsp.server.emf.model.notation.Diagram;
import org.eclipse.glsp.server.session.ClientSession;

import java.util.List;

public class HenshinModelStateImpl extends EMFModelStateImpl
        implements HenshinModelState {

    public Module ruleModule;
    protected Diagram notationModel;
    protected URI metaModelUri;

    protected String currentRuleName = "";

    public HenshinModelStateImpl() {
        super();
    }

    @Override
    public List<String> getRuleNames() {
        return ruleModule.getUnits().stream()
                .filter(u -> u instanceof Rule)
                .map(u -> u.getName())
                .toList();
    }

    public void setRuleModule(Module rules) {
        this.ruleModule = rules;
    }

    @Override
    public void setNotationModel(Diagram notationModel) {
        this.notationModel = notationModel;
        NotationAdapter.indexShapes(this.notationModel.getElements());
    }

    public Diagram getNotationModel() {
        return notationModel;
    }


    public final URI getMetaModelURI() {
        return metaModelUri;
    }

    public void setMetaModelURI(URI metaModelUri) {
        this.metaModelUri = metaModelUri;
    }

    @Override
    public void setCurrentRule(String ruleName) {
        this.currentRuleName = ruleName;
    }

    @Override
    public void sessionDisposed(final ClientSession clientSession) {
        super.sessionDisposed(clientSession);
        this.ruleModule = null;
        this.notationModel = null;
        NotationAdapter.dispose();
        UUIDAdapter.dispose();
    }

}

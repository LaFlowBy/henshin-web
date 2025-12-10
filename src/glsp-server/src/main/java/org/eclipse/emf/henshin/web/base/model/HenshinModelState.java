package org.eclipse.emf.henshin.web.base.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.glsp.server.emf.EMFModelState;
import org.eclipse.glsp.server.emf.model.notation.Diagram;

import java.util.List;

public interface HenshinModelState extends EMFModelState {

    List<String> getRuleNames();

    void setRuleModule(org.eclipse.emf.henshin.model.Module rules);

    void setNotationModel(org.eclipse.glsp.server.emf.model.notation.Diagram notationModel);

    Diagram getNotationModel();

    URI getMetaModelURI();

    void setMetaModelURI(URI metaModelUri);

    void setCurrentRule(String ruleName);

}

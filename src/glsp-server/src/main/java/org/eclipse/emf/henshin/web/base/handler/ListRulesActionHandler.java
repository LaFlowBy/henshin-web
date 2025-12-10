package org.eclipse.emf.henshin.web.base.handler;

import com.google.inject.Inject;
import org.eclipse.emf.henshin.web.base.actions.ListRulesAction;
import org.eclipse.emf.henshin.web.base.actions.ListRulesResponseAction;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.List;

public class ListRulesActionHandler extends AbstractActionHandler<ListRulesAction> {

    @Inject
    private HenshinModelState modelState;

    @Override
    protected List<Action> executeAction(ListRulesAction actualAction) {

        return List.of(new ListRulesResponseAction(modelState.getRuleNames()));
    }
}

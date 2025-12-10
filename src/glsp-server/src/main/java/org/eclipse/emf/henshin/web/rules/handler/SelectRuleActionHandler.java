package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.henshin.web.base.actions.SelectRuleAction;
import org.eclipse.emf.henshin.web.base.model.HenshinModelState;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;
import org.eclipse.glsp.server.actions.ActionDispatcher;

import java.util.List;

public class SelectRuleActionHandler extends AbstractActionHandler<SelectRuleAction> {

    @Inject
    private RuleModelState modelState;

    @Inject
    private ActionDispatcher actionDispatcher;

    @Override
    protected List<Action> executeAction (SelectRuleAction action){

        modelState.setCurrentRule(action.ruleName);

        return List.of();
    }
}

package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Parameter;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleAction;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleResponseAction;
import org.eclipse.emf.henshin.web.base.actions.ParameterDto;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.List;

public class GetParametersOfRuleHandler extends AbstractActionHandler<GetParametersOfRuleAction> {

    @Inject
    private RuleModelState modelState;

    @Override
    protected List<Action> executeAction(GetParametersOfRuleAction actualAction) {

        Module module = modelState.getRules();
        String ruleName = actualAction.ruleName;
        if (ruleName == null || ruleName.isEmpty()) {
            ruleName = modelState.getCurrentRuleName();
        }

        if (module == null || ruleName == null) {
            return List.of(new GetParametersOfRuleResponseAction("", new ParameterDto[0]));
        }

        var unit = module.getUnit(ruleName);
        if (unit == null) {
            return List.of(new GetParametersOfRuleResponseAction(ruleName, new ParameterDto[0]));
        }

        List<Parameter> parameters = unit.getParameters();

        return List.of(new GetParametersOfRuleResponseAction(ruleName,
                parameters.stream()
                        .map(p -> new ParameterDto(p.getName(), p.getType().getName(), p.getKind().getName()))
                        .toArray(ParameterDto[]::new)));
    }
}

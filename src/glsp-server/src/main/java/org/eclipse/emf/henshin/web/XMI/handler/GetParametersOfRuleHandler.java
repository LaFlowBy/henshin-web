package org.eclipse.emf.henshin.web.XMI.handler;

import com.google.inject.Inject;
import org.eclipse.emf.henshin.model.Module;
import org.eclipse.emf.henshin.model.Parameter;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleAction;
import org.eclipse.emf.henshin.web.base.actions.GetParametersOfRuleResponseAction;
import org.eclipse.emf.henshin.web.XMI.model.XMIModelState;
import org.eclipse.emf.henshin.web.base.actions.ParameterDto;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.List;

public class GetParametersOfRuleHandler extends AbstractActionHandler<GetParametersOfRuleAction> {

    @Inject
    private XMIModelState modelState;

    @Override
    protected List<Action> executeAction(GetParametersOfRuleAction actualAction) {

        Module module = modelState.getRules();

        if (module == null || actualAction.ruleName == null) {
            return List.of(new GetParametersOfRuleResponseAction(
                    actualAction != null ? actualAction.ruleName : "",
                    new ParameterDto[0]));
        }

        var unit = module.getUnit(actualAction.ruleName);
        if (unit == null) {
            return List.of(new GetParametersOfRuleResponseAction(actualAction.ruleName, new ParameterDto[0]));
        }

        List<Parameter> parameters = unit.getParameters();

        return List.of(new GetParametersOfRuleResponseAction(actualAction.ruleName,
                parameters.stream()
                        .map(p -> new ParameterDto(p.getName(), p.getType().getName(), p.getKind().getName()))
                        .toArray(ParameterDto[]::new)));
    }
}

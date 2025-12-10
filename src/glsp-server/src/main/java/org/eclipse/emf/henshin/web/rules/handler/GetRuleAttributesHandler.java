package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.henshin.model.Node;
import org.eclipse.emf.henshin.web.rules.actions.GetRuleAttributesAction;
import org.eclipse.emf.henshin.web.rules.actions.GetRuleAttributesResponseAction;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.List;
import java.util.stream.Collectors;

public class GetRuleAttributesHandler extends AbstractActionHandler<GetRuleAttributesAction> {

    @Inject
    protected RuleModelState modelState;

    @Override
    protected List<Action> executeAction(GetRuleAttributesAction action) {
        if (action == null) {
            return List.of();
        }

        String nodeId = action.getNodeId();

        var ruleElement = modelState.getIndex().getRuleElement(nodeId);
        if (ruleElement == null || !(ruleElement instanceof Node)) {
            return List.of(new GetRuleAttributesResponseAction(nodeId, List.of()));
        }

        Node ruleNode = (Node) ruleElement;

        if (ruleNode.getType() == null) {
            return List.of(new GetRuleAttributesResponseAction(nodeId, List.of()));
        }

        List<GetRuleAttributesResponseAction.RuleAttributeDto> attributes = ruleNode.getType().getEAllAttributes()
                .stream()
                .map(attr -> new GetRuleAttributesResponseAction.RuleAttributeDto(
                        attr.getName(),
                        attr.getEType() != null ? attr.getEType().getName() : "EString"))
                .collect(Collectors.toList());

        return List.of(new GetRuleAttributesResponseAction(nodeId, attributes));
    }
}
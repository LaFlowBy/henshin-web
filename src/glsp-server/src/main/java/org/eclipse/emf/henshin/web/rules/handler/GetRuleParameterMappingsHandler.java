package org.eclipse.emf.henshin.web.rules.handler;

import com.google.inject.Inject;
import org.eclipse.emf.henshin.model.Attribute;
import org.eclipse.emf.henshin.model.Node;
import org.eclipse.emf.henshin.web.rules.actions.GetRuleParameterMappingsAction;
import org.eclipse.emf.henshin.web.rules.actions.GetRuleParameterMappingsResponseAction;
import org.eclipse.emf.henshin.web.rules.model.RuleModelState;
import org.eclipse.glsp.server.actions.AbstractActionHandler;
import org.eclipse.glsp.server.actions.Action;

import java.util.ArrayList;
import java.util.List;

public class GetRuleParameterMappingsHandler extends AbstractActionHandler<GetRuleParameterMappingsAction> {

    private static final String PARAM_MAPPING_PREFIX = "__param_mapping__";

    @Inject
    protected RuleModelState modelState;

    @Override
    protected List<Action> executeAction(GetRuleParameterMappingsAction action) {
        if (action == null) {
            return List.of(); // Return empty list for null action
        }

        String nodeId = action.getNodeId();
        List<GetRuleParameterMappingsResponseAction.RuleParameterMappingDto> mappings = new ArrayList<>();

        var ruleElement = modelState.getIndex().getRuleElement(nodeId);
        if (ruleElement != null && ruleElement instanceof Node) {
            Node node = (Node) ruleElement;

            if (node.getAttributes() != null) {
                for (Attribute attr : node.getAttributes()) {
                    if (attr != null && attr.getValue() != null && attr.getValue().startsWith(PARAM_MAPPING_PREFIX)) {
                        String value = attr.getValue();
                        String[] parts = value.split(":");
                        if (parts.length == 3) {
                            String attributeName = parts[1];
                            String parameterName = parts[2];
                            mappings.add(new GetRuleParameterMappingsResponseAction.RuleParameterMappingDto(
                                    attributeName, parameterName));
                        }
                    }
                }
            }
        }

        return List.of(new GetRuleParameterMappingsResponseAction(nodeId, mappings));
    }
}
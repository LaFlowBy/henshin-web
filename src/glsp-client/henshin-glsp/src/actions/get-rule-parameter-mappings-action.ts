import { Action, hasStringProp, RequestAction } from '@eclipse-glsp/client';
import { GetRuleParameterMappingsResponseAction } from './get-rule-parameter-mappings-response-action';

export interface GetRuleParameterMappingsAction extends RequestAction<GetRuleParameterMappingsResponseAction> {
    kind: typeof GetRuleParameterMappingsAction.KIND;

    nodeId: string;
}

export namespace GetRuleParameterMappingsAction {
    export const KIND = 'get-rule-parameter-mappings';

    export function is(object: any): object is GetRuleParameterMappingsAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId');
    }

    export function create(nodeId: string): GetRuleParameterMappingsAction {
        return {
            kind: KIND,
            requestId: GetRuleParameterMappingsAction.KIND + ':' + nodeId,
            nodeId
        };
    }
}

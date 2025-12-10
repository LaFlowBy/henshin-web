import { Action, hasStringProp, RequestAction } from '@eclipse-glsp/client';
import { GetRuleAttributesResponseAction } from './get-rule-attributes-response-action';

export interface GetRuleAttributesAction extends RequestAction<GetRuleAttributesResponseAction> {
    kind: typeof GetRuleAttributesAction.KIND;

    nodeId: string;
}

export namespace GetRuleAttributesAction {
    export const KIND = 'get-rule-attributes';

    export function is(object: any): object is GetRuleAttributesAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId');
    }

    export function create(nodeId: string): GetRuleAttributesAction {
        return {
            kind: KIND,
            requestId: GetRuleAttributesAction.KIND + ':' + nodeId,
            nodeId
        };
    }
}

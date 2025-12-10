import { Action, Args, hasStringProp, RequestAction } from '@eclipse-glsp/client';
import { GetParametersOfRuleResponseAction } from './get-parameters-of-rule-response-action';

export interface GetParametersOfRuleAction extends RequestAction<GetParametersOfRuleResponseAction> {
    kind: typeof GetParametersOfRuleAction.KIND;

    ruleName: string;

    args?: Args;
}

export namespace GetParametersOfRuleAction {
    export const KIND = 'get-rule-parameter';

    export function is(object: any): object is GetParametersOfRuleAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'ruleName');
    }

    export function create(ruleName: string, options: { args?: Args } = {}): GetParametersOfRuleAction {
        return {
            kind: KIND,
            requestId: RequestAction.generateRequestId(),
            ruleName,
            ...options
        };
    }
}

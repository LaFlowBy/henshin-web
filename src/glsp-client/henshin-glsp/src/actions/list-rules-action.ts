import { Action, Args, hasArrayProp, RequestAction, ResponseAction } from '@eclipse-glsp/client';

export interface ListRulesAction extends RequestAction<ListRulesResponseAction> {
    kind: typeof ListRulesAction.KIND;

    args?: Args;
}

export namespace ListRulesAction {
    export const KIND = 'requestHenshinRules';

    export function is(object: any): object is ListRulesAction {
        return Action.hasKind(object, KIND);
    }

    export function create(options: { args?: Args } = {}): ListRulesAction {
        return {
            kind: KIND,
            requestId: RequestAction.generateRequestId(),
            ...options
        };
    }
}

export interface ListRulesResponseAction extends ResponseAction {
    kind: typeof ListRulesResponseAction.KIND;

    ruleNames: string[];

    args?: Args;
}

export namespace ListRulesResponseAction {
    export const KIND = 'henshinRulesResponse';

    export function is(object: any): object is ListRulesResponseAction {
        return Action.hasKind(object, KIND) && hasArrayProp(object, 'ruleNames');
    }

    export function create(responseId: string, ruleNames: string[], options: { args?: Args } = {}): ListRulesResponseAction {
        return {
            kind: KIND,
            responseId,
            ruleNames,
            ...options
        };
    }
}

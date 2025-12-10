import { Action, Args, hasStringProp } from '@eclipse-glsp/client';

export interface SelectRuleAction extends Action {
    kind: typeof SelectRuleAction.KIND;

    ruleName: string;

    args?: Args;
}

export namespace SelectRuleAction {
    export const KIND = 'select-rule';

    export function is(object: any): object is SelectRuleAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'ruleName');
    }

    export function create(ruleName: string, options: { args?: Args } = {}): SelectRuleAction {
        return {
            kind: KIND,
            ruleName,
            ...options
        };
    }
}

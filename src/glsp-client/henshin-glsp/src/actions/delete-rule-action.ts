import { Action, Args, hasStringProp } from '@eclipse-glsp/client';

export interface DeleteRuleAction extends Action {
    kind: typeof DeleteRuleAction.KIND;

    ruleName: string;

    args?: Args;
}

export namespace DeleteRuleAction {
    export const KIND = 'delete-rule';

    export function is(object: any): object is DeleteRuleAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'ruleName');
    }

    export function create(ruleName: string, options: { args?: Args } = {}): DeleteRuleAction {
        return {
            kind: KIND,
            ruleName,
            ...options
        };
    }
}

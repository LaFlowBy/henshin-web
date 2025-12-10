import { Action, Args, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface AddRuleOperation extends Operation {
    kind: typeof AddRuleOperation.KIND;
    ruleName: string;
    args?: Args;
}

export namespace AddRuleOperation {
    export const KIND = 'add-rule';

    export function is(object: any): object is AddRuleOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'ruleName');
    }

    export function create(ruleName: string, options: { args?: Args } = {}): AddRuleOperation {
        return {
            kind: KIND,
            isOperation: true,
            ruleName,
            ...options
        };
    }
}

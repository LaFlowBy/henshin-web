import { Args, hasArrayProp, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface ApplyRuleOperation extends Operation {
    kind: typeof ApplyRuleOperation.KIND;

    ruleName: string;

    parameters: { [key: string]: any };

    args?: Args;
}

export namespace ApplyRuleOperation {
    export const KIND = 'applyRule';

    export function is(object: any): object is ApplyRuleOperation {
        return Operation.hasKind(object, KIND) && hasStringProp(object, 'ruleName') && hasArrayProp(object, 'parameters');
    }

    export function create(ruleName: string, parameters: { [key: string]: any }, options: { args?: Args } = {}): ApplyRuleOperation {
        return {
            kind: KIND,
            isOperation: true,
            ruleName,
            parameters,
            ...options
        };
    }
}

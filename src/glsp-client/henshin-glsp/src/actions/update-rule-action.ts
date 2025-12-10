import { Action, hasObjectProp, hasStringProp } from '@eclipse-glsp/client';

export interface UpdateRuleAction extends Action {
    kind: typeof UpdateRuleAction.KIND;
    oldRuleName: string;
    newRuleName: string;
    parameters: Array<{
        name: string;
        typeName: string;
        kind: string;
    }>;
}

export namespace UpdateRuleAction {
    export const KIND = 'update-rule';

    export function is(object: any): object is UpdateRuleAction {
        return (
            Action.hasKind(object, KIND) &&
            hasStringProp(object, 'oldRuleName') &&
            hasStringProp(object, 'newRuleName') &&
            hasObjectProp(object, 'parameters')
        );
    }

    export function create(options: {
        oldRuleName: string;
        newRuleName: string;
        parameters: Array<{
            name: string;
            typeName: string;
            kind: string;
        }>;
    }): UpdateRuleAction {
        return {
            kind: KIND,
            ...options
        };
    }
}

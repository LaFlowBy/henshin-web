import { Action, Args, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface UpdateActionTypeOperation extends Operation {
    kind: typeof UpdateActionTypeOperation.KIND;

    actionType: string;
    elementId: string;
    isMulti?: boolean;
    fragment?: string;
    /**
     * Additional arguments for customization.
     */
    args?: Args;
}

export namespace UpdateActionTypeOperation {
    export const KIND = 'update-action-type';

    export function is(object: any): object is UpdateActionTypeOperation {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'actionType') && hasStringProp(object, 'elementId');
    }

    export function create(
        actionType: string,
        elementId: string,
        options: { args?: Args; isMulti?: boolean; fragment?: string } = {}
    ): UpdateActionTypeOperation {
        return {
            kind: KIND,
            actionType,
            elementId,
            isMulti: options.isMulti,
            fragment: options.fragment,
            isOperation: true,
            ...options
        };
    }
}

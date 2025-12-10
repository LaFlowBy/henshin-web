import { Action, hasStringProp, Operation } from '@eclipse-glsp/client';

export interface EditNodeOperation extends Operation {
    kind: typeof EditNodeOperation.KIND;

    /**
     * Id of the node that should be edited
     */
    nodeId: string;

    /**
     * The feature that is to be updated
     */
    feature: string;

    /**
     * The new feature value
     */
    value: string;
}

export namespace EditNodeOperation {
    export const KIND = 'edit-node-operation';

    export function is(object: any): object is EditNodeOperation {
        return (
            Action.hasKind(object, KIND) &&
            hasStringProp(object, 'nodeId') &&
            hasStringProp(object, 'feature') &&
            hasStringProp(object, 'value')
        );
    }

    export function create(options: { nodeId: string; feature: string; value: string }): EditNodeOperation {
        return {
            kind: KIND,
            isOperation: true,
            ...options
        };
    }
}

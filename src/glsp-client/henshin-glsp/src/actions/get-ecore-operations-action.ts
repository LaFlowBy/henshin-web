import { Action, Args, hasStringProp, RequestAction } from '@eclipse-glsp/client';
import { GetEcoreOperationsResponseAction } from './get-ecore-operations-response-action';

export interface GetEcoreOperationsAction extends RequestAction<GetEcoreOperationsResponseAction> {
    kind: typeof GetEcoreOperationsAction.KIND;

    /**
     * ID of the EClass node to get operations for
     */
    nodeId: string;

    args?: Args;
}

export namespace GetEcoreOperationsAction {
    export const KIND = 'get-ecore-operations';

    export function is(object: any): object is GetEcoreOperationsAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId');
    }

    export function create(nodeId: string, options: { args?: Args } = {}): GetEcoreOperationsAction {
        return {
            kind: KIND,
            requestId: RequestAction.generateRequestId(),
            nodeId,
            ...options
        };
    }
}

import { Action, Args, hasArrayProp, hasStringProp, ResponseAction } from '@eclipse-glsp/client';
import { EcoreOperationDto } from './manage-ecore-operations-operation';

export interface GetEcoreOperationsResponseAction extends ResponseAction {
    kind: typeof GetEcoreOperationsResponseAction.KIND;

    /**
     * ID of the EClass node
     */
    nodeId: string;

    /**
     * The operations of the EClass
     */
    operations: EcoreOperationDto[];

    args?: Args;
}

export namespace GetEcoreOperationsResponseAction {
    export const KIND = 'get-ecore-operations';

    export function is(object: any): object is GetEcoreOperationsResponseAction {
        return Action.hasKind(object, KIND) && hasStringProp(object, 'nodeId') && hasArrayProp(object, 'operations');
    }

    export function create(
        responseId: string,
        nodeId: string,
        operations: EcoreOperationDto[],
        options: { args?: Args } = {}
    ): GetEcoreOperationsResponseAction {
        return {
            kind: KIND,
            responseId,
            nodeId,
            operations,
            ...options
        };
    }
}
